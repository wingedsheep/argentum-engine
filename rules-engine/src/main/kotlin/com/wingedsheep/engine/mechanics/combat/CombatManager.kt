package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.PutIntoGraveyardThisTurnComponent
import com.wingedsheep.engine.state.components.combat.*
import com.wingedsheep.engine.state.components.player.BlockerCountLimitThisCombatComponent
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.engine.mechanics.combat.rules.AttackDefenderRule
import com.wingedsheep.engine.mechanics.combat.rules.AttackRestrictionRule
import com.wingedsheep.engine.mechanics.combat.rules.BlockEvasionRule
import com.wingedsheep.engine.mechanics.combat.rules.defaultAttackDefenderRules
import com.wingedsheep.engine.mechanics.combat.rules.defaultAttackRestrictionRules
import com.wingedsheep.engine.mechanics.combat.rules.defaultBlockEvasionRules

/**
 * Manages combat flow: attackers, blockers, damage.
 *
 * This is a thin facade that delegates to phase-specific managers:
 * - [AttackPhaseManager] — declare attackers, attack validation, attack taxes
 * - [BlockPhaseManager] — declare blockers, block validation, evasion, block taxes
 * - [CombatDamageManager] — combat damage calculation and application
 *
 * Combat proceeds through these steps:
 * 1. Beginning of combat step
 * 2. Declare attackers step
 * 3. Declare blockers step
 * 4. Combat damage step (first strike, then regular)
 * 5. End of combat step
 */
