package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.GameLimits
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.ReplacementEffectUtils
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.damage.DamageReplacementChain
import com.wingedsheep.engine.handlers.effects.damage.SimultaneousDamage
import com.wingedsheep.engine.mechanics.battle.Battles
import com.wingedsheep.engine.mechanics.combat.CombatDamageUtils.UnblockedAssignment
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.replacement.ReplacementRiders
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.attachmentIdsOf
import com.wingedsheep.engine.state.components.stack.captureLastKnown
import com.wingedsheep.engine.state.components.stack.damagedBySourcesOf
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.battlefield.DealtCombatDamageToPlayersThisTurnComponent
import com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind
import com.wingedsheep.engine.state.components.battlefield.WasDealtDamageThisTurnComponent
import com.wingedsheep.engine.state.components.player.CombatDamageReceivedThisTurnComponent
import com.wingedsheep.engine.state.components.player.WasDealtCombatDamageThisTurnComponent
import com.wingedsheep.engine.state.components.combat.AttackerOrderComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.combat.DamageAssignmentComponent
import com.wingedsheep.engine.state.components.combat.DamageAssignmentOrderComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.CommanderComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.identity.TurnsFaceUpInsteadComponent
import com.wingedsheep.engine.mechanics.FaceUpInstead
import com.wingedsheep.engine.state.components.combat.FirstStrikeStepAssignerComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AssignUnblockedCombatDamageToDefendingCreature
import com.wingedsheep.sdk.scripting.DivideCombatDamageFreely

/**
 * Handles combat damage using a three-phase pipeline:
 *
 * 1. **Propose** — Generate [CombatDamageAssignment]s from attackers/blockers
 * 2. **Replace** — Let affected players order applicable replacement and prevention effects
 * 3. **Apply** — Mark the resulting damage and apply lifelink
 *
 * Also handles pre-damage decisions:
 * - DivideCombatDamageFreely (Butcher Orgg) damage distribution
 * - Manual damage assignment (trample, multiple blockers)
 * - Damage prevention choice (CR 615.7)
 */