class CombatManager(
    private val zones: ZoneTransitionService,
    private val cardRegistry: CardRegistry,
    private val manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
    private val damageCalculator: DamageCalculator = DamageCalculator(cardRegistry, predicateEvaluator = zones.predicateEvaluator),
    private val blockEvasionRules: List<BlockEvasionRule> = defaultBlockEvasionRules(zones.predicateEvaluator),
    private val attackRestrictionRules: List<AttackRestrictionRule> = defaultAttackRestrictionRules(predicateEvaluator = zones.predicateEvaluator),
    private val attackDefenderRules: List<AttackDefenderRule> = defaultAttackDefenderRules(predicateEvaluator = zones.predicateEvaluator)
) {
    internal val attackPhase = AttackPhaseManager(cardRegistry, attackRestrictionRules, attackDefenderRules, manaAbilitySideEffectExecutor, zones)
    internal val blockPhase = BlockPhaseManager(cardRegistry, blockEvasionRules, manaAbilitySideEffectExecutor, zones)
    private val damagePhase = CombatDamageManager(zones, cardRegistry, damageCalculator)

    // =========================================================================
    // Declare Attackers
    // =========================================================================

    fun declareAttackers(
        state: GameState,
        attackingPlayer: EntityId,
        attackers: Map<EntityId, EntityId>,
        bands: List<Set<EntityId>> = emptyList()
    ): ExecutionResult = attackPhase.declareAttackers(state, attackingPlayer, attackers, bands)

    fun isValidAttacker(state: GameState, attackerId: EntityId, attackingPlayer: EntityId): Boolean =
        attackPhase.isValidAttacker(state, attackerId, attackingPlayer)

    fun isRestrictedFromAllDefenders(state: GameState, attackerId: EntityId, attackingPlayer: EntityId): Boolean =
        attackPhase.isRestrictedFromAllDefenders(state, attackerId, attackingPlayer)

    fun legalDefendersFor(
        state: GameState,
        attackerId: EntityId,
        attackingPlayer: EntityId,
        candidates: List<EntityId>,
    ): List<EntityId> = attackPhase.legalDefendersFor(state, attackerId, attackingPlayer, candidates)

    fun boundAttackDefenders(state: GameState, attackingPlayer: EntityId): Map<EntityId, Set<EntityId>> =
        attackPhase.boundAttackDefenders(state, attackingPlayer)

    // =========================================================================
    // Declare Blockers
    // =========================================================================

    fun declareBlockers(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>
    ): ExecutionResult = blockPhase.declareBlockers(state, blockingPlayer, blockers)

    fun beginBlockerPiles(state: GameState, blockingPlayer: EntityId): ExecutionResult =
        blockPhase.beginBlockerPiles(state, blockingPlayer)

    fun resolveBlockerPiles(state: GameState, continuation: BlockerPilesContinuation,
                          response: PilesSplitResponse): ExecutionResult =
        blockPhase.resolveBlockerPiles(state, continuation, response)

    fun resolvePileRestrictions(state: GameState, continuation: BlockerPileRestrictionChoiceContinuation,
                                response: PilesSplitResponse): ExecutionResult =
        blockPhase.resolvePileRestrictions(state, continuation, response)

    fun canCreatureBlockAnyAttacker(state: GameState, blockerId: EntityId, blockingPlayer: EntityId): Boolean =
        blockPhase.canCreatureBlockAnyAttacker(state, blockerId, blockingPlayer)

    fun getMandatoryBlockerAssignments(state: GameState, blockingPlayer: EntityId): Map<EntityId, List<EntityId>> =
        blockPhase.getMandatoryBlockerAssignments(state, blockingPlayer)

    fun getMandatoryAttackers(state: GameState, attackingPlayer: EntityId): List<EntityId> =
        attackPhase.getMandatoryAttackers(state, attackingPlayer)

    // =========================================================================
    // Combat Damage
    // =========================================================================

    fun applyCombatDamage(state: GameState, firstStrike: Boolean = false): ExecutionResult =
        damagePhase.applyCombatDamage(state, firstStrike)

    /** Fix the first-strike combat damage step's assigners as the step begins (CR 510.4). */
    fun stampFirstStrikeStepAssigners(state: GameState): GameState =
        damagePhase.stampFirstStrikeStepAssigners(state)

    /**
     * Drop the damage assignments chosen in the first-strike combat damage step, so the regular
     * one assigns from scratch.
     *
     * CR 510.1 / 510.4: the second combat damage step is its own assignment — every creature that
     * still deals damage (double strikers, plus everything that had no first strike) announces a
     * fresh division. Carrying the first-strike [DamageAssignmentComponent] over is wrong whenever
     * first-strike damage killed only *some* of the blockers: the amounts aimed at the dead ones
     * would spill onto the defending player through trample, while the blockers still blocking
     * were never assigned the lethal damage CR 702.19b requires first.
     *
     * Only the assignment is cleared. Damage assignment *order* ([DamageAssignmentOrderComponent],
     * [AttackerOrderComponent]) is chosen once per combat and stays put.
     */
    fun clearDamageAssignmentsForNewDamageStep(state: GameState): GameState {
        var newState = state
        for ((entityId, _) in state.findEntitiesWith<DamageAssignmentComponent>()) {
            newState = newState.updateEntity(entityId) { container ->
                container.without<DamageAssignmentComponent>()
            }
        }
        return newState
    }

    /**
     * Re-pause the same combat damage step for the next chooser (CR 510.1c sequencing and the
     * CR 702.22j/k two-actor banding case). Delegates to [CombatDamageManager.repauseCombatResolution].
     */
    fun repauseCombatResolution(
        state: GameState,
        previous: CombatResolutionDecision,
        remainingChoosers: List<EntityId>,
        latestAmounts: Map<String, Int>,
        firstStrike: Boolean,
    ): ExecutionResult = damagePhase.repauseCombatResolution(
        state, previous, remainingChoosers, latestAmounts, firstStrike,
    )

    /** Carry on with the damage step once it is chosen whether [attackerId] assigns as though unblocked. */
    fun resumeAssignAsUnblocked(state: GameState, attackerId: EntityId, asUnblocked: Boolean, firstStrike: Boolean): ExecutionResult =
        damagePhase.resumeAssignAsUnblocked(state, attackerId, asUnblocked, firstStrike)

    // =========================================================================
    // End Combat
    // =========================================================================

    /**
     * "Attacks during its controller's next combat phase if able" ends with that combat phase
     * ([MustAttackNextCombatComponent]): drop it from creatures whose controller's turn this is,
     * or — for one marked after this combat's attackers were declared — arm it for the next one.
     * [projected] is read for control only, so the pre-cleanup projection serves.
     */
    private fun endNextCombatAttackRequirements(state: GameState, projected: ProjectedState): GameState {
        var newState = state
        for ((entityId, container) in state.entities) {
            val directed = container.get<MustAttackDefendersThisTurnComponent>()
            if (directed != null && !directed.thisCombat.isEmpty()) {
                newState = newState.updateEntity(entityId) {
                    if (directed.defenders.isEmpty()) it.without<MustAttackDefendersThisTurnComponent>()
                    else it.with(directed.copy(thisCombat = NamedAttackDefenders()))
                }
            }
            val mark = container.get<MustAttackNextCombatComponent>() ?: continue
            val controller = projected.getController(entityId) ?: continue
            if (!state.isActiveTurnFor(controller)) continue
            newState = newState.updateEntity(entityId) {
                if (mark.waitsOutCurrentCombat) it.with(MustAttackNextCombatComponent(waitsOutCurrentCombat = false))
                else it.without<MustAttackNextCombatComponent>()
            }
        }
        return newState
    }

    /**
     * A card put into a graveyard during this combat phase stops being "put there this combat"
     * once the phase ends (Storrev, Devkarin Lich); it stays "put there this turn".
     */
    private fun ComponentContainer.endingCombatGraveyardArrival(): ComponentContainer {
        val stamp = get<PutIntoGraveyardThisTurnComponent>() ?: return this
        return if (stamp.duringCombat) with(stamp.copy(duringCombat = false)) else this
    }

    /**
     * [combatPhaseRan] is false when the turn skipped every step of this combat phase (Fatespinner):
     * nothing is in combat, but no combat phase happened either, so "its controller's next combat
     * phase" is still to come.
     */
    fun endCombat(state: GameState, combatPhaseRan: Boolean = true): ExecutionResult {
        var newState = state.updateEntities { _, container ->
            container
                .without<AttackingComponent>()
                .without<BeingAttackedComponent>()
                .without<BlockingComponent>()
                .without<BlockedComponent>()
                .without<BlockersThisCombatComponent>()
                .without<CombatPartnersThisCombatComponent>()
                .without<DamageAssignmentComponent>()
                .without<DamageAssignmentOrderComponent>()
                .without<AttackerOrderComponent>()
                .without<FirstStrikeStepAssignerComponent>()
                .without<RequiresManualDamageAssignmentComponent>()
                .without<AttackersDeclaredThisCombatComponent>()
                .without<BlockersDeclaredThisCombatComponent>()
                .without<TeamBlockerChoicesComponent>()
                .without<BlockerCountLimitThisCombatComponent>()
                .without<AttackedThisCombatComponent>()
                .without<BlockedThisCombatComponent>()
                .without<PlayerAttackersThisCombatComponent>()
                .endingCombatGraveyardArrival()
        }

        // Roll only the attacking seats' records. A combat without an attack clears the old record,
        // while a skipped combat and other players' turns leave it alone.
        if (combatPhaseRan) state.activePlayerId?.let { active ->
            for (player in state.sharedTurnTeam(active)) {
                val attacks = state.getEntity(player)?.get<PlayerAttackersThisCombatComponent>()?.directAttacks.orEmpty()
                newState = newState.updateEntity(player) { seat ->
                    if (attacks.isEmpty()) seat.without<LastCombatAttacksComponent>()
                    else seat.with(LastCombatAttacksComponent(attacks))
                }
            }
        }

        // "You choose which creatures block this combat" (Odric, Master Tactician) ends with the
        // combat phase; "this turn" grants stay for any later combat phase this turn.
        newState = CombatDeclarationControl.endCombatGrants(newState)

        if (newState.enlistmentsThisCombat.isNotEmpty()) newState = newState.copy(enlistmentsThisCombat = emptyList())

        if (combatPhaseRan) newState = endNextCombatAttackRequirements(newState, state.projectedState)

        // Expire "until end of combat" effects (CR 511.2: they expire at the end of the combat
        // phase, which per CR 511.3 is once the end of combat step has ended — i.e. here, the same
        // point creatures leave combat). Nothing swept these before: `CleanupPhaseManager` dropped
        // them at end of turn with a "should already be removed" note, and no step ever removed
        // them, so a Murk Dwellers "+2/+0 until end of combat" stayed on through the postcombat
        // main phase. The counter-placement modifiers keep the same lifetime as the floating
        // effects, so both are swept together and the cleanup pass stays a safety net.
        val survivingFloating = newState.floatingEffects.filter { it.duration !is Duration.EndOfCombat }
        if (survivingFloating.size != newState.floatingEffects.size) {
            newState = newState.copy(floatingEffects = survivingFloating)
        }
        val survivingCounterModifiers = newState.activeCounterPlacementModifiers
            .filter { it.duration !is Duration.EndOfCombat }
        if (survivingCounterModifiers.size != newState.activeCounterPlacementModifiers.size) {
            newState = newState.copy(activeCounterPlacementModifiers = survivingCounterModifiers)
        }

        newState = endCombatAbilityGrants(newState)

        // Discard combat-duration mana (firebending, CR 702.189): "Any of this mana you still
        // have as combat ends will be lost." Ordinary (end-of-turn) mana is untouched. A player
        // controlling a ConvertEmptyingMana permanent (Ozai, the Phoenix King) instead has that
        // would-be-lost mana become its colour (CR 614.1a) — it survives combat as ordinary mana,
        // exactly as the step/phase-end emptying path already handles the general pool.
        val beforeManaLoss = newState
        val conversions = emptyingManaConversions(newState, cardRegistry)
        for (playerId in newState.turnOrder) {
            val pool = newState.getEntity(playerId)?.get<ManaPoolComponent>() ?: continue
            if (pool.restrictedMana.any { it.expiry == ManaExpiry.END_OF_COMBAT }) {
                newState = newState.updateEntity(playerId) { container ->
                    val convertTo = conversions[playerId]
                    if (convertTo != null) {
                        container.with(pool.convertExpired(ManaExpiry.END_OF_COMBAT, convertTo.color))
                    } else {
                        container.with(pool.clearExpired(ManaExpiry.END_OF_COMBAT))
                    }
                }
            }
        }

        val events = mutableListOf<com.wingedsheep.engine.core.GameEvent>()
        newState = com.wingedsheep.engine.core.applyManaLoss(
            beforeManaLoss, newState, cardRegistry, zones.predicateEvaluator, events,
        )
        return ExecutionResult.success(newState, events)
    }

    // =========================================================================
    // Queries
    // =========================================================================

    fun hasAttackers(state: GameState): Boolean =
        state.findEntitiesWith<AttackingComponent>().isNotEmpty()

    companion object {
        /** Ends the abilities and replacement effects granted "until end of combat" (CR 511.2). */
        fun endCombatAbilityGrants(state: GameState): GameState {
            fun ends(duration: Duration) = duration is Duration.EndOfCombat
            val nothingEnds = state.grantedTriggeredAbilities.none { ends(it.duration) } &&
                state.globalGrantedTriggeredAbilities.none { ends(it.duration) } &&
                state.grantedStateTriggeredAbilities.none { ends(it.duration) } &&
                state.grantedActivatedAbilities.none { ends(it.duration) } &&
                state.grantedStaticAbilities.none { ends(it.duration) } &&
                state.grantedReplacementEffects.none { ends(it.duration) } &&
                state.grantedKeywordAbilities.none { ends(it.duration) } &&
                state.playerActionPermissions.none { ends(it.action.duration) }
            if (nothingEnds) return state
            return state.copy(
                grantedTriggeredAbilities = state.grantedTriggeredAbilities.filterNot { ends(it.duration) },
                globalGrantedTriggeredAbilities = state.globalGrantedTriggeredAbilities.filterNot { ends(it.duration) },
                grantedStateTriggeredAbilities = state.grantedStateTriggeredAbilities.filterNot { ends(it.duration) },
                grantedActivatedAbilities = state.grantedActivatedAbilities.filterNot { ends(it.duration) },
                grantedStaticAbilities = state.grantedStaticAbilities.filterNot { ends(it.duration) },
                grantedReplacementEffects = state.grantedReplacementEffects.filterNot { ends(it.duration) },
                grantedKeywordAbilities = state.grantedKeywordAbilities.filterNot { ends(it.duration) },
                playerActionPermissions = state.playerActionPermissions.filterNot { ends(it.action.duration) },
            )
        }
    }
}