internal class CombatDamageManager(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val damageCalculator: DamageCalculator
) {
    private val predicateEvaluator = zones.predicateEvaluator

    /** [captureLastKnown] plus whether the source was goaded, which takes the card registry to answer. */
    private fun captureDamageSource(state: GameState, sourceId: EntityId) = captureLastKnown(state, sourceId).copy(
        wasGoaded = state.projectedState.isCreature(sourceId) &&
            GoadRules(state, cardRegistry, predicateEvaluator).isGoaded(sourceId)
    )

    /**
     * Calculate and apply combat damage.
     *
     * @param firstStrike If true, only creatures with first strike/double strike deal damage
     */
    fun applyCombatDamage(state: GameState, firstStrike: Boolean = false): ExecutionResult {
        // Illusionary Mask: a face-down creature that would assign combat damage is turned face up
        // first and assigns with its real characteristics (CR 510.1). Assignment happens even when
        // the damage will be prevented, so this runs ahead of the prevent-all short circuit.
        val (faceUpState, faceUpEvents) = turnFaceUpAssigners(state, firstStrike)
        // One that chooses its power as it's turned face up (Aquamorph Entity) chooses before any
        // damage is assigned. The step then starts over with everyone's real characteristics.
        val result = askTurnedFaceUpChoices(faceUpState, firstStrike)
            ?: assignAndDealCombatDamage(assignRequiredAsUnblocked(faceUpState, firstStrike), firstStrike)
        return if (faceUpEvents.isEmpty()) result else result.copy(events = faceUpEvents + result.events)
    }

    /**
     * Stamp [FirstStrikeStepAssignerComponent] on every combatant with first or double strike as the
     * first-strike combat damage step begins (CR 510.4). Called once, on entering the step — not on
     * each re-entry after a paused decision — so a creature that gains first strike mid-step (say from
     * a permanent Illusionary Mask turns face up) neither joins this step nor skips the regular one.
     */
    fun stampFirstStrikeStepAssigners(state: GameState): GameState {
        val projected = state.projectedState
        val combatants = state.findEntitiesWith<AttackingComponent>().map { it.first } +
            state.findEntitiesWith<BlockingComponent>().map { it.first }
        var newState = state
        for (id in combatants) {
            if (projected.hasKeyword(id, Keyword.FIRST_STRIKE) || projected.hasKeyword(id, Keyword.DOUBLE_STRIKE)) {
                newState = newState.updateEntity(id) { it.with(FirstStrikeStepAssignerComponent) }
            }
        }
        return newState
    }

    /**
     * Turn face up every face-down creature with Illusionary Mask's rider that would assign combat
     * damage this step ([FaceUpInstead]). Repeats until nothing more flips, since a creature turned
     * face up can raise another one's power above 0. Recipients are handled later, once the
     * assignment is fixed — see [assignAndDealCombatDamage].
     */
    private fun turnFaceUpAssigners(state: GameState, firstStrike: Boolean): Pair<GameState, List<GameEvent>> {
        if (state.findEntitiesWith<TurnsFaceUpInsteadComponent>().isEmpty()) return state to emptyList()
        var current = state
        val events = mutableListOf<GameEvent>()
        while (true) {
            // Looked at only: the assignment is redone once everyone has their real characteristics.
            val proposed = assignRequiredAsUnblocked(current, firstStrike)
            val assigners = proposeDamageAssignments(proposed, proposed.projectedState, firstStrike)
                .map { it.sourceId }
                .filter { FaceUpInstead.applies(current, it) }
                .distinct()
            if (assigners.isEmpty()) return current to events
            val (next, flipped) = FaceUpInstead.turnFaceUpAll(current, assigners)
            current = next
            events.addAll(flipped)
        }
    }

    /** Ask what each creature just turned face up chooses, or null when none has a choice to make. */
    private fun askTurnedFaceUpChoices(state: GameState, firstStrike: Boolean): ExecutionResult? {
        val (choices, others) = state.pendingReplacementRiders.partition { it.turnedFaceUpChoice != null }
        if (choices.isEmpty()) return null
        val asking = state.copy(pendingReplacementRiders = choices)
            .let { if (others.isEmpty()) it else it.pushContinuation(ReplacementRidersContinuation(others)) }
            .pushContinuation(AssignCombatDamageContinuation(firstStrike))
        val asked = ReplacementRiders.drain(asking) { current, _, _ -> EffectResult.success(current) }
        return if (asked.outcome is Outcome.Paused) ExecutionResult.propagatePause(asked.state, asked.events) else null
    }

    /**
     * Fix the assignment of every blocked attacker that assigns its combat damage as though it
     * weren't blocked with no choice left to make: all of it to what it's attacking (CR 510.1b).
     * One that may divide its damage freely still has that choice, as it would unblocked.
     */
    private fun assignRequiredAsUnblocked(state: GameState, firstStrike: Boolean): GameState {
        val projected = state.projectedState
        return state.findEntitiesWith<AttackingComponent>().fold(state) { current, (attackerId, attacking) ->
            val damage = undecidedBlockedDamage(state, projected, attackerId, firstStrike)
            if (damage == null || unblockedAssignment(state, projected, attackerId) != UnblockedAssignment.REQUIRED ||
                freeDivisionTargets(state, projected, attackerId, attacking).size > 1) current
            else current.updateEntity(attackerId) {
                it.with(DamageAssignmentComponent(mapOf(attacking.defenderId to damage)))
            }
        }
    }

    /**
     * The combat damage a blocked attacker assigns this step while nothing has settled where it
     * goes, or null when it isn't blocked, assigns none, or already has an assignment. A creature
     * stays blocked after its last blocker leaves combat (CR 509.1h).
     */
    private fun undecidedBlockedDamage(
        state: GameState,
        projected: ProjectedState,
        attackerId: EntityId,
        firstStrike: Boolean,
    ): Int? {
        if (attackerId !in state.getBattlefield()) return null
        val attacker = state.getEntity(attackerId) ?: return null
        if (!attacker.has<BlockedComponent>() || attacker.has<DamageAssignmentComponent>()) return null
        if (!dealsDamageThisStep(state, projected, attackerId, firstStrike)) return null
        return CombatDamageUtils.getAssignedCombatDamage(state, projected, attackerId, cardRegistry, predicateEvaluator = predicateEvaluator)
            .takeIf { it > 0 }
    }

    // A face-down attacker has no abilities of its own (CR 708.2a) but can still be covered by a
    // face-up source's battlefield-scoped one, or by an effect; the helper handles all of them.
    private fun unblockedAssignment(state: GameState, projected: ProjectedState, attackerId: EntityId) =
        CombatDamageUtils.assignsAsThoughUnblocked(state, projected, attackerId, cardRegistry, predicateEvaluator)

    /**
     * What an attacker with [DivideCombatDamageFreely] (Butcher Orgg) may divide its combat damage
     * among: what it's attacking and any number of creatures the defending player controls, whether
     * or not they block it. Empty when it can't divide freely.
     */
    private fun freeDivisionTargets(
        state: GameState,
        projected: ProjectedState,
        attackerId: EntityId,
        attacking: AttackingComponent,
    ): List<EntityId> {
        val attacker = state.getEntity(attackerId) ?: return emptyList()
        // CR 708.2a: a face-down permanent has no abilities, so it can't divide freely.
        if (attacker.hasHiddenText) return emptyList()
        val cardDef = state.functioningCardDefinition(attackerId, cardRegistry) ?: return emptyList()
        if (cardDef.staticAbilities.none { it is DivideCombatDamageFreely }) return emptyList()

        // CR 509.1h / 510.1c: a creature that was blocked but has no creatures still blocking it
        // assigns no combat damage, so there is nothing to divide — unless it assigns as though it
        // weren't blocked, or may and does (asked before the division). BlockedComponent outlives the
        // blockers, so that is distinct from never having been blocked.
        val blockers = attacker.get<BlockedComponent>()?.blockerIds
        if (blockers != null && blockers.none { it in state.getBattlefield() } &&
            unblockedAssignment(state, projected, attackerId) == UnblockedAssignment.NONE
        ) return emptyList()

        // "Creatures they control" means the defending player's (CR 508.5): for a battle, its
        // protector's, not its controller's. An attacker whose planeswalker or battle left
        // combat has only those creatures to divide among (CR 506.4c).
        val defendingPlayer = CombatDefenders.defendingPlayerOf(state, attacking.defenderId)
        val creatures = state.getBattlefield().filter { entityId ->
            projected.getController(entityId) == defendingPlayer && projected.isCreature(entityId)
        }
        return if (AttackedPermanents.hasLiveTarget(state, attacking)) creatures + attacking.defenderId else creatures
    }

    /**
     * Ask how [attackerId] divides its combat damage freely, or null when it has no such choice:
     * it can't, it assigns no damage this step, or there is only one thing to assign it to. The
     * defending player divides it while a blocker with banding blocks it (CR 702.22j).
     */
    private fun askFreeDivision(
        state: GameState,
        attackerId: EntityId,
        attacking: AttackingComponent,
        firstStrike: Boolean,
    ): ExecutionResult? {
        val projected = state.projectedState
        val attackerCard = state.getEntity(attackerId)?.get<CardComponent>() ?: return null
        if (!dealsDamageThisStep(state, projected, attackerId, firstStrike)) return null
        val attackerPower = CombatDamageUtils.getAssignedCombatDamage(state, projected, attackerId, cardRegistry, predicateEvaluator = predicateEvaluator)
        if (attackerPower <= 0) return null
        val targets = freeDivisionTargets(state, projected, attackerId, attacking)
        if (targets.size <= 1) return null
        val attackingPlayer = projected.getController(attackerId) ?: return null
        val chooser = CombatDamageUtils.combatDamageChooser(
            state, projected, attackerId, CombatDamageUtils.CombatSide.ATTACKER,
            defaultChooser = attackingPlayer, activePlayerId = state.activePlayerId ?: attackingPlayer,
        )
        return state.suspendForDecision(
            question = { decisionId ->
                DistributeDecision(
                    id = decisionId,
                    playerId = chooser.playerId,
                    prompt = "Divide ${attackerCard.name}'s $attackerPower combat damage among targets",
                    context = DecisionContext(
                        sourceId = attackerId,
                        sourceName = attackerCard.name,
                        phase = DecisionPhase.COMBAT
                    ),
                    totalAmount = attackerPower,
                    targets = targets,
                    minPerTarget = 0,
                    dealsDamage = true
                )
            },
            answer = DamageAssignmentContinuation(
                attackerId = attackerId,
                defendingPlayerId = attacking.defenderId,
                firstStrike = firstStrike
            )
        )
    }

    /**
     * Carry on with the combat damage step once the choice whether [attackerId] assigns its damage as
     * though it weren't blocked is made. If it does, all of it goes to what it's attacking, unless it
     * divides its damage freely, which it may then do as it would unblocked (CR 510.1b).
     */
    fun resumeAssignAsUnblocked(state: GameState, attackerId: EntityId, asUnblocked: Boolean, firstStrike: Boolean): ExecutionResult {
        val attacking = state.getEntity(attackerId)?.get<AttackingComponent>()
        if (asUnblocked && attacking != null) {
            askFreeDivision(state, attackerId, attacking, firstStrike)?.let { return it }
        }
        val assignments = if (!asUnblocked || attacking == null) emptyMap() else {
            // The amount it assigns, not its raw power: Doran-style "assigns equal to toughness"
            // and "assigns no combat damage" riders still apply to the redirected assignment.
            mapOf(attacking.defenderId to CombatDamageUtils.getAssignedCombatDamage(
                state, state.projectedState, attackerId, cardRegistry, predicateEvaluator = predicateEvaluator))
        }
        // Declining leaves an empty assignment: it settles this question but keeps normal assignment
        // open, so the combat board still asks when the blockers allow a choice.
        val decided = state.updateEntity(attackerId) { it.with(DamageAssignmentComponent(assignments)) }
        return applyCombatDamage(decided, firstStrike)
    }

    private fun assignAndDealCombatDamage(state: GameState, firstStrike: Boolean): ExecutionResult {
        val projected = state.projectedState
        val attackers = state.findEntitiesWith<AttackingComponent>()

        // Pre-check: if any blocked attacker may assign its combat damage as though it weren't
        // blocked (its own AssignCombatDamageAsUnblocked, or a battlefield-scoped one covering it),
        // ask the damage chooser whether to assign damage to the attacked target instead of blockers.
        for ((attackerId, attackingComponent) in attackers) {
            if (undecidedBlockedDamage(state, projected, attackerId, firstStrike) == null) continue
            // Ones with no choice were assigned before this point (assignRequiredAsUnblocked).
            if (unblockedAssignment(state, projected, attackerId) != UnblockedAssignment.OPTIONAL) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            // One that divides its damage freely among its blockers, what it's attacking and more has
            // nothing to gain from the bypass. Only with every blocker gone does it need it.
            if (attackerContainer.get<BlockedComponent>()?.blockerIds.orEmpty().any { it in state.getBattlefield() } &&
                freeDivisionTargets(state, projected, attackerId, attackingComponent).size > 1) continue
            val attackerCard = attackerContainer.get<CardComponent>() ?: continue

            val attackingPlayer = projected.getController(attackerId) ?: continue
            val chooser = CombatDamageUtils.combatDamageChooser(
                state, projected, attackerId, CombatDamageUtils.CombatSide.ATTACKER,
                defaultChooser = attackingPlayer, activePlayerId = state.activePlayerId ?: attackingPlayer,
            )

            // Never leak a face-down creature's name into the prompt.
            val attackerName = if (attackerContainer.has<FaceDownComponent>()) "face-down creature" else attackerCard.name
            val continuation = AssignAsUnblockedContinuation(
                attackerId = attackerId,
                defendingPlayerId = attackingComponent.defenderId,
                firstStrike = firstStrike
            )
            return state.suspendForDecision(
                question = { decisionId ->
                    YesNoDecision(
                        id = decisionId,
                        playerId = chooser.playerId,
                        prompt = "Assign $attackerName's combat damage as though it weren't blocked?",
                        context = DecisionContext(
                            sourceId = attackerId,
                            sourceName = attackerName,
                            phase = DecisionPhase.COMBAT
                        ),
                        yesText = "Assign as unblocked",
                        noText = "Assign normally"
                    )
                },
                answer = continuation
            )
        }

        // Pre-check: an unblocked attacker with AssignUnblockedCombatDamageToDefendingCreature
        // (Cunning Giant) asks its controller whether to assign its damage to a creature the
        // defending player controls instead of to what it's attacking.
        for ((attackerId, attackingComponent) in attackers) {
            if (attackerId !in state.getBattlefield()) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            val attackerCard = attackerContainer.get<CardComponent>() ?: continue
            // CR 708.2a: a face-down permanent has no abilities.
            if (attackerContainer.hasHiddenText) continue
            // A creature whose blockers all left combat is still blocked (CR 509.1h).
            if (!CombatStatusQueries.isUnblockedAttacker(state, attackerId, attackerContainer, projected::getController)) continue
            if (attackerContainer.get<DamageAssignmentComponent>() != null) continue

            val cardDef = state.functioningCardDefinition(attackerId, cardRegistry) ?: continue
            if (cardDef.staticAbilities.none { it is AssignUnblockedCombatDamageToDefendingCreature }) continue
            if (!dealsDamageThisStep(state, projected, attackerId, firstStrike)) continue
            val attackerPower = CombatDamageUtils.getAssignedCombatDamage(state, projected, attackerId, cardRegistry, predicateEvaluator = predicateEvaluator)
            if (attackerPower <= 0) continue

            // "Defending player" for a battle is its protector (CR 508.5).
            val defendingPlayer = CombatDefenders.defendingPlayerOf(state, attackingComponent.defenderId)
            val creatures = state.getBattlefield().filter { entityId ->
                projected.getController(entityId) == defendingPlayer && projected.isCreature(entityId)
            }
            if (creatures.isEmpty()) continue
            val attackingPlayer = projected.getController(attackerId) ?: continue

            return state.suspendForDecision(
                question = { decisionId ->
                    SelectCardsDecision(
                        id = decisionId,
                        playerId = attackingPlayer,
                        prompt = "Choose a creature for ${attackerCard.name} to assign its $attackerPower combat damage to, or none to assign it normally",
                        context = DecisionContext(
                            sourceId = attackerId,
                            sourceName = attackerCard.name,
                            phase = DecisionPhase.COMBAT
                        ),
                        options = creatures,
                        minSelections = 0,
                        maxSelections = 1,
                        useTargetingUI = true
                    )
                },
                answer = AssignUnblockedToCreatureContinuation(attackerId = attackerId, firstStrike = firstStrike)
            )
        }

        // Pre-check: if any attacker with DivideCombatDamageFreely needs a distribution
        // decision, pause before processing ANY damage.
        for ((attackerId, attackingComponent) in attackers) {
            if (state.getEntity(attackerId)?.has<DamageAssignmentComponent>() == true) continue
            askFreeDivision(state, attackerId, attackingComponent, firstStrike)?.let { return it }
        }

        // Pre-check: bundle every attacker that needs a manual damage-assignment choice into a
        // single CombatResolutionDecision (the bipartite combat-damage board). This replaces the
        // old per-attacker AssignDamageDecision chain and the standalone blocker/attacker ordering
        // pre-step. An attacker enters the board when it has a real division choice — trample, or
        // multiple blockers with excess power (CR 510.1c) — or when banding/bipartite blockers
        // mean another player must choose part of the graph (CR 702.22j/k).
        val boardResult = checkCombatResolutionBoard(state, projected, attackers, firstStrike)
        if (boardResult != null) return boardResult

        // =====================================================================
        // DAMAGE PIPELINE
        // =====================================================================

        // Phase 1: Propose
        val proposedAssignments = proposeDamageAssignments(state, projected, firstStrike)

        // Resolve the entire replacement chain transactionally. A pause commits only choices;
        // no shield, counter, life or damage changes are applied twice when the step resumes.
        val replacement = DamageReplacementChain.resolve(
            zones, state,
            proposedAssignments.map {
                DamageReplacementChain.Instance(it.sourceId, it.targetId, it.amount,
                    isCombatDamage = true, sourceRef = state.objectRef(it.sourceId))
            },
            inBatch = true
        )
        if (replacement is DamageReplacementChain.Result.Ask) {
            return replacement.state.suspendForDecision(
                question = replacement.question,
                answer = CombatDamageReplacementContinuation(
                    replacement.choiceKey, replacement.optionKeys, firstStrike, replacement.numberMax, replacement.numberPrefix, replacement.numberMin
                )
            ).let { it.copy(events = replacement.events + it.events) }
        }
        replacement as DamageReplacementChain.Result.Done
        var newState = replacement.state
        val finalAssignments = replacement.instances.mapNotNull { instance ->
            instance.sourceId?.let { CombatDamageAssignment(it, instance.targetId, instance.amount) }
        }
        val modifierProjected = newState.projectedState
        val events = replacement.events.toMutableList()

        // Apply the final simultaneous damage only after every replacement choice is resolved.
        // Life owed by "prevent the next N damage … you gain life equal to the damage prevented
        // this way" shields (Candles' Glow), summed over the step and gained once per controller
        // afterwards — the step is one simultaneous damage event (CR 510.2).
        val preventionLifeGains = replacement.lifeGains
        val lifeBeforeStep = SimultaneousDamage.lifeTotals(newState)
        val ridersBeforeStep = newState.pendingReplacementRiders.size
        val eventsBeforeStep = events.size
        // Phyrexian Unlife's "as long as you have 0 or less life" gate is read once, before the
        // step's damage: combat damage is simultaneous (CR 510.2), so damage that takes a player
        // from positive life to 0 or less all results in life loss (the card's ruling).
        val damagedAsThoughInfect = newState.turnOrder.filterTo(HashSet()) {
            DamageUtils.playerDealtDamageAsThoughInfect(newState, it, predicateEvaluator)
        }
        // Each source's damage-shaping characteristics (infect, wither, deathtouch, toxic) are
        // likewise read once, from the projection before any of the step's damage: the
        // assignments below apply one by one, but the damage is dealt simultaneously (CR 510.2),
        // so poison given by an earlier assignment can't switch on a later source's conditional
        // infect (Viridian Betrayers' ruling).
        for (assignment in finalAssignments) {
            newState = dealFinalDamage(newState, assignment.sourceId, assignment.targetId, assignment.amount, events, damagedAsThoughInfect, modifierProjected)
        }
        newState = SimultaneousDamage.undoReplacedLifeReductions(newState, lifeBeforeStep, ridersBeforeStep, events, eventsBeforeStep)
        SimultaneousDamage.markOneInstruction(events, eventsBeforeStep)
        SimultaneousDamage.coalesceCounterRemovals(events)
        for ((gain, gained) in preventionLifeGains) {
            val (gainedState, gainEvent) = DamageUtils.gainLife(newState, gain.playerId, gained, gain.causeControllerId, predicateEvaluator = predicateEvaluator)
            newState = gainedState
            gainEvent?.let { events.add(it) }
        }

        // Lifelink
        val lifelinkResult = applyLifelinkFromDamageEvents(newState, events, modifierProjected)
        newState = lifelinkResult.first
        events.addAll(lifelinkResult.second)

        // Check for lethal damage
        val (postDamageState, deathEvents) = checkLethalDamage(newState)
        newState = postDamageState
        events.addAll(deathEvents)

        return ExecutionResult.success(newState, events)
    }

    // =========================================================================
    // Combat resolution board (CR 510 / 702.22)
    //
    // Builds and pauses on a single [CombatResolutionDecision] — the bipartite
    // attacker/blocker/defender damage graph — covering every attacker that needs a
    // manual damage-assignment choice this step, plus the blocker→attacker edges for
    // any blocker that blocks two or more attackers. Banding flips edge ownership and
    // lifts ordering via [CombatDamageUtils.combatDamageChooser] (CR 702.22j/k).
    // =========================================================================

    /** One attacker's contribution to the board: its blockers, defaults, chooser, and ordering. */
    private data class PlanCandidate(
        val attackerId: EntityId,
        val attackerName: String,
        val attackingComponent: AttackingComponent,
        val chooser: EntityId,
        val orderConstrained: Boolean,
        val availablePower: Int,
        val liveBlockers: List<EntityId>,
        /** Has trample and something left to assign the excess to (CR 506.4c). */
        val tramples: Boolean,
        /** Additional legal damage recipient after assigning loyalty (CR 702.19c). */
        val overflowPlayer: EntityId? = null,
        val damageTarget: EntityId = attackingComponent.defenderId,
    ) {
        /** Whether it has more than one thing to assign to. */
        val divides get() = tramples || liveBlockers.size > 1
    }

    /** Stable wire id for a damage edge. The resumer reads source/target off the edge, never parses this. */
    private fun edgeId(sourceId: EntityId, targetId: EntityId): String = "$sourceId->$targetId"

    /**
     * Gather the attackers that need a manual damage-assignment choice and, if any, pause on a
     * single [CombatResolutionDecision]. Returns null when no board is needed (combat resolves
     * automatically through the damage pipeline).
     *
     * An attacker is pulled onto the board when:
     * - it has more than one thing to assign to: it's blocked by two or more creatures, or has
     *   trample and is still attacking something, or
     * - it assigns to a blocker that such an attacker tramples over, which counts that damage
     *   (CR 702.19b). That is shown, not asked: nobody is a chooser for it alone.
     *
     * A blocker that assigns damage this step and blocks two or more attackers is on the board
     * whether or not any of them is: attackers with only it to assign to, or that assign as though
     * unblocked, or nothing, leave it its own division (CR 510.1d / 702.22k).
     */
    private fun checkCombatResolutionBoard(
        state: GameState,
        projected: ProjectedState,
        attackers: List<Pair<EntityId, AttackingComponent>>,
        firstStrike: Boolean,
    ): ExecutionResult? {
        val battlefield = state.getBattlefield()

        val assigning = mutableListOf<PlanCandidate>()
        for ((attackerId, attackingComponent) in attackers) {
            if (attackerId !in battlefield) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            val attackerCard = attackerContainer.get<CardComponent>() ?: continue

            val cardDef = cardRegistry.getCard(attackerCard.cardDefinitionId)
            // DivideCombatDamageFreely (Butcher Orgg) keeps its own DistributeDecision pre-check —
            // but only when face up. A face-down permanent has no abilities (CR 708.2a), so it takes
            // part in the normal board here rather than being dropped from it.
            if (state.functioningCardDefinition(attackerId, cardRegistry)
                    ?.staticAbilities?.any { it is DivideCombatDamageFreely } == true) continue
            // Accepting a bypass fixes the whole assignment. Declining stores an empty marker
            // to suppress the yes/no prompt, but still permits the normal blocker division.
            if (attackerContainer.get<DamageAssignmentComponent>()?.assignments?.isNotEmpty() == true) continue
            if (!dealsDamageThisStep(state, projected, attackerId, firstStrike)) continue

            val blockedBy = attackerContainer.get<BlockedComponent>()
            val defender = attackingComponent.defenderId
            val live = AttackedPermanents.hasLiveTarget(state, attackingComponent)
            val over = projected.hasKeyword(attackerId, Keyword.TRAMPLE_OVER_PLANESWALKERS)
            val walker = live && projected.isPlaneswalker(defender)
            val fallback = if (over && !live && attackingComponent.attackedPlaneswalker)
                attackingComponent.defendingPlayerId else null
            // Include simultaneous unblocked damage to the same walker in the loyalty check.
            if (blockedBy == null && !walker) continue

            val attackerPower = CombatDamageUtils.getAssignedCombatDamage(state, projected, attackerId, cardRegistry, predicateEvaluator = predicateEvaluator)
            if (attackerPower <= 0) continue

            val orderedBlockers = attackerContainer.get<DamageAssignmentOrderComponent>()?.orderedBlockers
                ?: blockedBy?.blockerIds.orEmpty()
            val liveBlockers = orderedBlockers.filter { it in battlefield }
            val trample = over || projected.hasKeyword(attackerId, Keyword.TRAMPLE)
            if (liveBlockers.isEmpty() && (!walker || (blockedBy != null && !trample))) continue

            val attackingPlayer = projected.getController(attackerId) ?: continue
            val chooser = CombatDamageUtils.combatDamageChooser(
                state, projected, attackerId, CombatDamageUtils.CombatSide.ATTACKER,
                defaultChooser = attackingPlayer, activePlayerId = state.activePlayerId ?: attackingPlayer,
            )

            assigning.add(
                PlanCandidate(
                    attackerId = attackerId,
                    attackerName = attackerCard.name,
                    attackingComponent = attackingComponent,
                    chooser = chooser.playerId,
                    orderConstrained = chooser.orderConstrained,
                    availablePower = attackerPower,
                    liveBlockers = liveBlockers,
                    tramples = trample && (live || fallback != null) && (liveBlockers.isNotEmpty() || over),
                    damageTarget = fallback ?: defender,
                    overflowPlayer = if (over && walker) projected.getController(defender) else null,
                )
            )
        }

        // One with a single creature to assign to has no choice of its own, but what it assigns there
        // counts toward the lethal damage a trampler has to assign to the same creature (CR 702.19b).
        val trampledOver = assigning.filter { it.tramples }.flatMapTo(mutableSetOf()) { it.liveBlockers }
        val walkers = assigning.filter { it.overflowPlayer != null }.map { it.damageTarget }.toSet()
        val candidates = assigning.filter {
            it.divides || it.liveBlockers.any { blocker -> blocker in trampledOver || blocker in walkers } ||
                (it.liveBlockers.isEmpty() && it.damageTarget in walkers)
        }

        val dividingBlockers = state.findEntitiesWith<BlockingComponent>().filter { (blockerId, blocking) ->
            blockerId in battlefield &&
                blocking.blockedAttackerIds.count { it in battlefield } >= 2 &&
                state.getEntity(blockerId)?.has<DamageAssignmentComponent>() != true &&
                dealsDamageThisStep(state, projected, blockerId, firstStrike) &&
                CombatDamageUtils.getAssignedCombatDamage(
                    state, projected, blockerId, cardRegistry, predicateEvaluator = predicateEvaluator) > 0
        }.map { it.first }

        if (candidates.isEmpty() && dividingBlockers.isEmpty()) return null
        return emitCombatResolutionDecision(state, projected, candidates, dividingBlockers, firstStrike)
    }

    private fun emitCombatResolutionDecision(
        state: GameState,
        projected: ProjectedState,
        candidates: List<PlanCandidate>,
        dividingBlockers: List<EntityId>,
        firstStrike: Boolean,
    ): ExecutionResult {
        val battlefield = state.getBattlefield()
        val blockerIds = candidates.flatMap { it.liveBlockers }.toSet() + dividingBlockers
        val defenderIds = candidates.flatMap { listOfNotNull(it.damageTarget, it.overflowPlayer) }.toSet()

        // An attacker with nothing to choose is still a node, without edges of its own, when a
        // blocker divides damage among it and another: whoever chooses needs to see what it can take.
        val candidateIds = candidates.map { it.attackerId }
        val onlyDamaged = dividingBlockers.asSequence()
            .flatMap { state.getEntity(it)?.get<BlockingComponent>()?.blockedAttackerIds.orEmpty() }
            .filter { it in battlefield && it !in candidateIds }.distinct()
        val attackerNodes = (candidateIds + onlyDamaged).mapNotNull { attackerId ->
            val container = state.getEntity(attackerId) ?: return@mapNotNull null
            val attacking = container.get<AttackingComponent>() ?: return@mapNotNull null
            val candidate = candidates.find { it.attackerId == attackerId }
            ResolutionAttacker(
                id = attackerId,
                name = container.get<CardComponent>()?.name ?: return@mapNotNull null,
                power = projected.getPower(attackerId) ?: candidate?.availablePower ?: 0,
                toughness = projected.getToughness(attackerId) ?: 0,
                hasTrample = projected.hasKeyword(attackerId, Keyword.TRAMPLE),
                hasDeathtouch = projected.hasKeyword(attackerId, Keyword.DEATHTOUCH),
                hasFirstStrike = projected.hasKeyword(attackerId, Keyword.FIRST_STRIKE),
                hasDoubleStrike = projected.hasKeyword(attackerId, Keyword.DOUBLE_STRIKE),
                dealsDamageThisStep = dealsDamageThisStep(state, projected, attackerId, firstStrike),
                bandId = attacking.bandId,
                attackedDefenderId = attacking.defenderId,
                blockedByIds = candidate?.liveBlockers
                    ?: container.get<BlockedComponent>()?.blockerIds.orEmpty().filter { it in battlefield },
                markedDamage = container.get<DamageComponent>()?.amount ?: 0,
                lethalDamage = damageCalculator.damageStillLethal(state, attackerId),
            )
        }

        val blockerNodes = blockerIds.mapNotNull { blockerId ->
            val container = state.getEntity(blockerId) ?: return@mapNotNull null
            val card = container.get<CardComponent>() ?: return@mapNotNull null
            val blocking = container.get<BlockingComponent>()
            ResolutionBlocker(
                id = blockerId,
                name = card.name,
                power = projected.getPower(blockerId) ?: 0,
                toughness = projected.getToughness(blockerId) ?: 0,
                hasDeathtouch = projected.hasKeyword(blockerId, Keyword.DEATHTOUCH),
                hasFirstStrike = projected.hasKeyword(blockerId, Keyword.FIRST_STRIKE),
                hasDoubleStrike = projected.hasKeyword(blockerId, Keyword.DOUBLE_STRIKE),
                dealsDamageThisStep = dealsDamageThisStep(state, projected, blockerId, firstStrike),
                blockedAttackerIds = blocking?.blockedAttackerIds.orEmpty(),
                orderedAttackers = container.get<AttackerOrderComponent>()?.orderedAttackers
                    ?: blocking?.blockedAttackerIds.orEmpty(),
                markedDamage = container.get<DamageComponent>()?.amount ?: 0,
                lethalDamage = damageCalculator.damageStillLethal(state, blockerId),
            )
        }

        val defenderNodes = defenderIds.mapNotNull { defenderId ->
            val container = state.getEntity(defenderId) ?: return@mapNotNull null
            val isPlayer = container.get<LifeTotalComponent>() != null && container.get<CardComponent>() == null
            when {
                isPlayer -> ResolutionDefender(defenderId, ResolutionTargetKind.PLAYER, "Player",
                    state.lifeTotal(defenderId)) // CR 810.9a — team's shared total
                projected.isPlaneswalker(defenderId) -> ResolutionDefender(defenderId, ResolutionTargetKind.PLANESWALKER,
                    container.get<CardComponent>()?.name ?: "Planeswalker",
                    container.get<CountersComponent>()?.getCount(CounterType.LOYALTY))
                // A battle's remaining "life" is its defense — its defense-counter count
                // (CR 310.4c) — so the damage-division UI can show how much is left to remove.
                else -> ResolutionDefender(defenderId, ResolutionTargetKind.BATTLE,
                    container.get<CardComponent>()?.name ?: "Battle",
                    container.get<CountersComponent>()?.getCount(CounterType.DEFENSE))
            }
        }

        val edges = mutableListOf<DamageEdge>()

        // Attacker -> blocker edges, plus a trample drain to the defender. Defaults come from the
        // lethal-first default distribution; the player may re-divide freely within budget (CR 510.1c).
        val loyaltyLeft = defenderNodes.associate { it.id to (it.lifeOrLoyaltyOrDefense ?: 0) }.toMutableMap()
        for (c in candidates.sortedBy { it.overflowPlayer != null }) {
            val attacked = c.attackingComponent.defenderId
            val defaults = if (c.liveBlockers.isEmpty()) mapOf(attacked to c.availablePower)
                else damageCalculator.calculateAutoDamageDistribution(state, c.attackerId).assignments
            val defenderId = c.damageTarget
            // A planeswalker that blocked for itself and then stopped being one is only a blocker: what it
            // was dealt past lethal goes on to whoever the attacker now tramples over to (CR 702.19e).
            val auto = if (attacked != defenderId && attacked in c.liveBlockers) defaults + (attacked to minOf(
                defaults[attacked] ?: 0, damageCalculator.calculateLethalDamage(state, attacked, c.attackerId).lethalAmount
            )) else defaults
            val defendingBlocker = defenderId in c.liveBlockers
            val remaining = if (attacked in c.liveBlockers && attacked != defenderId) (defaults[attacked] ?: 0) - (auto[attacked] ?: 0)
                else auto[attacked] ?: 0
            val loyalty = loyaltyLeft.getOrDefault(defenderId, 0)
            val needed = if (defendingBlocker && c.overflowPlayer != null) {
                // A creature planeswalker blocking for itself receives one assignment that
                // must cover both lethal damage and loyalty before any can reach its controller.
                maxOf(loyalty, damageCalculator.calculateLethalDamage(state, defenderId, c.attackerId).lethalAmount)
            } else loyalty
            val excess = if (c.overflowPlayer != null) (remaining - needed).coerceAtLeast(0) else 0
            loyaltyLeft[defenderId] = (loyalty - remaining).coerceAtLeast(0)
            // With nothing left to trample over to, the last blocker takes the excess (CR 506.4c).
            val stranded = if (c.tramples || defendingBlocker) 0 else remaining
            for (blockerId in c.liveBlockers) {
                if (blockerId != defenderId && blockerId in loyaltyLeft) {
                    loyaltyLeft[blockerId] = (loyaltyLeft.getValue(blockerId) - auto.getOrDefault(blockerId, 0)).coerceAtLeast(0)
                }
                edges.add(
                    DamageEdge(
                        id = edgeId(c.attackerId, blockerId),
                        sourceId = c.attackerId,
                        targetId = blockerId,
                        direction = DamageEdgeDirection.ATTACKER_TO_BLOCKER,
                        amount = (auto[blockerId] ?: 0) +
                            (if (blockerId == c.liveBlockers.last()) stranded else 0) -
                            (if (blockerId == defenderId) excess else 0),
                        maximum = c.availablePower,
                        lethal = damageCalculator.calculateLethalDamage(state, blockerId, c.attackerId)
                            .lethalAmount,
                        orderConstrained = c.orderConstrained,
                        isTrampleDrain = false,
                        editableBy = c.chooser,
                    )
                )
            }
            if (!defendingBlocker && (c.tramples || c.liveBlockers.isEmpty())) {
                val container = state.getEntity(defenderId)
                val isPlayer = container?.get<LifeTotalComponent>() != null && container.get<CardComponent>() == null
                val direction = when {
                    isPlayer -> DamageEdgeDirection.ATTACKER_TO_PLAYER
                    projected.isPlaneswalker(defenderId) -> DamageEdgeDirection.ATTACKER_TO_PLANESWALKER
                    else -> DamageEdgeDirection.ATTACKER_TO_BATTLE
                }
                edges.add(
                    DamageEdge(
                        id = edgeId(c.attackerId, defenderId),
                        sourceId = c.attackerId,
                        targetId = defenderId,
                        direction = direction,
                        amount = remaining - excess,
                        maximum = c.availablePower,
                        lethal = 0,
                        orderConstrained = false,
                        isTrampleDrain = true,
                        editableBy = c.chooser,
                    )
                )
            }
            c.overflowPlayer?.let { player ->
                edges.add(DamageEdge(
                    id = edgeId(c.attackerId, player),
                    sourceId = c.attackerId,
                    targetId = player,
                    direction = DamageEdgeDirection.ATTACKER_TO_PLAYER,
                    amount = excess,
                    maximum = c.availablePower,
                    lethal = 0,
                    orderConstrained = false,
                    isTrampleDrain = true,
                    editableBy = c.chooser,
                ))
            }
        }

        // Blocker -> attacker edges for every blocker with damage to divide (CR 510.1d). Successive
        // blockers' defaults see what each attacker is already taking.
        val pendingDamage = damageCalculator.lethalTally(state)
        for (blocker in blockerNodes) {
            if (blocker.id !in dividingBlockers) continue
            val defaultChooser = projected.getController(blocker.id) ?: continue
            val chooser = CombatDamageUtils.combatDamageChooser(
                state, projected, blocker.id, CombatDamageUtils.CombatSide.BLOCKER,
                defaultChooser = defaultChooser, activePlayerId = state.activePlayerId ?: defaultChooser,
            )
            val orderedTargets = blocker.orderedAttackers.filter { it in battlefield }
            if (orderedTargets.isEmpty()) continue
            val blockerPower = CombatDamageUtils.getAssignedCombatDamage(state, projected, blocker.id, cardRegistry, predicateEvaluator = predicateEvaluator)
            if (blockerPower <= 0) continue
            val defaults = damageCalculator.calculateBlockerDamageDistribution(state, blocker.id, pendingDamage).assignments
            for (attackerId in orderedTargets) {
                val default = defaults[attackerId] ?: 0
                edges.add(
                    DamageEdge(
                        id = edgeId(blocker.id, attackerId),
                        sourceId = blocker.id,
                        targetId = attackerId,
                        direction = DamageEdgeDirection.BLOCKER_TO_ATTACKER,
                        amount = default,
                        maximum = blockerPower,
                        lethal = damageCalculator.calculateLethalDamage(state, attackerId, blocker.id)
                            .lethalAmount,
                        orderConstrained = chooser.orderConstrained,
                        isTrampleDrain = false,
                        editableBy = chooser.playerId,
                    )
                )
                pendingDamage.assign(blocker.id, attackerId, default)
            }
        }

        // CR 510.1 sequences assignment: attacker-side choosers act first, then any blocker-side
        // editor that isn't already queued. The resumer hands off to each chooser in turn.
        val attackerChoosers = attackerChoosersInOrder(candidates)
        val blockerChoosers = edges
            .filter { it.direction == DamageEdgeDirection.BLOCKER_TO_ATTACKER }
            .map { it.editableBy }
            .distinct()
            .filterNot { it in attackerChoosers }
        val choosers = attackerChoosers + blockerChoosers

        // Names here are the real card names; per-viewer face-down masking is applied downstream at
        // delivery time (DecisionMasker), since this one decision graph is shown to both choosers.
        // DecisionMasker hides a face-down name here only for a lone attacker, so name no other.
        val single = candidates.singleOrNull()?.takeIf { attackerNodes.size == 1 }
        val prompt = when {
            single != null -> "Assign ${single.attackerName}'s ${single.availablePower} combat damage"
            candidates.size > 1 -> "Assign combat damage for ${candidates.size} attackers"
            else -> "Assign combat damage"
        }
        val continuation = CombatResolutionContinuation(
            firstStrike = firstStrike,
            pendingChoosers = choosers,
        )
        return state.suspendForDecision(
            question = { decisionId ->
                CombatResolutionDecision(
                    id = decisionId,
                    playerId = choosers.first(),
                    prompt = prompt,
                    context = DecisionContext(
                        sourceId = candidates.firstOrNull()?.attackerId ?: blockerNodes.firstOrNull()?.id,
                        sourceName = single?.attackerName ?: "Combat damage",
                        phase = DecisionPhase.COMBAT,
                    ),
                    firstStrike = firstStrike,
                    attackers = attackerNodes,
                    blockers = blockerNodes,
                    defenders = defenderNodes,
                    edges = edges,
                    coChooserId = choosers.getOrNull(1),
                    undecidedSourceIds = undecidedSources(edges, choosers.drop(1)),
                )
            },
            answer = continuation
        )
    }

    /**
     * Who divides attackers' damage, in the order they are asked. The attacking players go first
     * (CR 510.1), except that whoever divides for a trampler waits for everyone else who divides
     * damage among its blockers: the lethal damage it has to assign depends on theirs (CR 702.19b),
     * and theirs is divided as they choose (CR 510.1c, 702.22j), whatever it assigns. Where two wait
     * for each other, the first counts only what is settled ([undecidedSources]).
     */
    private fun attackerChoosersInOrder(candidates: List<PlanCandidate>): List<EntityId> {
        val dividing = candidates.filter { it.divides }
        val waitsFor = dividing.groupBy { it.chooser }.mapValues { (chooser, own) ->
            val trampledOver = own.filter { it.tramples }.flatMapTo(mutableSetOf()) { it.liveBlockers }
            dividing.filter { it.chooser != chooser && it.liveBlockers.any(trampledOver::contains) }.mapTo(mutableSetOf()) { it.chooser }
        }
        val attackingPlayers = dividing.filter { it.orderConstrained }.map { it.chooser }
        val remaining = (attackingPlayers + dividing.map { it.chooser }).distinct().toMutableList()
        return buildList {
            while (remaining.isNotEmpty()) {
                val next = remaining.minBy { chooser -> waitsFor.getValue(chooser).count { it in remaining } }
                remaining.remove(next)
                add(next)
            }
        }
    }

    /** The sources one of [laterChoosers] still has a choice about; one with a single edge has none. */
    private fun undecidedSources(edges: List<DamageEdge>, laterChoosers: List<EntityId>): Set<EntityId> =
        edges.filter { it.editableBy in laterChoosers }.groupBy { it.sourceId }.filterValues { it.size > 1 }.keys

    /**
     * Re-pause the same logical combat-damage step for the next chooser, carrying the prior
     * chooser's locked-in amounts into the edges. Used by the resumer to sequence CR 510.1c
     * (attacker side then blocker side) and the CR 702.22j/k two-actor banding flow without
     * recomputing the graph.
     */
    internal fun repauseCombatResolution(
        state: GameState,
        previous: CombatResolutionDecision,
        remainingChoosers: List<EntityId>,
        latestAmounts: Map<String, Int>,
        firstStrike: Boolean,
    ): ExecutionResult {
        val nextChooser = remainingChoosers.first()
        val updatedEdges = previous.edges.map { edge ->
            latestAmounts[edge.id]?.let { edge.copy(amount = it) } ?: edge
        }
        return state.suspendForDecision(
            question = { decisionId ->
                previous.copy(
                    id = decisionId,
                    playerId = nextChooser,
                    coChooserId = remainingChoosers.getOrNull(1),
                    undecidedSourceIds = undecidedSources(updatedEdges, remainingChoosers.drop(1)),
                    edges = updatedEdges,
                )
            },
            answer = CombatResolutionContinuation(
                firstStrike = firstStrike,
                pendingChoosers = remainingChoosers,
            )
        )
    }

    // =========================================================================
    // Phase 1: Propose Damage Assignments
    // =========================================================================

    private fun proposeDamageAssignments(
        state: GameState,
        projected: ProjectedState,
        firstStrike: Boolean
    ): List<CombatDamageAssignment> {
        val assignments = mutableListOf<CombatDamageAssignment>()
        val attackers = state.findEntitiesWith<AttackingComponent>()

        for ((attackerId, attackingComponent) in attackers) {
            if (attackerId !in state.getBattlefield()) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            attackerContainer.get<CardComponent>() ?: continue

            val blockedBy = attackerContainer.get<BlockedComponent>()
            val orderedBlockers = attackerContainer.get<DamageAssignmentOrderComponent>()?.orderedBlockers
                ?: blockedBy?.blockerIds
                ?: emptyList()

            // Attacker damage
            if (dealsDamageThisStep(state, projected, attackerId, firstStrike)) {
                val power = CombatDamageUtils.getAssignedCombatDamage(state, projected, attackerId, cardRegistry, predicateEvaluator = predicateEvaluator)
                if (power > 0) {
                    val live = AttackedPermanents.hasLiveTarget(state, attackingComponent)
                    val over = projected.hasKeyword(attackerId, Keyword.TRAMPLE_OVER_PLANESWALKERS)
                    val fallback = if (!live && over && attackingComponent.attackedPlaneswalker)
                        attackingComponent.defendingPlayerId else null
                    val defenderIsLive = live || fallback != null
                    val damageTarget = fallback ?: attackingComponent.defenderId
                    val manualAssignment = attackerContainer.get<DamageAssignmentComponent>()
                    when {
                        manualAssignment != null && manualAssignment.assignments.isNotEmpty() -> {
                            // A chosen assignment can still name a target that has since left the
                            // battlefield. Per CR 702.19d, an attacker with trample whose blockers
                            // have been removed from combat assigns the freed-up damage to the
                            // defending player/planeswalker; without trample it is simply lost.
                            // (Assignments never cross a combat damage step — CR 510.1 makes each
                            // step a fresh division, and CombatManager
                            // .clearDamageAssignmentsForNewDamageStep drops the first-strike one.)
                            val defenderId = damageTarget
                            val hasTrample = (over || projected.hasKeyword(attackerId, Keyword.TRAMPLE)) && defenderIsLive
                            var trampleRedirect = 0
                            for ((targetId, damage) in manualAssignment.assignments) {
                                if (damage <= 0) continue
                                val targetIsLive = if (targetId == defenderId) defenderIsLive
                                    else if (over && targetId in state.turnOrder) true
                                    else targetId in state.getBattlefield()
                                if (targetIsLive) {
                                    assignments.add(CombatDamageAssignment(attackerId, targetId, damage))
                                } else if (hasTrample) {
                                    trampleRedirect += damage
                                }
                            }
                            if (trampleRedirect > 0) {
                                assignments.add(CombatDamageAssignment(attackerId, defenderId, trampleRedirect))
                            }
                        }
                        blockedBy == null -> {
                            // CR 510.1b: an unblocked creature attacking nothing assigns no damage.
                            if (defenderIsLive) {
                                assignments.add(CombatDamageAssignment(attackerId, damageTarget, power))
                            }
                        }
                        else -> {
                            val liveBlockers = blockedBy.blockerIds.filter { it in state.getBattlefield() }
                            if (liveBlockers.isNotEmpty()) {
                                val autoDist = damageCalculator.calculateAutoDamageDistribution(state, attackerId)
                                // Trample can't carry damage past the blockers to a planeswalker or
                                // battle that left combat (CR 506.4c); it stays with the last blocker.
                                var stranded = 0
                                var lastBlockerAssignment: Int? = null
                                for ((targetId, damage) in autoDist.assignments) {
                                    if (damage <= 0) continue
                                    if (targetId == attackingComponent.defenderId && !defenderIsLive) {
                                        stranded += damage
                                        continue
                                    }
                                    val recipient = if (targetId == attackingComponent.defenderId) damageTarget else targetId
                                    assignments.add(CombatDamageAssignment(attackerId, recipient, damage))
                                    if (targetId in liveBlockers) lastBlockerAssignment = assignments.lastIndex
                                }
                                if (stranded > 0 && lastBlockerAssignment != null) {
                                    val last = assignments[lastBlockerAssignment]
                                    assignments[lastBlockerAssignment] = last.copy(amount = last.amount + stranded)
                                }
                            } else if ((over || projected.hasKeyword(attackerId, Keyword.TRAMPLE)) && defenderIsLive) {
                                // CR 702.19d: Blocked attacker with trample and no remaining blockers
                                // assigns all damage to the defending player/planeswalker.
                                assignments.add(CombatDamageAssignment(attackerId, damageTarget, power))
                            }
                        }
                    }
                }
            }
        }

        // Blocker counterattack damage — each blocker divides its damage among attackers it blocks.
        // Per CR 510.1c, lethal damage checks must account for damage being assigned by other
        // creatures in the same combat damage step, so we track pending damage across all blockers.
        val pendingDamage = damageCalculator.lethalTally(state)
        val processedBlockers = mutableSetOf<EntityId>()
        for ((attackerId, _) in attackers) {
            if (attackerId !in state.getBattlefield()) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            val blockedBy = attackerContainer.get<BlockedComponent>()
            val orderedBlockers = attackerContainer.get<DamageAssignmentOrderComponent>()?.orderedBlockers
                ?: blockedBy?.blockerIds
                ?: emptyList()

            for (blockerId in orderedBlockers) {
                if (blockerId in processedBlockers) continue
                if (blockerId !in state.getBattlefield()) continue
                val blockerContainer = state.getEntity(blockerId) ?: continue
                blockerContainer.get<CardComponent>() ?: continue
                if (!dealsDamageThisStep(state, projected, blockerId, firstStrike)) continue
                val blockerPower = CombatDamageUtils.getAssignedCombatDamage(state, projected, blockerId, cardRegistry, predicateEvaluator = predicateEvaluator)
                if (blockerPower <= 0) continue

                processedBlockers.add(blockerId)

                val blockingComponent = blockerContainer.get<BlockingComponent>()
                val blockedAttackerIds = blockingComponent?.blockedAttackerIds ?: listOf(attackerId)

                // Honor a manual blocker assignment (CR 510.1c): the combat resolution board's
                // resumer writes the chosen blocker→attacker amounts into the blocker's
                // DamageAssignmentComponent. Targets no longer on the battlefield are dropped,
                // mirroring the attacker-side handling above.
                val manualBlockerAssignment = blockerContainer.get<DamageAssignmentComponent>()
                if (manualBlockerAssignment != null && manualBlockerAssignment.assignments.isNotEmpty()) {
                    for ((targetId, damage) in manualBlockerAssignment.assignments) {
                        if (damage <= 0) continue
                        if (targetId !in state.getBattlefield()) continue
                        assignments.add(CombatDamageAssignment(blockerId, targetId, damage))
                        pendingDamage.assign(blockerId, targetId, damage)
                    }
                    continue
                }

                if (blockedAttackerIds.size <= 1) {
                    // Blocking a single attacker — deal full damage
                    val targetId = blockedAttackerIds.firstOrNull() ?: attackerId
                    if (targetId in state.getBattlefield()) {
                        assignments.add(CombatDamageAssignment(blockerId, targetId, blockerPower))
                        pendingDamage.assign(blockerId, targetId, blockerPower)
                    }
                } else {
                    // Blocking multiple attackers — divide damage among them in order
                    val autoDist = damageCalculator.calculateBlockerDamageDistribution(
                        state, blockerId, pendingDamage
                    )
                    for ((targetId, damage) in autoDist.assignments) {
                        if (damage > 0) {
                            assignments.add(CombatDamageAssignment(blockerId, targetId, damage))
                            pendingDamage.assign(blockerId, targetId, damage)
                        }
                    }
                }
            }
        }

        return assignments
    }

    /**
     * Whether [creatureId] assigns combat damage in this step (CR 510.4). The first-strike step's
     * assigners are the creatures stamped as it began; the regular step's are the double
     * strikers plus every creature that wasn't one of the first step's assigners — not the ones
     * lacking first strike *now*, which CR 702.7c rules out in both directions.
     */
    private fun dealsDamageThisStep(state: GameState, projected: ProjectedState, creatureId: EntityId, firstStrike: Boolean): Boolean {
        val stamped = state.getEntity(creatureId)?.has<FirstStrikeStepAssignerComponent>() == true
        return if (firstStrike) {
            stamped
        } else {
            projected.hasKeyword(creatureId, Keyword.DOUBLE_STRIKE) || !stamped
        }
    }

    // =========================================================================
    // Phase 3: Apply Damage Assignments
    // =========================================================================

    private fun applyFinalDamageToPlayer(
        state: GameState,
        sourceId: EntityId,
        targetId: EntityId,
        effectiveAmount: Int,
        events: MutableList<GameEvent>,
        /** The player's Phyrexian Unlife gate, read once before the step's damage. */
        damagedAsThoughInfect: Boolean,
        /** Projection before the step's damage; source characteristics are read from it. */
        sourceProjected: ProjectedState
    ): GameState {
        var newState = state
        // Reduce life. Per CR 120.3a, damage to a player without infect causes that
        // player to lose that much life, so life-loss replacements (Bloodletter of
        // Aclazotz) modify the life total reduction here. Lifelink and tracking still
        // see the unmodified `effectiveAmount`.
        if (newState.getEntity(targetId)?.get<LifeTotalComponent>() == null) return newState
        // CR 810.9 — combat damage applies to the team's shared life total.
        val currentLife = newState.lifeTotal(targetId)
        // Read before trackDamageReceivedByPlayer marks the loss ("for the first time each turn").
        val firstLoss = DamageUtils.isFirstLifeLossThisTurn(newState, targetId)
        // CR 702.90b — damage from a source with infect gives poison counters (below) instead of
        // causing life loss, so the life-loss replacements never see it. Phyrexian Unlife deals
        // every source's damage to its controller as though it had infect.
        val hasInfect = damagedAsThoughInfect || DamageUtils.sourceHasInfect(newState, sourceProjected, sourceId)
        val (written, newLife) = if (hasInfect) newState to currentLife else {
            var lifeLossAmount = DamageUtils.applyStaticLifeLossModification(newState, targetId, effectiveAmount, predicateEvaluator = predicateEvaluator)
            lifeLossAmount = DamageUtils.applyLifeLossFloors(newState, targetId, currentLife, lifeLossAmount, predicateEvaluator = predicateEvaluator)
            DamageUtils.writeLifeReduction(newState, targetId, currentLife, GameLimits.subClamped(currentLife, lifeLossAmount), predicateEvaluator)
        }
        newState = written
        newState = DamageUtils.trackDamageReceivedByPlayer(
            newState, targetId, effectiveAmount, sourceId, isCombatDamage = true, causedLifeLoss = !hasInfect && newLife < currentLife
        )

        // Track combat damage: source dealt damage + dealt combat damage to player
        newState = DamageUtils.trackDamageDealt(
            newState, sourceId, effectiveAmount, isCombatDamage = true, recipient = DamageRecipientKind.Player
        )
        if (sourceId in newState.getBattlefield()) {
            newState = newState.updateEntity(sourceId) { container ->
                val priorRecipients = container.get<DealtCombatDamageToPlayersThisTurnComponent>()
                    ?.playerIds ?: emptySet()
                container.with(DealtCombatDamageToPlayersThisTurnComponent(priorRecipients + targetId))
            }
        }
        // Combat damage counts toward "sources you controlled dealt damage this turn" too.
        newState = DamageUtils.trackDamageSourceForController(
            newState, sourceId, amount = effectiveAmount,
            creatureHitPlayerInCombat = newState.projectedState.isCreature(sourceId)
        )
        newState = trackProwlDamageTypes(newState, sourceId, effectiveAmount, sourceProjected)
        // "Since your last turn" (Marchesa, Resolute Monarch) outlives this turn's marker.
        newState = newState.copy(
            playersDealtCombatDamageSinceTheirLastTurn = newState.playersDealtCombatDamageSinceTheirLastTurn + targetId
        )
        // Track that player was dealt combat damage this turn (boolean marker + running total).
        newState = newState.updateEntity(targetId) { container ->
            val priorCombat = container.get<CombatDamageReceivedThisTurnComponent>()?.amount ?: 0
            container.with(WasDealtCombatDamageThisTurnComponent)
                .with(CombatDamageReceivedThisTurnComponent(priorCombat + effectiveAmount))
        }

        val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Creature"
        events.add(DamageDealtEvent(sourceId, targetId, effectiveAmount, true,
            sourceName = sourceName, targetName = "Player", targetIsPlayer = true,
            sourcesFirstToPlayersThisTurn = DamageUtils.isFirstDamageToPlayersThisTurn(state, sourceId),
            sourceAttachmentIds = attachmentIdsOf(state, sourceId),
            sourceLastKnown = captureDamageSource(state, sourceId)))
        if (!hasInfect) events.add(LifeChangedEvent(targetId, currentLife, newLife, LifeChangeReason.DAMAGE, firstLoss))

        // Commander damage (CR 903.10a)
        newState = accumulateCommanderDamage(newState, sourceId, targetId, effectiveAmount)

        // Infect's poison (CR 120.3b) and toxic's (CR 120.3g) are separate results of the same
        // damage, so a creature with both gives the sum.
        val poisonAmount = (if (hasInfect) effectiveAmount else 0) +
            getToxicAmount(newState, sourceProjected, sourceId)
        newState = DamageUtils.givePoisonCounters(newState, targetId, poisonAmount,
            sourceProjected.getController(sourceId), events, predicateEvaluator)

        return newState
    }

    /**
     * Prowl (CR 702.76a): record the creature types [sourceId] had as it dealt combat damage to a
     * player on its controller, so a later prowl spell sharing any of them may be cast for its
     * prowl cost. Read from the projection before the step's damage, the same one every other
     * source characteristic comes from, so the source's types are those "at the time it dealt
     * that damage" even if it dies to the same step's damage.
     */
    private fun trackProwlDamageTypes(
        state: GameState,
        sourceId: EntityId,
        amount: Int,
        sourceProjected: ProjectedState
    ): GameState {
        if (amount <= 0) return state
        val controllerId = sourceProjected.getController(sourceId) ?: return state
        val types = sourceProjected.getSubtypes(sourceId)
            .filterTo(mutableSetOf()) { com.wingedsheep.sdk.core.CardType.CREATURE in com.wingedsheep.sdk.core.Subtype.correlatedCardTypes(it) }
        if (types.isEmpty()) return state
        val prior = state.getEntity(controllerId)
            ?.get<com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent>()
            ?.creatureTypes ?: emptySet()
        if (prior.containsAll(types)) return state
        return state.updateEntity(controllerId) { container ->
            container.with(com.wingedsheep.engine.state.components.player.ProwlDamageTypesThisTurnComponent(prior + types))
        }
    }

    private fun removeCountersForDamage(
        state: GameState,
        sourceId: EntityId,
        targetId: EntityId,
        amount: Int,
        counterType: com.wingedsheep.sdk.core.CounterType,
        events: MutableList<GameEvent>
    ): GameState {
        var newState = state
        val counters = newState.getEntity(targetId)?.get<CountersComponent>() ?: CountersComponent()
        val currentCount = counters.getCount(counterType)
        // A loyalty floor (Deification) keeps counters on without changing the damage dealt.
        val removed = if (counterType == com.wingedsheep.sdk.core.CounterType.LOYALTY) {
            DamageUtils.loyaltyRemovedByDamage(
                state, targetId, currentCount, amount, sourceId, isCombatDamage = true, predicateEvaluator = predicateEvaluator
            )
        } else amount.coerceAtMost(currentCount)
        newState = newState.updateEntity(targetId) { container ->
            WasDealtDamageThisTurnComponent.markedOn(container, isCombatDamage = true)
                .with(counters.withRemoved(counterType, removed))
        }

        // Combat damage that takes a Siege's last defense counter defeats it (CR 310.12b). Arm the
        // marker so the state-based action that runs before this turn's trigger-detection pass
        // leaves the battle alone long enough for its defeat trigger to be put on the stack — see
        // DefeatTriggerArmedComponent.
        if (counterType == com.wingedsheep.sdk.core.CounterType.DEFENSE &&
            currentCount in 1..amount &&
            Battles.isSiege(newState, targetId)
        ) {
            newState = newState.updateEntity(targetId) { container ->
                container.with(com.wingedsheep.engine.state.components.battlefield.DefeatTriggerArmedComponent)
            }
        }

        // CR 120.4a — excess damage to a planeswalker / battle is the amount above its loyalty /
        // defense, measured before the counters come off.
        val excess = (amount - currentCount).coerceAtLeast(0)
        newState = DamageUtils.trackExcessDamageToPermanent(newState, state.projectedState, targetId, excess)

        newState = DamageUtils.trackDamageDealt(
            newState, sourceId, amount, isCombatDamage = true,
            // A planeswalker or battle; a creature planeswalker is also a creature.
            recipient = if (newState.projectedState.isCreature(targetId)) DamageRecipientKind.Creature else null
        )
        // Combat damage counts toward "sources you controlled dealt damage this turn" too.
        newState = DamageUtils.trackDamageSourceForController(newState, sourceId, amount = amount)
        // Planeswalkers (not battles) join the source's "dealt damage to this game" memory, the
        // player half of which is recorded in DamageUtils.trackDamageReceivedByPlayer (The Fallen).
        if (counterType == com.wingedsheep.sdk.core.CounterType.LOYALTY) {
            newState = DamageUtils.markDealtDamageToThisGame(newState, sourceId, targetId, amount, isCombatDamage = true)
            newState = DamageUtils.trackDamageSourceLki(newState, sourceId, targetId, amount)
        }

        val sourceName = newState.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Creature"
        val defaultName = if (counterType == com.wingedsheep.sdk.core.CounterType.LOYALTY) "Planeswalker" else "Battle"
        val targetName = newState.getEntity(targetId)?.get<CardComponent>()?.name ?: defaultName
        events.add(DamageDealtEvent(sourceId, targetId, amount, true,
            sourceName = sourceName, targetName = targetName, targetIsPlayer = false,
            targetLastKnown = captureLastKnown(state, targetId)
                .copy(damageSources = damagedBySourcesOf(newState, targetId)),
            excessAmount = excess,
            sourceAttachmentIds = attachmentIdsOf(state, sourceId),
            sourceLastKnown = captureDamageSource(state, sourceId)))
        // Loyalty and defense alike: damage *removes* counters (CR 120.3c / 120.3h), so the ordinary
        // counters-removed event is emitted and "whenever one or more loyalty counters are removed"
        // (Chandra, Fire Artisan) sees it. [SimultaneousDamage.coalesceCounterRemovals] merges one recipient's removals
        // across the step into one event.
        if (removed > 0) {
            events.add(
                com.wingedsheep.engine.core.CountersRemovedEvent(
                    targetId, counterType, removed, targetName,
                    remainingCount = currentCount - removed
                )
            )
        }

        return newState
    }

    /**
     * Final damage dealing — no more modification. Marks damage on creature or reduces player life.
     * Handles both player and creature targets (needed for damage redirection to players).
     */
    private fun dealFinalDamage(
        state: GameState,
        sourceId: EntityId,
        targetId: EntityId,
        incomingAmount: Int,
        events: MutableList<GameEvent>,
        damagedAsThoughInfect: Set<EntityId>,
        /** Projection before the step's damage; source characteristics are read from it. */
        sourceProjected: ProjectedState
    ): GameState {
        if (incomingAmount <= 0) return state
        var newState = state

        val amount = incomingAmount

        val targetContainer = newState.getEntity(targetId) ?: return newState
        val isPlayer = targetContainer.get<LifeTotalComponent>() != null &&
                       targetContainer.get<CardComponent>() == null
        val projected = newState.projectedState
        val isPlaneswalker = !isPlayer && projected.isPlaneswalker(targetId)
        val isBattle = !isPlayer && !isPlaneswalker && projected.isBattle(targetId)

        if (isPlayer) {
            return applyFinalDamageToPlayer(newState, sourceId, targetId, amount, events, targetId in damagedAsThoughInfect, sourceProjected)
        } else if (isPlaneswalker || isBattle) {
            if (targetId !in newState.getBattlefield()) return newState
            val counterType = if (isPlaneswalker) com.wingedsheep.sdk.core.CounterType.LOYALTY
            else com.wingedsheep.sdk.core.CounterType.DEFENSE
            newState = removeCountersForDamage(newState, sourceId, targetId, amount, counterType, events)
        } else {
            if (targetId !in newState.getBattlefield()) return newState
            val projected = newState.projectedState
            // Wither (CR 702.80) and infect (CR 702.90c) both deal damage to creatures as -1/-1
            // counters (CR 120.3d).
            val hasWither = sourceProjected.hasKeyword(sourceId, Keyword.WITHER) ||
                DamageUtils.sourceHasInfect(newState, sourceProjected, sourceId) ||
                DamageUtils.dealtDamageAsThoughWither(newState, targetId, predicateEvaluator)
            // Excess damage (CR 120.4a): damage past lethal, whether it is marked or dealt as
            // wither's -1/-1 counters (CR 702.80a). With deathtouch any damage greater than 1 is
            // excess — lethal collapses to a flat 1 regardless of marked damage (CR 120.4a refs
            // 702.2). Trample is already removed by combat damage assignment, so any damage that
            // reaches this creature was assigned to it — the leftover above lethal is excess.
            val lethalNeeded = if (sourceProjected.hasKeyword(sourceId, Keyword.DEATHTOUCH)) 1
            else (projected.lethalDamageThreshold(targetId) -
                (newState.getEntity(targetId)?.get<DamageComponent>()?.amount ?: 0)).coerceAtLeast(0)
            val excess = (amount - lethalNeeded).coerceAtLeast(0)
            if (hasWither) {
                // Wither (CR 702.80): damage to creatures is dealt in the form of -1/-1 counters,
                // a counter placement the placement replacements see like any other.
                val witherCounters = ReplacementEffectUtils.applyCounterPlacementModifiers(
                    newState, targetId, CounterType.MINUS_ONE_MINUS_ONE, amount,
                    placerId = sourceProjected.getController(sourceId), predicateEvaluator = predicateEvaluator, byEffect = true
                )
                if (witherCounters > 0) {
                    val counters = newState.getEntity(targetId)?.get<CountersComponent>() ?: CountersComponent()
                    newState = newState.updateEntity(targetId) { container ->
                        container.with(counters.withAdded(CounterType.MINUS_ONE_MINUS_ONE, witherCounters))
                    }
                    // The wither source's controller is the player putting the -1/-1 counters on, so
                    // record both axes; on the usual "opponent's creature withers yours" board that
                    // resolves to a placement *not* made by the target's controller.
                    val (afterMark, firstThisTurn, firstOfTypeThisTurn) =
                        com.wingedsheep.engine.handlers.effects.DamageUtils.recordCounterPlacement(
                            newState,
                            targetId,
                            CounterType.MINUS_ONE_MINUS_ONE,
                            placerId = sourceProjected.getController(sourceId),
                        )
                    newState = afterMark
                    events.add(CountersAddedEvent(targetId, CounterType.MINUS_ONE_MINUS_ONE, witherCounters,
                        newState.getEntity(targetId)?.get<CardComponent>()?.name ?: "Creature", firstThisTurn, firstOfTypeThisTurn = firstOfTypeThisTurn,
                        placedBy = sourceProjected.getController(sourceId)))
                }
                // Wither only changes the FORM of the damage (CR 702.80a); the creature was still
                // dealt damage by this source, so a deathtouch source still marks it for
                // destruction as an SBA (CR 702.2b / 704.5h) even though nothing is marked as
                // normal damage. Record the deathtouch flag without marking damage.
                if (sourceProjected.hasKeyword(sourceId, Keyword.DEATHTOUCH)) {
                    newState = newState.updateEntity(targetId) { container ->
                        val existing = container.get<DamageComponent>()
                        container.with((existing ?: DamageComponent(0)).copy(deathtouchDamageReceived = true))
                    }
                }
            } else {
                val existingDamage = newState.getEntity(targetId)?.get<DamageComponent>()
                val hasDeathtouch = sourceProjected.hasKeyword(sourceId, Keyword.DEATHTOUCH)
                newState = newState.updateEntity(targetId) { container ->
                    val source = state.objectRef(sourceId)
                    container.with(existingDamage?.mark(source, amount, hasDeathtouch)
                        ?: DamageComponent(amount, hasDeathtouch, source))
                }
            }
            newState = DamageUtils.trackExcessDamageToPermanent(newState, projected, targetId, excess)
            // Mark creature as having been dealt damage this turn
            newState = newState.updateEntity(targetId) { container ->
                WasDealtDamageThisTurnComponent.markedOn(container, isCombatDamage = true)
            }
            // Track that source dealt damage
            newState = DamageUtils.trackDamageDealt(
                newState, sourceId, amount, isCombatDamage = true, recipient = DamageRecipientKind.Creature
            )
            // Combat damage counts toward "sources you controlled dealt damage this turn" too.
            newState = DamageUtils.trackDamageSourceForController(newState, sourceId, amount = amount)
            newState = DamageUtils.trackDamageDealtToCreature(newState, sourceId, targetId)
            // Snapshot the source's last-known controller / subtypes onto the recipient so observer
            // death triggers ("a creature dealt damage this turn by a Spider you controlled dies",
            // Shelob) can match the source even after it dies in the same combat (CR 608.2h).
            newState = DamageUtils.trackDamageSourceLki(newState, sourceId, targetId, amount)
            // Per-player tally too (Grothama's "damage dealt to it this turn by sources they
            // controlled") — combat damage counts as much as fight or burn damage does.
            newState = DamageUtils.trackDamageDealtByPlayer(newState, sourceId, targetId, amount)
            newState = DamageUtils.applyDoomedRidersToDamagedCreature(newState, sourceId, targetId)
            val sourceName = newState.getEntity(sourceId)?.get<CardComponent>()?.name ?: "Creature"
            val targetName = newState.getEntity(targetId)?.get<CardComponent>()?.name ?: "Creature"
            val targetIsFaceDown = newState.getEntity(targetId)?.has<FaceDownComponent>() == true
            // Capture the recipient as it is now, while it's still on the battlefield. Combat-damage
            // SBAs move a dead creature (and sweep a dead token) before trigger detection, so
            // recipient-based triggers ("a creature you control / an opponent controls is dealt
            // damage") rely on this last-known information to still match (CR 603.10). The source
            // gets the same: a token that traded with this creature is gone by detection, and
            // "a source you control deals damage" observers read it from here.
            events.add(DamageDealtEvent(sourceId, targetId, amount, true,
                sourceName = sourceName, targetName = targetName, targetIsPlayer = false, targetWasFaceDown = targetIsFaceDown,
                targetLastKnown = captureLastKnown(newState, targetId), excessAmount = excess,
                sourceAttachmentIds = attachmentIdsOf(newState, sourceId),
                sourceLastKnown = captureDamageSource(newState, sourceId)))
        }

        return newState
    }

    /**
     * Toxic (CR 702.164c): combat damage to a player also gives them that many poison counters.
     * The creature's controller gives them, so that controller is the placer a "whenever you put
     * counters" trigger reads. The counters go through the same placement replacements as any other
     * counter placement — a poison cap (Melira, the Living Cure) cuts them and locks the player out.
     */
    /**
     * Toxic N total — printed and granted flow through the same projected `TOXIC_<n>`
     * keyword form (see [com.wingedsheep.engine.state.components.identity.ToxicComponent]
     * + [com.wingedsheep.engine.mechanics.layers.StateProjector]). Sums per-instance counts
     * across all `TOXIC_<n>` strings. A bare `TOXIC` keyword without a count contributes
     * zero, by design — only `KeywordAbility.Numeric(Keyword.TOXIC, n)` (or a granted toxic effect) grants
     * combat poison.
     */
    private fun getToxicAmount(state: GameState, projected: ProjectedState, sourceId: EntityId): Int {
        if (sourceId !in state.getBattlefield()) return 0
        val sourceContainer = state.getEntity(sourceId) ?: return 0
        if (sourceContainer.hasHiddenText) return 0

        return projected.getKeywords(sourceId).sumOf { parseToxic(it) }
    }

    private fun parseToxic(keyword: String): Int {
        if (!keyword.startsWith("TOXIC_")) return 0
        return keyword.removePrefix("TOXIC_").toIntOrNull() ?: 0
    }

    // =========================================================================
    // Lifelink
    // =========================================================================

    private fun applyLifelinkFromDamageEvents(
        state: GameState,
        existingEvents: List<GameEvent>,
        projected: ProjectedState
    ): Pair<GameState, List<GameEvent>> {
        val damageBySource = mutableMapOf<EntityId, Int>()
        for (event in existingEvents) {
            if (event !is DamageDealtEvent) continue
            val sourceId = event.sourceId ?: continue
            if (!projected.hasKeyword(sourceId, Keyword.LIFELINK.name)) continue
            damageBySource[sourceId] = (damageBySource[sourceId] ?: 0) + event.amount
        }

        if (damageBySource.isEmpty()) return state to emptyList()

        var newState = state
        val lifelinkEvents = mutableListOf<GameEvent>()

        for ((sourceId, totalDamage) in damageBySource) {
            val controllerId = projected.getController(sourceId) ?: continue
            // Route through the shared primitive so prevention (Sulfuric Vortex) and the
            // ModifyLifeGain pipeline (Alhammarret's Archive, Leyline of Hope) apply to combat
            // lifelink the same way they do to noncombat lifelink and direct GainLife effects.
            // No spell or ability deals combat damage, so none causes the gain (Rain of Gore's ruling).
            val (gainedState, gainEvent) = DamageUtils.gainLife(newState, controllerId, totalDamage, causeControllerId = null, predicateEvaluator = predicateEvaluator)
            newState = gainedState
            if (gainEvent != null) lifelinkEvents.add(gainEvent)
        }

        return newState to lifelinkEvents
    }

    // =========================================================================
    // Lethal Damage Check
    // =========================================================================

    private fun checkLethalDamage(state: GameState): Pair<GameState, List<GameEvent>> {
        val newState = state
        val events = mutableListOf<GameEvent>()

        val projected = state.projectedState

        for ((entityId, container) in state.entities) {
            container.get<CardComponent>() ?: continue
            if (!projected.isCreature(entityId)) continue

            val damageComponent = container.get<DamageComponent>() ?: continue
            val damage = damageComponent.amount
            if (damage <= 0) continue

            projected.getToughness(entityId) ?: continue
        }

        return newState to events
    }

    /**
     * Accumulate post-prevention combat damage onto `state.commanderDamage` when [sourceId] is a
     * non-token commander dealing combat damage to a player (CR 903.10a). Token copies are NOT
     * the commander and never carry [CommanderComponent], so the [TokenComponent] guard is a
     * defense-in-depth check rather than a substantive gate. Returns [state] unchanged when the
     * source isn't a commander or the amount is non-positive.
     */
    private fun accumulateCommanderDamage(
        state: GameState,
        sourceId: EntityId,
        targetPlayerId: EntityId,
        amount: Int,
    ): GameState {
        if (amount <= 0) return state
        val container = state.getEntity(sourceId) ?: return state
        if (container.has<TokenComponent>()) return state
        container.get<CommanderComponent>() ?: return state
        return state.recordCommanderDamage(sourceId, targetPlayerId, amount)
    }
}
