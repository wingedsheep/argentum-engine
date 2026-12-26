package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.mechanics.mana.pickOptions
import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.effects.ZoneTransitionService
import com.wingedsheep.engine.handlers.effects.life.LifePaymentService
import com.wingedsheep.engine.state.LifePaymentPurpose
import com.wingedsheep.engine.mechanics.MaxGainAssignment
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.mechanics.combat.rules.TappedBlockBypass
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockersDeclaredThisCombatComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.player.BlockerCountLimitThisCombatComponent
import com.wingedsheep.engine.mechanics.combat.rules.BlockCheckContext
import com.wingedsheep.engine.mechanics.combat.rules.BlockEvasionRule
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.sdk.scripting.BlockerCountLimit
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.CantBeBlockedByFewerThan
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.CantBeBlockedUnlessAllDefendersBlock
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * Handles the declare blockers step of combat.
 *
 * Responsibilities:
 * - Validating individual blockers (creature eligibility, evasion, can't block)
 * - Menace requirements
 * - Must-be-blocked requirements (Alluring Scent, Taunting Elf)
 * - Provoke requirements
 * - Projected must-block requirements (Grand Melee)
 * - Block taxes (Whipgrass Entangler)
 * - Blocker order decisions for multiple blockers
 * - Mandatory blocker assignment queries
 */
internal class BlockPhaseManager(
    private val cardRegistry: CardRegistry,
    private val blockEvasionRules: List<BlockEvasionRule>,
    private val manaAbilitySideEffectExecutor: com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor,
    private val zones: ZoneTransitionService
) {
    private val predicateEvaluator = zones.predicateEvaluator
    private val conditionEvaluator = predicateEvaluator.conditions

    // A continuous goad can depend on final power. Check restrictions reading it only
    // after the power layers, when GoadRules and the attack declaration agree.
    private fun cantBlockWhileGoaded(state: GameState, blockerId: EntityId): Boolean {
        val goaded = com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsGoaded
        val restrictions = CombatStaticScan.collect(state, cardRegistry, predicateEvaluator) {
            (it as? com.wingedsheep.sdk.scripting.CantBlock)?.takeIf { restriction ->
                goaded in restriction.filter.baseFilter.statePredicates
            }
        }
        return restrictions.any {
            CombatStaticScan.covers(state, predicateEvaluator, it.holder, it.controller, it.ability.filter, blockerId)
        }
    }

    private fun publicName(state: GameState, entityId: EntityId): String =
        nameVisibleToAll(state, entityId, state.getEntity(entityId)?.get<CardComponent>()?.name ?: "Creature")
    /**
     * Validate and declare blockers.
     *
     * @param blockers Map of blocker entity ID to list of attackers being blocked
     */
    fun declareBlockers(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>
    ): ExecutionResult {
        if (!CombatDefenders.isDefendingPlayer(state, blockingPlayer)) {
            return ExecutionResult.error(state, "You are not defending this combat")
        }
        // The shared-turn team submits one declaration, validated as a whole.
        // Validate each blocker
        for ((blockerId, attackerIds) in blockers) {
            val validation = validateBlocker(state, blockingPlayer, blockerId, attackerIds)
            if (validation != null) {
                return ExecutionResult.error(state, validation)
            }
        }

        // Check menace requirements
        val menaceValidation = validateMenaceRequirements(state, blockers)
        if (menaceValidation != null) {
            return ExecutionResult.error(state, menaceValidation)
        }

        // Check "can't be blocked except by N or more creatures" (Troll of Khazad-dûm)
        val minBlockersValidation = validateMinBlockersRequirements(state, blockers)
        if (minBlockersValidation != null) {
            return ExecutionResult.error(state, minBlockersValidation)
        }

        // Check max-blocker restrictions on attackers (CantBeBlockedByMoreThan)
        val maxBlockersValidation = validateMaxBlockersRequirements(state, blockers)
        if (maxBlockersValidation != null) {
            return ExecutionResult.error(state, maxBlockersValidation)
        }

        // Check blocker-count caps: global (Dueling Grounds — "No more than one creature can block
        // each combat") and per player this combat (Mirri, Weatherlight Duelist's attack trigger).
        val blockerCountValidation = validateBlockerCountLimits(state, blockers.keys)
        if (blockerCountValidation != null) {
            return ExecutionResult.error(state, blockerCountValidation)
        }

        // Check co-blocker requirements (CR 509.1b — "can't block alone" / "can't block unless an
        // X also blocks"). Depends on the whole proposed blocker group, not the attacker, so it's
        // validated here rather than per-blocker. Mirrors the co-attacker check in declare-attackers.
        val coBlockerValidation = validateCoBlockerRequirements(state, state.projectedState, blockers.keys)
        if (coBlockerValidation != null) {
            return ExecutionResult.error(state, coBlockerValidation)
        }

        val eachRequirements = eachAttackerRequirements(state, blockingPlayer, blockers)
        if (eachRequirements != null) {
            if (eachRequirements != blockers) {
                return ExecutionResult.error(state, unmetRequirementMessage(state, blockers, eachRequirements))
            }
        } else {
            // Check "must be blocked" requirements (Alluring Scent, etc.)
            val mustBeBlockedValidation = validateMustBeBlockedRequirements(state, blockingPlayer, blockers)
            if (mustBeBlockedValidation != null) {
                return ExecutionResult.error(state, mustBeBlockedValidation)
            }

            // Check provoke "must block specific attacker" requirements
            val provokeValidation = validateProvokeRequirements(state, blockingPlayer, blockers)
            if (provokeValidation != null) {
                return ExecutionResult.error(state, provokeValidation)
            }

            // Check projected must-block requirements (Grand Melee)
            val projectedMustBlockValidation = validateProjectedMustBlockRequirements(state, blockingPlayer, blockers)
            if (projectedMustBlockValidation != null) {
                return ExecutionResult.error(state, projectedMustBlockValidation)
            }
        }

        val taps = CombatTapCosts.requirements(state, cardRegistry, predicateEvaluator, blockers.keys, blockers)
        if (taps.isNotEmpty()) {
            return CombatTapCosts.choose(state, predicateEvaluator,
                CombatTapSelectionContinuation(blockingPlayer, taps, blockers = blockers))
        }
        return beginBlockPayments(state, blockingPlayer, blockers, emptyList())
    }

    internal fun beginBlockPayments(
        state: GameState, blockingPlayer: EntityId, blockers: Map<EntityId, List<EntityId>>,
        tapPayments: List<CombatTapPayment>,
    ): ExecutionResult {
        // Calculate (but don't pay) the block tax. If non-zero, pause for the blocking
        // player to confirm — same reasoning as attack taxes: don't tap their mana
        // without consent.
        val projected = state.projectedState
        val lifeTaxes = CombatTaxes.blockLifePayments(state, cardRegistry, blockers, predicateEvaluator)
        for ((player, amount) in lifeTaxes) {
            if (!state.canPayLife(player, amount, LifePaymentPurpose.OTHER)) {
                return ExecutionResult.error(state, "Can't pay $amount life to block")
            }
        }
        val taxes = state.sharedTurnTeam(blockingPlayer).mapNotNull { member ->
            val owned = blockers.filterKeys { projected.getController(it) == member }
            CombatTaxes.blockTax(state, cardRegistry, owned, projected, predicateEvaluator = predicateEvaluator)
                .takeIf { it > 0 || member in lifeTaxes }?.let { member to it }
        }.toMap()
        if (taxes.isNotEmpty()) {
            return pauseForBlockTaxConfirmation(state, blockingPlayer, blockers, taxes, tapPayments = tapPayments)
        }

        return commitBlockDeclaration(state, blockingPlayer, blockers, taxEvents = emptyList(), tapPayments = tapPayments)
    }

    fun beginBlockerPiles(state: GameState, blockingPlayer: EntityId): ExecutionResult {
        val attackers = CombatDefenders.blockableAttackers(state, blockingPlayer)
        val projected = state.projectedState
        val team = state.sharedTurnTeam(blockingPlayer)
        val creatures = state.getBattlefield().filter {
            projected.isCreature(it) && projected.getController(it) in team
        }
        if (attackers.isEmpty() || creatures.isEmpty()) return commitBlockDeclaration(state, blockingPlayer, emptyMap(), emptyList())
        val separate = SharedTeamBlockChoices.requiresSeparateChoices(state, blockingPlayer)
        val owners = if (separate) team.filter { member -> creatures.any { projected.getController(it) == member } }
            else listOf(blockingPlayer)
        return askBlockerPiles(state, BlockerPilesContinuation(blockingPlayer, attackers,
            choosingPlayer = owners.first(), remainingPlayers = owners.drop(1), separateChoices = separate))
    }

    private fun askBlockerPiles(state: GameState, continuation: BlockerPilesContinuation): ExecutionResult {
        val projected = state.projectedState
        val owners = if (continuation.separateChoices) listOf(continuation.choosingPlayer)
            else state.sharedTurnTeam(continuation.blockingPlayer)
        val creatures = state.getBattlefield().filter {
            projected.isCreature(it) && projected.getController(it) in owners
        }
        val capacities = creatures.associateWith { blocker -> maxPileMemberships(state, blocker, continuation.attackers.size) }
        return state.suspendForDecision(
            question = { id -> SplitPilesDecision(
                id = id,
                playerId = CombatDeclarationControl.controllerOf(state,
                    com.wingedsheep.sdk.scripting.effects.CombatDeclaration.BLOCKERS, continuation.choosingPlayer)
                    ?: continuation.choosingPlayer,
                prompt = "Choose creatures for each pile. Piles are assigned to attackers at random; empty piles are allowed.",
                context = DecisionContext(sourceId = null, sourceName = "Blocker piles", phase = DecisionPhase.COMBAT),
                cards = creatures,
                numberOfPiles = continuation.attackers.size,
                allowUnassigned = true,
                maxPileMemberships = capacities,
                useTargetingUI = true,
            ) },
            answer = continuation,
        )
    }

    private fun maxPileMemberships(state: GameState, blocker: EntityId, pileCount: Int): Int {
        return minOf(pileCount, BlockStaticRules(state, cardRegistry, predicateEvaluator).maxBlocks(blocker))
    }

    fun resolveBlockerPiles(state: GameState, continuation: BlockerPilesContinuation, response: PilesSplitResponse): ExecutionResult {
        val chosen = continuation.attackers.indices.map { index ->
            continuation.chosenPiles.getOrElse(index) { emptyList() } + response.piles[index]
        }
        if (continuation.remainingPlayers.isNotEmpty()) {
            return askBlockerPiles(state, continuation.copy(
                choosingPlayer = continuation.remainingPlayers.first(),
                remainingPlayers = continuation.remainingPlayers.drop(1), chosenPiles = chosen))
        }
        // Every chooser commits their pile memberships before the one shared shuffle.
        val (attackers, randomized) = state.nextRandom { shuffle(continuation.attackers) }
        val candidates = linkedMapOf<EntityId, MutableList<EntityId>>()
        for ((index, pile) in chosen.withIndex()) {
            val attacker = attackers[index]
            for (blocker in pile) {
                if (validateBlocker(randomized, continuation.blockingPlayer, blocker, listOf(attacker)) == null) {
                    candidates.getOrPut(blocker) { mutableListOf() }.add(attacker)
                }
            }
        }
        val blocks = candidates.mapValues { it.value.toList() }
        if (pileRestrictionsSatisfied(randomized, blocks)) return commitBlockDeclaration(randomized, continuation.blockingPlayer, blocks, emptyList())
        val suggested = maximalLegalPileBlocks(randomized, blocks)
        val count = suggested.values.sumOf { it.size }
        if (count == 0) return commitBlockDeclaration(randomized, continuation.blockingPlayer, emptyMap(), emptyList())
        return beginPileRestrictionChoices(randomized, continuation.blockingPlayer, attackers, blocks, count)
    }

    private fun beginPileRestrictionChoices(
        state: GameState,
        blockingPlayer: EntityId,
        attackers: List<EntityId>,
        candidates: Map<EntityId, List<EntityId>>,
        count: Int,
        retry: Boolean = false,
    ): ExecutionResult {
        val separate = SharedTeamBlockChoices.requiresSeparateChoices(state, blockingPlayer)
        val owners = if (separate) state.sharedTurnTeam(blockingPlayer).filter { member ->
            candidates.keys.any { state.projectedState.getController(it) == member }
        } else listOf(blockingPlayer)
        return askPileRestrictionChoice(state, BlockerPileRestrictionChoiceContinuation(
            blockingPlayer, attackers, candidates, count, choosingPlayer = owners.first(),
            remainingPlayers = owners.drop(1), separateChoices = separate), retry)
    }

    private fun askPileRestrictionChoice(
        state: GameState,
        continuation: BlockerPileRestrictionChoiceContinuation,
        retry: Boolean = false,
    ): ExecutionResult {
        val candidates = continuation.candidates.filterKeys {
            !continuation.separateChoices || state.projectedState.getController(it) == continuation.choosingPlayer
        }
        val suggested = maximalLegalPileBlocks(state, continuation.candidates).filterKeys { it in candidates }
        val attackers = continuation.attackers
        val count = continuation.assignmentCount
        val scope = if (continuation.separateChoices) "The team must choose $count blocks in total. Choose this player's blocks"
            else "Choose $count blocks"
        return state.suspendForDecision(
            question = { id -> SplitPilesDecision(
                id = id,
                playerId = CombatDeclarationControl.controllerOf(state,
                    com.wingedsheep.sdk.scripting.effects.CombatDeclaration.BLOCKERS, continuation.choosingPlayer)
                    ?: continuation.choosingPlayer,
                prompt = (if (retry) "The combined choices were not legal. Choose again. " else "") +
                    "$scope from the assigned piles. Blocking restrictions prevent all chosen creatures from blocking.",
                context = DecisionContext(sourceId = null, sourceName = "Blocker piles", phase = DecisionPhase.COMBAT),
                cards = candidates.keys.toList(),
                numberOfPiles = attackers.size,
                allowUnassigned = true,
                maxPileMemberships = candidates.mapValues { it.value.size },
                useTargetingUI = true,
                pileLabels = attackers.map { com.wingedsheep.engine.state.nameVisibleToAll(state, it,
                    state.getEntity(it)?.get<CardComponent>()?.name ?: "Attacker") },
                pileOptions = attackers.mapIndexed { index, attacker -> index to candidates.filterValues { attacker in it }.keys.toList() }.toMap(),
                requiredAssignments = count.takeUnless { continuation.separateChoices },
                suggestedPiles = attackers.map { attacker -> suggested.filterValues { attacker in it }.keys.toList() },
            ) },
            answer = continuation,
        )
    }

    fun resolvePileRestrictions(state: GameState, continuation: BlockerPileRestrictionChoiceContinuation, response: PilesSplitResponse): ExecutionResult {
        val blocks = continuation.chosenBlocks.mapValuesTo(linkedMapOf()) { it.value.toMutableList() }
        for ((index, pile) in response.piles.withIndex()) {
            val attacker = continuation.attackers[index]
            for (blocker in pile) {
                if (attacker !in continuation.candidates[blocker].orEmpty()) return ExecutionResult.error(state, "Block was not assigned by the random piles")
                if (continuation.separateChoices && state.projectedState.getController(blocker) != continuation.choosingPlayer) {
                    return ExecutionResult.error(state, "Choose only this player's blocks")
                }
                blocks.getOrPut(blocker) { mutableListOf() }.add(attacker)
            }
        }
        if (continuation.remainingPlayers.isNotEmpty()) {
            return askPileRestrictionChoice(state, continuation.copy(
                choosingPlayer = continuation.remainingPlayers.first(),
                remainingPlayers = continuation.remainingPlayers.drop(1), chosenBlocks = blocks))
        }
        if (blocks.values.sumOf { it.size } != continuation.assignmentCount || !pileRestrictionsSatisfied(state, blocks)) {
            if (continuation.separateChoices) return beginPileRestrictionChoices(state, continuation.blockingPlayer,
                continuation.attackers, continuation.candidates, continuation.assignmentCount, retry = true)
            return ExecutionResult.error(state, "Choose the required number of legal blocks")
        }
        return commitBlockDeclaration(state, continuation.blockingPlayer, blocks, emptyList())
    }

    /** Restrictions still apply to "can block"; declaration requirements and costs do not. */
    private fun pileRestrictionsSatisfied(state: GameState, blocks: Map<EntityId, List<EntityId>>): Boolean =
        validateMenaceRequirements(state, blocks) == null &&
            validateMinBlockersRequirements(state, blocks) == null &&
            validateMaxBlockersRequirements(state, blocks) == null &&
            validateBlockerCountLimits(state, blocks.keys) == null &&
            validateCoBlockerRequirements(state, state.projectedState, blocks.keys) == null

    private fun removeImpossibleBlockEdges(state: GameState, candidates: Map<EntityId, List<EntityId>>): Map<EntityId, List<EntityId>> {
        // A subset cannot repair too few eligible blockers or an absent co-blocker. Remove those
        // impossible edges first; this also keeps large all-menace combats off the subset search.
        var reduced = candidates
        while (true) {
            val impossibleAttackers = reduced.values.flatten().distinct().filter { attacker ->
                val group = reduced.mapValues { (_, attackers) -> attackers.filter { it == attacker } }.filterValues { it.isNotEmpty() }
                validateMenaceRequirements(state, group) != null || validateMinBlockersRequirements(state, group) != null
            }.toSet()
            val impossibleBlockers = reduced.keys.filter { blocker ->
                // Check only this blocker's restriction, against every candidate still in play: if
                // even the full set can't supply its co-blocker, no subset can.
                validateCoBlockerRequirements(state, state.projectedState, reduced.keys, restrictionBlockerIds = setOf(blocker)) != null
            }.toSet()
            val next = reduced.filterKeys { it !in impossibleBlockers }
                .mapValues { (_, attackers) -> attackers.filter { it !in impossibleAttackers } }.filterValues { it.isNotEmpty() }
            if (next == reduced) break
            reduced = next
        }
        return reduced
    }

    private fun maximalLegalPileBlocks(state: GameState, candidates: Map<EntityId, List<EntityId>>): Map<EntityId, List<EntityId>> {
        val reduced = removeImpossibleBlockEdges(state, candidates)
        if (pileRestrictionsSatisfied(state, reduced)) return reduced
        // Menace and minimum/maximum blocker counts are per attacker and count-based (who may block
        // whom was settled per edge above), so each attacker's largest legal count is an upper bound
        // on its share. When the per-attacker trim also satisfies the cross-attacker restrictions
        // it is optimal, and the subset search below is never reached.
        val perAttacker = reduced.flatMap { (blocker, attackers) -> attackers.map { blocker to it } }
            .groupBy { it.second }.values.flatMap { group ->
                val keep = (group.size downTo 0).first { count ->
                    val blocks = group.take(count).associate { it.first to listOf(it.second) }
                    validateMenaceRequirements(state, blocks) == null &&
                        validateMinBlockersRequirements(state, blocks) == null &&
                        validateMaxBlockersRequirements(state, blocks) == null
                }
                group.take(keep)
            }
        val trimmed = linkedMapOf<EntityId, MutableList<EntityId>>()
        for ((blocker, attacker) in perAttacker) trimmed.getOrPut(blocker) { mutableListOf() }.add(attacker)
        if (pileRestrictionsSatisfied(state, trimmed)) return trimmed.mapValues { it.value.toList() }
        // This search runs only for conflicting group restrictions, never during projection or
        // action enumeration. Start with the complete set and examine removals in increasing size;
        // the first successful size does as much of the instruction as possible.
        val edges = reduced.flatMap { (blocker, attackers) -> attackers.map { blocker to it } }
        // Count caps give a safe lower bound. Without it, a pile of many creatures assigned to
        // a one-blocker attacker would enumerate almost every subset before finding its answer.
        val byAttacker = edges.groupBy { it.second }
        val perAttackerMinimum = byAttacker.values.sumOf { group ->
            val maximum = (group.size downTo 0).first { count ->
                validateMaxBlockersRequirements(state, group.take(count).associate { it.first to listOf(it.second) }) == null
            }
            group.size - maximum
        }
        val keys = reduced.keys.toList()
        // A prefix is representative only when every blocker is subject to the same cap.
        // Per-controller caps can reject an early prefix even though a larger mixed subset fits.
        val hasPlayerCaps = keys.any { blocker ->
            state.projectedState.getController(blocker)?.let {
                state.getEntity(it)?.has<BlockerCountLimitThisCombatComponent>()
            } == true
        }
        val globalMaximum = if (hasPlayerCaps) keys.size else
            (keys.size downTo 0).first { count -> validateBlockerCountLimits(state, keys.take(count).toSet()) == null }
        val globalMinimum = edges.size - reduced.values.map { it.size }.sortedDescending().take(globalMaximum).sum()
        val minimumRemoved = maxOf(1, perAttackerMinimum, globalMinimum)
        for (removedCount in minimumRemoved..edges.size) {
            var solution: Map<EntityId, List<EntityId>>? = null
            val removed = BooleanArray(edges.size)
            fun search(start: Int, remaining: Int) {
                if (solution != null) return
                // Edges before [start] are decided. Count caps only get worse as edges are kept, so a
                // kept prefix that already breaks one can't be repaired by later removals.
                val kept = linkedMapOf<EntityId, MutableList<EntityId>>()
                for (index in 0 until start) if (!removed[index]) kept.getOrPut(edges[index].first) { mutableListOf() }.add(edges[index].second)
                if (validateMaxBlockersRequirements(state, kept) != null || validateBlockerCountLimits(state, kept.keys) != null) return
                if (remaining == 0) {
                    val blocks = linkedMapOf<EntityId, MutableList<EntityId>>()
                    for ((index, edge) in edges.withIndex()) if (!removed[index]) blocks.getOrPut(edge.first) { mutableListOf() }.add(edge.second)
                    val immutable = blocks.mapValues { it.value.toList() }
                    if (pileRestrictionsSatisfied(state, immutable)) solution = immutable
                    return
                }
                for (index in start..edges.size - remaining) {
                    removed[index] = true
                    search(index + 1, remaining - 1)
                    removed[index] = false
                }
            }
            search(0, removedCount)
            solution?.let { return it }
        }
        return emptyMap()
    }

    /**
     * Apply the post-tax commitment for a declared block: stamp [BlockingComponent] /
     * [BlockedComponent], mark the blockers-declared tracking component, emit the
     * [BlockersDeclaredEvent], and queue any blocker-order / attacker-order decisions.
     *
     * Callable from the synchronous (no-tax) path in [declareBlockers] and from
     * [com.wingedsheep.engine.handlers.continuations.CombatTaxContinuationResumer] after
     * the player confirms the tax.
     */
    internal fun commitBlockDeclaration(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>,
        taxEvents: List<com.wingedsheep.engine.core.GameEvent>,
        tapPayments: List<CombatTapPayment> = emptyList(),
    ): ExecutionResult {
        // CR 702.22h: blocking any member of an attacking band blocks the whole band — a blocker
        // assigned to one band member is treated as blocking every member. Expand the declared
        // assignments before stamping so the rest of combat (ordering, the damage board) sees the
        // full bipartite picture.
        val bandMembers = collectBands(state)
        val defendingSide = state.sharedTurnTeam(blockingPlayer)
        val battlefield = state.getBattlefield().toSet()
        val remainingBlockers = blockers.filterKeys {
            it in battlefield && state.projectedState.getController(it) in defendingSide
        }
        val expandedBlockers: Map<EntityId, List<EntityId>> = remainingBlockers.mapValues { (_, attackerIds) ->
            val expanded = LinkedHashSet<EntityId>()
            for (attackerId in attackerIds) {
                expanded += attackerId
                val bandId = state.getEntity(attackerId)?.get<AttackingComponent>()?.bandId
                if (bandId != null) expanded += bandMembers[bandId] ?: emptySet()
            }
            expanded.toList()
        }

        var paid = state
        val lifeEvents = mutableListOf<GameEvent>()
        val payments = CombatTaxes.blockLifePayments(state, cardRegistry, remainingBlockers, predicateEvaluator)
        for ((player, amount) in payments) {
            if (!paid.canPayLife(player, amount, LifePaymentPurpose.OTHER)) {
                return ExecutionResult.error(state, "Can't pay $amount life to block")
            }
            val (afterPayment, events) = LifePaymentService.pay(zones, paid, player, amount)
                ?: return ExecutionResult.error(state, "Can't pay $amount life to block")
            paid = afterPayment
            lifeEvents.addAll(events)
        }
        val tapped = CombatTapCosts.pay(paid, predicateEvaluator, tapPayments)
        if (tapped.error != null) return tapped
        var newState = BlockingRelationships.establish(tapped.state, expandedBlockers)

        // Mark that blockers have been declared this combat (even if empty)
        for (member in state.sharedTurnTeam(blockingPlayer)) {
            newState = newState.updateEntity(member) { container ->
                container.with(BlockersDeclaredThisCombatComponent)
            }
        }

        val blockerNameMap = expandedBlockers.keys.associateWith { nameVisibleToAll(state, it, state.getEntity(it)?.get<CardComponent>()?.name ?: "Creature") }
        val attackerNameMap = expandedBlockers.values.flatten().distinct().associateWith { nameVisibleToAll(state, it, state.getEntity(it)?.get<CardComponent>()?.name ?: "Creature") }
        val blockersEvent = BlockersDeclaredEvent(expandedBlockers, blockerNameMap, attackerNameMap, blockingPlayer)
        val blockTaxEvents = taxEvents + lifeEvents + tapped.events

        // There is no damage-assignment order to collect (CR 510.1c/d divide damage freely). The
        // combat resolution board fills its defaults in declaration order
        // (BlockedComponent.blockerIds / BlockingComponent.blockedAttackerIds) and the chooser
        // re-divides from there. No pause here.
        return ExecutionResult.success(
            newState,
            blockTaxEvents + blockersEvent
        )
    }

    /**
     * Collect the current attacking bands, keyed by [AttackingComponent.bandId]. Used to expand
     * declared block assignments so a blocker on one band member blocks the whole band (CR 702.22h).
     */
    private fun collectBands(state: GameState): Map<String, Set<EntityId>> {
        val result = mutableMapOf<String, MutableSet<EntityId>>()
        for ((entityId, container) in state.entities) {
            val bandId = container.get<AttackingComponent>()?.bandId ?: continue
            result.getOrPut(bandId) { mutableSetOf() }.add(entityId)
        }
        return result
    }

    /**
     * Check if a creature can legally block at least one of the current attackers.
     */
    fun canCreatureBlockAnyAttacker(state: GameState, blockerId: EntityId, blockingPlayer: EntityId): Boolean {
        val blockerContainer = state.getEntity(blockerId) ?: return false
        blockerContainer.get<CardComponent>() ?: return false

        val isFaceDown = blockerContainer.has<FaceDownComponent>()

        val projected = state.projectedState

        // A creature's own "can't block" reaches the projection as SetCantBlock, which drops out
        // once the creature loses all abilities (CR 604.2) — so read the projection, never the
        // card definition.
        if (projected.cantBlock(blockerId) || cantBlockWhileGoaded(state, blockerId)) return false

        if (!isFaceDown && hasCantBlockUnlessRestriction(state, blockerId, blockingPlayer, projected)) return false

        val attackers = state.entities.filter { (_, container) -> container.has<AttackingComponent>() }.keys

        return attackers.any { attackerId ->
            canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected) &&
                CombatTapCosts.canPay(state, cardRegistry, predicateEvaluator, setOf(blockerId), mapOf(blockerId to listOf(attackerId)))
        }
    }

    /**
     * Compute mandatory blocker assignments from floating effects.
     * Returns a map of blocker → list of attackers it must block. Where a requirement can be
     * obeyed by any of several blockers ("must be blocked by an Eldrazi if able"), this is one
     * such declaration, not the requirement itself: another matching blocker would do as well.
     */
    fun getMandatoryBlockerAssignments(state: GameState, blockingPlayer: EntityId): Map<EntityId, List<EntityId>> {
        eachAttackerRequirements(state, blockingPlayer)?.let { return it }
        val projected = state.projectedState
        val potentialBlockers = findPotentialBlockers(state, blockingPlayer)
        val result = mutableMapOf<EntityId, MutableList<EntityId>>()

        // 1. MustBlockSpecificAttacker (Provoke)
        val provokeConstraints = state.floatingEffects
            .filter { it.effect.modification is SerializableModification.MustBlockSpecificAttacker }
            .flatMap { floatingEffect ->
                val modification = floatingEffect.effect.modification as SerializableModification.MustBlockSpecificAttacker
                floatingEffect.effect.affectedEntities.map { blockerId ->
                    blockerId to modification.attackerId
                }
            }

        for ((blockerId, attackerId) in provokeConstraints) {
            if (blockerId !in potentialBlockers) continue
            val controller = projected.getController(blockerId)
            if (controller !in state.sharedTurnTeam(blockingPlayer)) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            if (!attackerContainer.has<AttackingComponent>()) continue
            if (!canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected)) continue
            result.getOrPut(blockerId) { mutableListOf() }.add(attackerId)
        }

        // 2. MustBeBlockedByAll (Taunting Elf, Alluring Scent)
        val mustBeBlockedByAll = findMustBeBlockedByAll(state)
        for ((attackerId, requirement) in mustBeBlockedByAll) {
            for (blockerId in potentialBlockers) {
                if (requirement.binds(state, blockerId) &&
                    canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected)) {
                    result.getOrPut(blockerId) { mutableListOf() }.add(attackerId)
                }
            }
        }

        return result.filterValues { it.isNotEmpty() }
    }

    /**
     * Why [submitted] obeys too few requirements, given a [better] declaration. Names the attacker
     * when what it misses is "blocked by exactly one creature", since adding blockers is not the fix.
     */
    private fun unmetRequirementMessage(
        state: GameState,
        submitted: Map<EntityId, List<EntityId>>,
        better: Map<EntityId, List<EntityId>>,
    ): String {
        fun blockerCount(blocks: Map<EntityId, List<EntityId>>, attacker: EntityId) = blocks.values.count { attacker in it }
        val exact = findMustBeBlockedIfAble(state).firstOrNull {
            it.quota == BlockerQuota.EXACTLY_ONE &&
                blockerCount(submitted, it.attacker) != 1 && blockerCount(better, it.attacker) == 1
        } ?: return "Creatures must obey the maximum possible blocking requirements"
        return "${publicName(state, exact.attacker)} must be blocked by exactly one creature if able"
    }

    /** A separate requirement per attacker, maximized together with the existing combat demands. */
    private fun eachAttackerRequirements(
        state: GameState,
        blockingPlayer: EntityId,
        submitted: Map<EntityId, List<EntityId>>? = null,
    ): Map<EntityId, List<EntityId>>? {
        val rules = BlockStaticRules(state, cardRegistry, predicateEvaluator)
        val potential = findPotentialBlockers(state, blockingPlayer)
        val each = potential.filter { rules.mustBlockEach(it) }
        val mustBeBlockedIfAble = findMustBeBlockedIfAble(state)
        // A blocker-filtered "must be blocked by an Eldrazi if able" requirement is obeyed only by a
        // matching blocker, and one blocker can obey several requirements on the same attacker at
        // once — beyond the attacker↔blocker matching the simple validator computes, so it takes
        // this exact search instead. So does "blocked by exactly one creature", which a second blocker breaks.
        if (each.isEmpty() && state.sharedTurnTeam(blockingPlayer).size == 1 &&
            mustBeBlockedIfAble.none { it.blockers != null || it.quota == BlockerQuota.EXACTLY_ONE } &&
            !CombatTapCosts.taxesBlocks(state, cardRegistry, predicateEvaluator) &&
            // Only the search below excludes optional costs from the maximum (CR 509.1c).
            state.getBattlefield().none { id ->
                state.functioningCardDefinition(id, cardRegistry)?.staticAbilities?.any {
                    it is com.wingedsheep.sdk.scripting.BlockTax
                } == true
            }) return null
        val attackers = state.findEntitiesWith<AttackingComponent>().map { it.first }
        data class Demand(
            val blocker: EntityId? = null,
            val attacker: EntityId? = null,
            val gate: BlockerGate? = null,
            val exactlyOne: Boolean = false,
        )
        val demands = mutableListOf<Demand>()
        for (blocker in each) repeat(rules.eachRequirementCount(blocker)) {
            for (attacker in attackers) demands.add(Demand(blocker, attacker))
        }
        for (blocker in potential) if (state.projectedState.mustBlock(blocker)) {
            demands.add(Demand(blocker = blocker))
        }
        for ((attacker, requirement) in findMustBeBlockedByAll(state)) for (blocker in potential) {
            if (requirement.binds(state, blocker)) demands.add(Demand(blocker, attacker))
        }
        for (hit in mustBeBlockedIfAble) {
            demands.add(Demand(attacker = hit.attacker, gate = hit.blockers, exactlyOne = hit.quota == BlockerQuota.EXACTLY_ONE))
        }
        for (floating in state.floatingEffects) {
            val modification = floating.effect.modification as? SerializableModification.MustBlockSpecificAttacker ?: continue
            if (modification.attackerId !in attackers) continue
            for (blocker in floating.effect.affectedEntities) if (blocker in potential) {
                demands.add(Demand(blocker, modification.attackerId))
            }
        }
        if (demands.isEmpty()) return submitted ?: emptyMap()
        // A blocker filter's verdict can't change within one call; the search asks it at every node.
        val gateVerdicts = HashMap<Pair<BlockerGate, EntityId>, Boolean>()
        fun admits(gate: BlockerGate?, blocker: EntityId): Boolean =
            gate == null || gateVerdicts.getOrPut(gate to blocker) { gate.binds(state, blocker) }
        fun obeyed(demand: Demand, blocks: Map<EntityId, List<EntityId>>): Boolean = when {
            demand.blocker == null && demand.exactlyOne ->
                blocks.filterValues { demand.attacker in it }.keys.singleOrNull()?.let { admits(demand.gate, it) } == true
            demand.blocker == null -> blocks.any { (blocker, targets) ->
                demand.attacker in targets && admits(demand.gate, blocker)
            }
            demand.attacker == null -> blocks[demand.blocker].orEmpty().isNotEmpty()
            else -> demand.attacker in blocks[demand.blocker].orEmpty()
        }
        fun score(blocks: Map<EntityId, List<EntityId>>) = demands.count { obeyed(it, blocks) }
        // Costs are never compulsory to satisfy a requirement. Voluntary taxed blocks are still
        // validated normally; the hypothetical maximum uses only cost-free blockers.
        val taxes = CombatTaxes.blockTaxes(state, cardRegistry, state.projectedState, predicateEvaluator)
        val candidates = removeImpossibleBlockEdges(state, potential.filter { blocker ->
            CombatTaxes.blockTax(state, cardRegistry, mapOf(blocker to emptyList()), state.projectedState,
                predicateEvaluator, taxes) == 0
        }.associateWith { blocker ->
            attackers.filter { attacker ->
                val block = mapOf(blocker to listOf(attacker))
                validateBlocker(state, blockingPlayer, blocker, listOf(attacker)) == null &&
                    CombatTaxes.blockTax(state, cardRegistry, block, state.projectedState, predicateEvaluator, taxes) == 0 &&
                    taxes.life(block).isEmpty() &&
                    CombatTapCosts.requirements(state, cardRegistry, predicateEvaluator, block.keys, block).isEmpty()
            }
        }.filterValues { it.isNotEmpty() })
        val capacities = candidates.keys.associateWith(rules::maxBlocks)
        val minimumBlockers = candidates.values.flatten().distinct().associateWith { attacker ->
            val eligible = candidates.filterValues { attacker in it }.keys.toList()
            (1..eligible.size).first { count ->
                val blocks = eligible.take(count).associateWith { listOf(attacker) }
                validateMenaceRequirements(state, blocks) == null && validateMinBlockersRequirements(state, blocks) == null
            }
        }
        fun canComplete(
            blocks: Map<EntityId, List<EntityId>>,
            remaining: List<EntityId>,
            checkedAttackers: Set<EntityId>? = null,
        ): Boolean {
            val counts = blocks.values.flatten()
                .filter { checkedAttackers == null || it in checkedAttackers }
                .groupingBy { it }.eachCount()
            val deficits = counts.mapNotNull { (attacker, count) ->
                (minimumBlockers.getValue(attacker) - count).takeIf { it > 0 }?.let { attacker to it }
            }.toMap()
            if (deficits.any { (attacker, deficit) ->
                remaining.count { attacker in candidates.getValue(it) } < deficit
            }) return false
            val supply = remaining.sumOf { blocker ->
                minOf(capacities.getValue(blocker), candidates.getValue(blocker).count { it in deficits })
            }
            return deficits.values.sum() <= supply
        }
        val byBlocker = demands.filter { it.blocker != null }.groupBy { it.blocker!! }
        val byAttacker = demands.filter { it.blocker == null }
        // Whether the blockers still to come could make this unmet attacker requirement obeyed.
        fun attainable(demand: Demand, blocks: Map<EntityId, List<EntityId>>, remaining: List<EntityId>): Boolean {
            val attacker = demand.attacker!!
            if (demand.exactlyOne &&
                (minimumBlockers[attacker] != 1 || blocks.values.any { attacker in it })) return false
            return remaining.any { attacker in candidates.getValue(it) && admits(demand.gate, it) }
        }
        // Relax only declaration-wide restrictions. Each remaining blocker still has its actual
        // capacity and can be counted for only as many attackers, so neither a board of one-block
        // creatures nor more "must be blocked" attackers than blockers (Nacatl War-Pride and its
        // tokens) explores every attacker permutation.
        fun optimistic(blocks: Map<EntityId, List<EntityId>>, remaining: List<EntityId>): Int {
            // Demands on [brokenAttacker] for exactly one blocker count as given up; [room] caps how
            // many more blockers each attacker takes.
            fun bound(brokenAttacker: EntityId?, room: (EntityId) -> Int): Int {
                fun givenUp(demand: Demand) = demand.exactlyOne && demand.attacker == brokenAttacker
                val attackerGain = byAttacker
                    .filter { !givenUp(it) && !obeyed(it, blocks) && attainable(it, blocks, remaining) }
                    .groupingBy { it.attacker!! }.eachCount()
                return demands.count { !givenUp(it) && obeyed(it, blocks) } + MaxGainAssignment.maxGain(
                    workers = remaining,
                    jobs = attackers,
                    capacity = { capacities.getValue(it) },
                    pairGain = { blocker, attacker ->
                        if (attacker !in candidates.getValue(blocker)) null
                        else byBlocker[blocker].orEmpty().count { it.attacker == attacker }
                    },
                    workerGain = { blocker -> byBlocker[blocker].orEmpty().count { it.attacker == null } },
                    jobGain = { attackerGain[it] ?: 0 },
                    jobRoom = room,
                )
            }
            val relaxed = bound(null) { remaining.size }
            // Blockers no requirement binds can stay home, so crowding never costs an "exactly one".
            if (byBlocker.isEmpty()) return relaxed
            // Bound ones have to go somewhere. Either every "exactly one" still open stays at one
            // blocker, or at least one of them is given up; without this, 14 creatures that must
            // block 10 such attackers would be tried in every arrangement.
            val blockersOn = blocks.values.flatten().groupingBy { it }.eachCount()
            val open = byAttacker.filter { it.exactlyOne }.map { it.attacker!! }.distinct()
                .filter { minimumBlockers[it] == 1 && (blockersOn[it] ?: 0) <= 1 }
            if (open.isEmpty()) return relaxed
            var best = bound(null) { if (it in open) 1 - (blockersOn[it] ?: 0) else remaining.size }
            for (attacker in open) {
                if (best >= relaxed) return relaxed
                best = maxOf(best, bound(attacker) { remaining.size })
            }
            return minOf(best, relaxed)
        }
        val upper = optimistic(emptyMap(), candidates.keys.toList())
        val threshold = submitted?.let(::score)
        if (threshold != null && threshold >= upper) return submitted
        fun legal(blocks: Map<EntityId, List<EntityId>>) =
            blocks.all { (blocker, targets) -> targets.size <= capacities.getValue(blocker) } &&
                pileRestrictionsSatisfied(state, blocks)
        // The suggestion (no [submitted] declaration) keeps only the blocks some requirement needs:
        // a voluntary block left in it would be pre-assigned for the player and seeded as forced
        // for the AI (a must-be-blocked-by-an-Eldrazi attacker would drag every other able blocker
        // along). Validation compares scores, so it takes the unpruned answer.
        fun needed(blocks: Map<EntityId, List<EntityId>>): Map<EntityId, List<EntityId>> {
            if (submitted != null) return blocks
            val target = score(blocks)
            var current = blocks
            fun tryDrop(next: Map<EntityId, List<EntityId>>) {
                if (score(next) == target && legal(next) &&
                    validateMenaceRequirements(state, next) == null &&
                    validateMinBlockersRequirements(state, next) == null &&
                    validateCoBlockerRequirements(state, state.projectedState, next.keys) == null
                ) current = next
            }
            // Whole attackers first: a voluntary menace pair only leaves together.
            for (attacker in blocks.values.flatten().distinct()) {
                tryDrop(current.mapValues { (_, targets) -> targets - attacker }.filterValues { it.isNotEmpty() })
            }
            for ((blocker, targets) in blocks) for (attacker in targets) {
                val trimmed = current[blocker] ?: continue
                if (attacker !in trimmed) continue
                tryDrop(if (trimmed.size == 1) current - blocker else current + (blocker to trimmed - attacker))
            }
            return current
        }
        // Blocking with everything obeys every requirement but "exactly one".
        if (legal(candidates) && score(candidates) == upper) return needed(candidates)
        var best = emptyMap<EntityId, List<EntityId>>()
        var bestScore = 0
        val holders = candidates.keys.sortedByDescending { if (it in each) Int.MAX_VALUE else candidates[it]!!.size }
        val selected = linkedMapOf<EntityId, List<EntityId>>()
        fun search(index: Int) {
            if (bestScore == upper || (threshold != null && bestScore > threshold)) return
            if (!canComplete(selected, holders.drop(index))) return
            if (optimistic(selected, holders.drop(index)) <= maxOf(bestScore, threshold ?: -1)) return
            if (validateBlockerCountLimits(state, selected.keys) != null ||
                validateMaxBlockersRequirements(state, selected) != null) return
            // Only a finished declaration counts: no menace or minimum-blockers shortfall left open.
            if (score(selected) == upper && legal(selected) && canComplete(selected, emptyList())) {
                bestScore = upper; best = selected.toMap(); return
            }
            if (index == holders.size) {
                if (legal(selected)) {
                    val value = score(selected)
                    if (value > bestScore) { bestScore = value; best = selected.toMap() }
                }
                return
            }
            val blocker = holders[index]
            val eligible = candidates[blocker]!!
            val capacity = minOf(eligible.size, capacities.getValue(blocker))
            val choice = mutableListOf<EntityId>()
            fun choose(next: Int, remaining: Int) {
                // This blocker can still join other attackers, but cannot repair the minimum
                // count on an attacker already in its partial choice.
                if (!canComplete(selected + (blocker to choice), holders.drop(index + 1), choice.toSet())) return
                if (remaining == 0) {
                    if (choice.isEmpty()) selected.remove(blocker) else selected[blocker] = choice.toList()
                    search(index + 1)
                    selected.remove(blocker)
                    return
                }
                for (i in next..eligible.size - remaining) {
                    choice.add(eligible[i]); choose(i + 1, remaining - 1); choice.removeAt(choice.lastIndex)
                    if (bestScore == upper || (threshold != null && bestScore > threshold)) return
                }
            }
            for (count in capacity downTo 0) {
                choose(0, count)
                if (bestScore == upper || (threshold != null && bestScore > threshold)) break
            }
        }
        search(0)
        return if (threshold != null && bestScore <= threshold) submitted else needed(best)
    }

    // =========================================================================
    // Blocker Validation
    // =========================================================================

    /**
     * Validate that a creature can block.
     */
    private fun validateBlocker(
        state: GameState,
        blockingPlayer: EntityId,
        blockerId: EntityId,
        attackerIds: List<EntityId>
    ): String? {
        val container = state.getEntity(blockerId)
            ?: return "Blocker not found: $blockerId"
        if (blockerId !in state.getBattlefield()) return "Blocker is not on the battlefield"

        val cardComponent = container.get<CardComponent>()
            ?: return "Not a card: $blockerId"

        val projected = state.projectedState

        if (!projected.isCreature(blockerId)) {
            return "Only creatures can block: ${publicName(state, blockerId)}"
        }
        // CR 509.1a / 506.3f: a creature that is also a battle can't block.
        if (projected.isBattle(blockerId)) {
            return "A battle can't block: ${publicName(state, blockerId)}"
        }
        val controller = projected.getController(blockerId)
        if (controller !in state.sharedTurnTeam(blockingPlayer)) {
            return "You don't control ${publicName(state, blockerId)}"
        }

        if (TappedBlockBypass.tappedPreventsBlocking(state, blockerId, cardRegistry, predicateEvaluator)) {
            return "${publicName(state, blockerId)} is tapped and cannot block"
        }

        if (container.has<BlockingComponent>()) {
            return "${publicName(state, blockerId)} is already blocking"
        }

        val isFaceDown = container.has<FaceDownComponent>()

        if (projected.cantBlock(blockerId) || cantBlockWhileGoaded(state, blockerId)) {
            return "${publicName(state, blockerId)} can't block"
        }

        if (!isFaceDown) {
            val cantBlockUnlessError = validateCantBlockUnless(state, blockerId, blockingPlayer, projected)
            if (cantBlockUnlessError != null) return cantBlockUnlessError
        }

        if (attackerIds.isEmpty() || attackerIds.distinct().size != attackerIds.size) {
            return "Each blocker must name distinct attacking creatures"
        }

        if (attackerIds.size > 1) {
            val maxBlocks = maxPileMemberships(state, blockerId, Int.MAX_VALUE)
            if (attackerIds.size > maxBlocks) {
                val countText = if (maxBlocks == 1) "one creature" else "$maxBlocks creatures"
                return "${publicName(state, blockerId)} can only block $countText"
            }
        }

        // Check each attacker
        for (attackerId in attackerIds) {
            // CR 509.1b / 805.10d: a creature can only block an attacker that is attacking its
            // controller (or a planeswalker/battle its controller protects). Under shared team turns
            // (Two-Headed Giant) the defending team blocks as one, so a creature may block an attacker
            // aimed at any teammate; without shared team turns (Team vs. Team — CR 808, non-team
            // games) sharedTurnTeam is a singleton, so you can only block attackers aimed at you.
            val attacking = state.getEntity(attackerId)?.get<AttackingComponent>()
                ?: return "${publicName(state, blockerId)} can't block: ${attackerId.value} isn't attacking"
            val attackedDefender = CombatDefenders.defendingPlayerOf(state, attacking, projected)
            if (attackedDefender !in state.sharedTurnTeam(blockingPlayer)) {
                return "${publicName(state, blockerId)} can't block a creature attacking another player"
            }

            val evasionValidation = validateCanBlock(state, blockerId, attackerId, blockingPlayer)
            if (evasionValidation != null) {
                return evasionValidation
            }
        }

        return null
    }

    /**
     * Validate that a blocker can block a specific attacker (evasion abilities).
     * Delegates to registered [BlockEvasionRule] instances.
     */
    private fun validateCanBlock(
        state: GameState,
        blockerId: EntityId,
        attackerId: EntityId,
        blockingPlayer: EntityId
    ): String? {
        state.getEntity(attackerId) ?: return "Attacker not found: $attackerId"
        state.getEntity(attackerId)?.get<CardComponent>() ?: return "Not a card: $attackerId"

        val ctx = BlockCheckContext(
            state = state,
            projected = state.projectedState,
            attackerId = attackerId,
            blockerId = blockerId,
            blockingPlayer = state.projectedState.getController(blockerId) ?: blockingPlayer,
            cardRegistry = cardRegistry
        )
        for (rule in blockEvasionRules) {
            val error = rule.check(ctx)
            if (error != null) return error
        }
        return null
    }

    /**
     * Check if a creature can legally block an attacker.
     * Delegates to registered [BlockEvasionRule] instances for evasion checks,
     * plus blocker-level restrictions (can't block, face-down abilities).
     */
    private fun canCreatureBlockAttacker(
        state: GameState,
        blockerId: EntityId,
        attackerId: EntityId,
        blockingPlayer: EntityId,
        projected: ProjectedState
    ): Boolean {
        val blockerContainer = state.getEntity(blockerId) ?: return false
        state.getEntity(attackerId) ?: return false

        blockerContainer.get<CardComponent>() ?: return false

        if (projected.cantBlock(blockerId) || cantBlockWhileGoaded(state, blockerId)) {
            return false
        }
        val attack = state.getEntity(attackerId)?.get<AttackingComponent>() ?: return false
        val controller = projected.getController(blockerId) ?: return false
        if (CombatDefenders.defendingPlayerOf(state, attack, projected) !in state.sharedTurnTeam(controller)) return false
        if (hasCantBlockUnlessRestriction(state, blockerId, controller, projected)) return false

        val ctx = BlockCheckContext(
            state = state,
            projected = projected,
            attackerId = attackerId,
            blockerId = blockerId,
            blockingPlayer = state.projectedState.getController(blockerId) ?: blockingPlayer,
            cardRegistry = cardRegistry
        )
        return blockEvasionRules.all { it.check(ctx) == null }
    }

    // =========================================================================
    // Menace
    // =========================================================================

    /**
     * Validate menace requirements (must be blocked by 2+ creatures).
     */
    private fun validateMenaceRequirements(
        state: GameState,
        blockers: Map<EntityId, List<EntityId>>
    ): String? {
        val attackerToBlockers = mutableMapOf<EntityId, MutableList<EntityId>>()
        for ((blockerId, attackerIds) in blockers) {
            for (attackerId in attackerIds) {
                attackerToBlockers.getOrPut(attackerId) { mutableListOf() }.add(blockerId)
            }
        }

        val projected = state.projectedState

        for ((attackerId, blockerList) in attackerToBlockers) {
            val attackerContainer = state.getEntity(attackerId) ?: continue
            val attackerCard = attackerContainer.get<CardComponent>() ?: continue

            if (projected.hasKeyword(attackerId, Keyword.MENACE)) {
                if (blockerList.size < 2) {
                    return "${publicName(state, attackerId)} has menace and must be blocked by 2 or more creatures"
                }
            }
        }

        return null
    }

    /**
     * Validate "can't be blocked except by N or more creatures" ([CantBeBlockedByFewerThan]).
     * Generalizes menace: an attacker carrying the restriction may be left unblocked, but if blocked
     * it must have at least [CantBeBlockedByFewerThan.minBlockers] blockers. The restriction is read
     * from the attacker's own printed static, a granted copy of it, and a battlefield permanent's
     * group clause (Sonorous Howlbonder: "each creature you control with menace can't be blocked
     * except by three or more creatures") — the strictest one wins.
     */
    private fun validateMinBlockersRequirements(
        state: GameState,
        blockers: Map<EntityId, List<EntityId>>
    ): String? {
        val attackerToBlockers = mutableMapOf<EntityId, MutableList<EntityId>>()
        for ((blockerId, attackerIds) in blockers) {
            for (attackerId in attackerIds) {
                attackerToBlockers.getOrPut(attackerId) { mutableListOf() }.add(blockerId)
            }
        }
        val hostMinimums = hostScopedBlockerCounts<CantBeBlockedByFewerThan>(
            state, attackerToBlockers.keys, count = { it.minBlockers }, tightest = ::maxOf
        )
        // "Can't be blocked unless all creatures defending player controls block it" (Tromokratis)
        // is the same kind of count, with the defender's whole creature count as the minimum.
        val hostAllDefenders = hostScopedBlockerCounts<CantBeBlockedUnlessAllDefendersBlock>(
            state, attackerToBlockers.keys, count = { 1 }, tightest = ::maxOf
        ).keys

        for ((attackerId, blockerList) in attackerToBlockers) {
            if (blockerList.isEmpty()) continue
            val attackerContainer = state.getEntity(attackerId) ?: continue
            val attackerCard = attackerContainer.get<CardComponent>() ?: continue
            // A face-down attacker has no printed abilities (CR 708.2a), but a face-up host's
            // group clause still covers it.
            val cardDef = if (attackerContainer.has<FaceDownComponent>() ||
                state.projectedState.hasLostAllAbilities(attackerId)) null
                else cardRegistry.getCard(attackerCard.cardDefinitionId)

            val printedMinimum = cardDef?.staticAbilities
                ?.filterIsInstance<CantBeBlockedByFewerThan>()
                ?.filter { it.filter.scope is Scope.Self }
                ?.maxOfOrNull { it.minBlockers }
            val grantedStatics = state.projectedState.liveStaticGrantsOn(attackerId)
            val grantedMinimum = grantedStatics
                .filterIsInstance<CantBeBlockedByFewerThan>()
                .filter { it.filter.scope is Scope.Self }
                .maxOfOrNull { it.minBlockers }
            val needsAllDefenders = attackerId in hostAllDefenders ||
                cardDef?.staticAbilities.orEmpty().any {
                    it is CantBeBlockedUnlessAllDefendersBlock && it.filter.scope is Scope.Self
                } ||
                grantedStatics.any { it is CantBeBlockedUnlessAllDefendersBlock && it.filter.scope is Scope.Self }
            if (needsAllDefenders) {
                val projected = state.projectedState
                val defender = projected.getController(blockerList.first())
                val defenderCreatures = defender?.let { player ->
                    projected.getBattlefieldControlledBy(player).filter { projected.isCreature(it) }
                }.orEmpty()
                if (!blockerList.containsAll(defenderCreatures)) {
                    return "${nameVisibleToAll(state, attackerId, attackerCard.name)} can't be blocked unless " +
                        "all creatures defending player controls block it"
                }
            }

            val minBlockers = listOfNotNull(printedMinimum, grantedMinimum, hostMinimums[attackerId]).maxOrNull()
                ?: continue

            if (blockerList.size < minBlockers) {
                return "${nameVisibleToAll(state, attackerId, attackerCard.name)} can't be blocked except by " +
                    "$minBlockers or more creatures"
            }
        }

        return null
    }

    /**
     * Validate `CantBeBlockedByMoreThan` restrictions (CR 509.1b).
     * Each attacker with this static ability caps the number of creatures that may block it —
     * whether the ability is its own, granted to it, or projected onto it by a battlefield
     * permanent's group clause ([hostScopedBlockerCounts]).
     */
    private fun validateMaxBlockersRequirements(
        state: GameState,
        blockers: Map<EntityId, List<EntityId>>
    ): String? {
        val attackerToBlockerCount = mutableMapOf<EntityId, Int>()
        for (attackerIds in blockers.values) {
            for (attackerId in attackerIds) {
                attackerToBlockerCount.merge(attackerId, 1, Int::plus)
            }
        }
        val hostLimits = hostScopedBlockerCounts<CantBeBlockedByMoreThan>(
            state, attackerToBlockerCount.keys, count = { it.maxBlockers }, tightest = ::minOf
        )

        for ((attackerId, count) in attackerToBlockerCount) {
            val attackerContainer = state.getEntity(attackerId) ?: continue
            val attackerCard = attackerContainer.get<CardComponent>() ?: continue
            // A face-down attacker has no printed abilities (CR 708.2a), but a face-up host's
            // group clause still covers it.
            val cardDef = if (attackerContainer.has<FaceDownComponent>() ||
                state.projectedState.hasLostAllAbilities(attackerId)) null
                else cardRegistry.getCard(attackerCard.cardDefinitionId)

            // Printed "can't be blocked by more than N", including the conditional form
            // (Akawalli's descend-8 "can't be blocked by more than one creature") — unwrap a
            // ConditionalStaticAbility and honor it only while its condition currently holds,
            // mirroring the MustBeBlocked handling in attackersWithMustBeBlockedStatic. cardDef
            // may be null for tokens/copies without a registered definition — the granted forms
            // below still apply.
            val attackerController = state.projectedState.getController(attackerId)
            val staticLimit = cardDef?.staticAbilities
                ?.mapNotNull { ability ->
                    val unwrapped = if (ability is ConditionalStaticAbility) ability.ability else ability
                    if (unwrapped !is CantBeBlockedByMoreThan) return@mapNotNull null
                    if (unwrapped.filter.scope !is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) {
                        return@mapNotNull null
                    }
                    if (ability is ConditionalStaticAbility) {
                        if (attackerController == null) return@mapNotNull null
                        if (!conditionEvaluator.evaluate(
                                state,
                                ability.condition,
                                EffectContext(sourceId = attackerId, controllerId = attackerController)
                            )
                        ) return@mapNotNull null
                    }
                    unwrapped.maxBlockers
                }
                ?.minOrNull()
            // Granted static-ability form: e.g. Full Steam Ahead grants CantBeBlockedByMoreThan(1)
            // until end of turn via grantedStaticAbilities.
            val grantedLimit = state.projectedState.liveStaticGrantsOn(attackerId)
                .filterIsInstance<CantBeBlockedByMoreThan>()
                .filter { it.filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self }
                .minOfOrNull { it.maxBlockers }
            // Granted (floating) flag form (CR 509.1b): a temporary "can't be blocked by more than one
            // creature" via Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE) caps at 1.
            val flagLimit = if (
                state.projectedState.hasKeyword(
                    attackerId,
                    com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE
                )
            ) 1 else null
            val limit = listOfNotNull(staticLimit, grantedLimit, flagLimit, hostLimits[attackerId]).minOrNull()
                ?: continue

            if (count > limit) {
                val countText = if (limit == 1) "more than one creature" else "more than $limit creatures"
                return "${nameVisibleToAll(state, attackerId, attackerCard.name)} can't be blocked by $countText"
            }
        }
        return null
    }

    /**
     * The tightest blocker-count restriction of type [T] each of [attackers] gets from a battlefield
     * permanent's group clause — Flopsie, Bumi's Buddy's and Challenger Troll's "each creature you
     * control with power 4 or greater can't be blocked by more than one creature", Sonorous
     * Howlbonder's "each creature you control with menace can't be blocked except by three or more
     * creatures". The filter is resolved relative to the permanent carrying the static and matched
     * against projected state, so a creature that gains the qualifying characteristic after the host
     * arrived is covered and one that loses it drops out. `Scope.Self` is left to the attacker's own
     * read; a host that is itself an attacker is covered by its own group clause unless the filter
     * says "other". [tightest] combines two hosts' counts (min for a cap, max for a minimum).
     */
    private inline fun <reified T : StaticAbility> hostScopedBlockerCounts(
        state: GameState,
        attackers: Set<EntityId>,
        count: (T) -> Int,
        noinline tightest: (Int, Int) -> Int,
    ): Map<EntityId, Int> {
        if (attackers.isEmpty()) return emptyMap()
        val projected = state.projectedState
        val counts = mutableMapOf<EntityId, Int>()
        for (hostId in state.getBattlefield()) {
            val container = state.getEntity(hostId) ?: continue
            if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(hostId)) continue
            val cardId = container.get<CardComponent>()?.cardDefinitionId ?: continue
            for (ability in cardRegistry.getCard(cardId)?.staticAbilities.orEmpty()) {
                val unwrapped = if (ability is ConditionalStaticAbility) ability.ability else ability
                if (unwrapped !is T) continue
                val filter = blockerCountFilter(unwrapped) ?: continue
                if (filter.scope is Scope.Self) continue
                val controller = projected.getController(hostId) ?: continue
                if (ability is ConditionalStaticAbility &&
                    !conditionEvaluator.evaluate(
                        state, ability.condition, EffectContext(sourceId = hostId, controllerId = controller)
                    )
                ) continue
                resolveFilteredAttackers(state, projected, hostId, controller, filter, attackers)
                    .filterNot { it == hostId && filter.excludeSelf }
                    .forEach { counts.merge(it, count(unwrapped), tightest) }
            }
        }
        return counts
    }

    private fun blockerCountFilter(ability: StaticAbility): GroupFilter? = when (ability) {
        is CantBeBlockedByMoreThan -> ability.filter
        is CantBeBlockedByFewerThan -> ability.filter
        is CantBeBlockedUnlessAllDefendersBlock -> ability.filter
        else -> null
    }

    /**
     * Validate blocker-count caps:
     *  - **global** — while any permanent with [BlockerCountLimit] is on the battlefield (e.g.
     *    Dueling Grounds), the total number of distinct blocking creatures across all players may
     *    not exceed the smallest such cap;
     *  - **per player, this combat** — a player stamped with [BlockerCountLimitThisCombatComponent]
     *    (Mirri, Weatherlight Duelist's attack trigger) may block with at most that many of the
     *    creatures they control; a creature blocking several attackers counts once.
     * Returns an error message when violated.
     */
    private fun validateBlockerCountLimits(
        state: GameState,
        blockerIds: Set<EntityId>
    ): String? {
        if (blockerIds.isNotEmpty() && state.turnOrder.any { state.getEntity(it)?.has<BlockerCountLimitThisCombatComponent>() == true }) {
            val projected = state.projectedState
            for ((playerId, blocks) in blockerIds.groupBy { projected.getController(it) }) {
                val playerCap = playerId?.let { state.getEntity(it)?.get<BlockerCountLimitThisCombatComponent>() } ?: continue
                if (blocks.size > playerCap.maxBlockers) {
                    return "You can't block with more than " +
                        "${if (playerCap.maxBlockers == 1) "one creature" else "${playerCap.maxBlockers} creatures"} this combat"
                }
            }
        }
        var cap: Int? = null
        var capDescription = ""
        for (permId in state.getBattlefield()) {
            if (state.projectedState.hasLostAllAbilities(permId)) continue
            val cardDef = state.functioningCardDefinition(permId, cardRegistry) ?: continue
            for (ability in cardDef.staticAbilities.filterIsInstance<BlockerCountLimit>()) {
                if (cap == null || ability.maxBlockers < cap) {
                    cap = ability.maxBlockers
                    capDescription = ability.description
                }
            }
        }
        if (cap != null && blockerIds.size > cap) {
            return capDescription
        }
        return null
    }

    /**
     * Validate "can't block unless [X] also blocks" restrictions ([CantBlockUnlessCoBlocker], CR
     * 509.1b). The blocking sibling of [com.wingedsheep.engine.mechanics.combat.AttackPhaseManager]'s
     * co-attacker check.
     *
     * For each proposed blocker carrying the restriction, at least one *other* blocker in the same
     * declaration must match the restriction's filter (evaluated with projected state so
     * color/type-changing effects are honored). The co-blocker need not block the same attacker —
     * it just has to be declared as a blocker this combat. Self never counts as its own co-blocker.
     *
     * Restrictions are read through [CombatStaticScan]: printed or granted (Toby's Beast token —
     * "This token can't attack or block alone" — has no CardDefinition), and from any permanent
     * whose filter covers the blocker, so an Aura's "enchanted creature can't block alone" binds too.
     */
    private fun validateCoBlockerRequirements(
        state: GameState,
        projected: ProjectedState,
        blockerIds: Set<EntityId>,
        /** Whose restrictions to check; co-blockers are always drawn from all of [blockerIds]. */
        restrictionBlockerIds: Set<EntityId> = blockerIds,
    ): String? {
        val scan = CombatStaticScan.collect(state, cardRegistry, predicateEvaluator) { it as? CantBlockUnlessCoBlocker }
        if (scan.isEmpty()) return null
        for (blockerId in restrictionBlockerIds) {
            val restrictions = scan.filter {
                CombatStaticScan.covers(state, predicateEvaluator, it.holder, it.controller, it.ability.filter, blockerId)
            }.map { it.ability }
            for (restriction in restrictions) {
                val context = PredicateContext(sourceId = blockerId, controllerId = projected.getController(blockerId) ?: blockerId)
                val satisfied = blockerIds.count { otherId ->
                    otherId != blockerId &&
                        predicateEvaluator.matches(state, projected, otherId, restriction.coBlockerFilter, context)
                } >= restriction.minimum
                if (!satisfied) {
                    return "${publicName(state, blockerId)} ${restriction.description}"
                }
            }
        }
        return null
    }

    // =========================================================================
    // Must Be Blocked Requirements
    // =========================================================================

    /**
     * Validate "must be blocked" requirements.
     * Handles both "must be blocked by all" (Lure) and "must be blocked if able" (Gaea's Protector).
     */
    private fun validateMustBeBlockedRequirements(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>
    ): String? {
        val projected = state.projectedState
        val potentialBlockers = findPotentialBlockers(state, blockingPlayer)

        // Build reverse map: attacker → set of blockers assigned to it
        val attackerToBlockers = mutableMapOf<EntityId, MutableSet<EntityId>>()
        for ((blockerId, attackerIds) in blockers) {
            for (attackerId in attackerIds) {
                attackerToBlockers.getOrPut(attackerId) { mutableSetOf() }.add(blockerId)
            }
        }

        // 1. "Must be blocked by all" (Lure/Taunting Elf): every blocker that CAN block it MUST block it
        val mustBeBlockedByAll = findMustBeBlockedByAll(state)
        // The Lure-style attackers each potential blocker is bound to: able to block it, and inside
        // the requirement's blocker filter (Marble Priest binds only Walls).
        fun lureAttackersBinding(blockerId: EntityId): List<EntityId> =
            mustBeBlockedByAll.filter { (attackerId, requirement) ->
                requirement.binds(state, blockerId) &&
                    canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected)
            }.keys.toList()
        if (mustBeBlockedByAll.isNotEmpty()) {
            val blockerToAttackers = blockers.mapValues { it.value.toSet() }

            for (blockerId in potentialBlockers) {
                val canBlockThese = lureAttackersBinding(blockerId)

                if (canBlockThese.isEmpty()) {
                    continue
                }

                val actuallyBlocking = blockerToAttackers[blockerId] ?: emptySet()
                val blockingMustBeBlocked = actuallyBlocking.intersect(canBlockThese.toSet())

                if (blockingMustBeBlocked.isEmpty()) {
                    val blockerCard = state.getEntity(blockerId)?.get<CardComponent>()
                    val blockerName = publicName(state, blockerId)

                    val attackerNames = canBlockThese.map { attackerId -> publicName(state, attackerId) }

                    return if (canBlockThese.size == 1) {
                        "$blockerName must block ${attackerNames.first()}"
                    } else {
                        "$blockerName must block one of: ${attackerNames.joinToString(", ")}"
                    }
                }
            }
        }

        // 2. "Must be blocked if able" (Gaea's Protector): at least one creature must block it.
        // Rule 509.1c: the declaration is illegal if the number of requirements being obeyed is
        // fewer than the maximum number that could be obeyed. That maximum is a maximum bipartite
        // matching between the must-be-blocked attackers and the blockers hypothetically free to
        // cover them: a provoke-pinned blocker is only free for its pinned attacker, and a blocker
        // that can block a Lure-style attacker is claimed by that requirement (section 1 forces it
        // there). Per-pair blocking restrictions go through canCreatureBlockAttacker; declaration-
        // wide restrictions (e.g. can't-block-alone) are not modelled, so the computed maximum can
        // only over-count in those corners — never rejecting more than 509.1c would.
        // Blocker-filtered requirements never reach here: eachAttackerRequirements takes them.
        val mustBeBlockedIfAbleAttackers = findMustBeBlockedIfAble(state).map { it.attacker }.distinct()
        if (mustBeBlockedIfAbleAttackers.isNotEmpty()) {
            val provokePinnedAttackers = state.floatingEffects
                .filter { it.effect.modification is SerializableModification.MustBlockSpecificAttacker }
                .flatMap { floatingEffect ->
                    val modification =
                        floatingEffect.effect.modification as SerializableModification.MustBlockSpecificAttacker
                    floatingEffect.effect.affectedEntities.map { it to modification.attackerId }
                }
                .groupBy({ it.first }, { it.second })
                .mapValues { it.value.toSet() }
            val lureClaimedBlockers = potentialBlockers.filter { lureAttackersBinding(it).isNotEmpty() }.toSet()

            fun canHypotheticallyBlock(blockerId: EntityId, attackerId: EntityId): Boolean {
                if (blockerId in lureClaimedBlockers) return false
                provokePinnedAttackers[blockerId]?.let { pins -> if (attackerId !in pins) return false }
                return canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected)
            }

            // Maximum bipartite matching (attackers ↔ hypothetically-free blockers): its size is
            // the most requirements that could be simultaneously obeyed. Shared Kuhn's routine.
            val matchedAttackerOfBlocker = com.wingedsheep.engine.mechanics.BipartiteMatching
                .maximumMatching(mustBeBlockedIfAbleAttackers, potentialBlockers) { attackerId, blockerId ->
                    canHypotheticallyBlock(blockerId, attackerId)
                }
            val maxSatisfiable = matchedAttackerOfBlocker.size
            val satisfied = mustBeBlockedIfAbleAttackers.count { !attackerToBlockers[it].isNullOrEmpty() }

            if (satisfied < maxSatisfiable) {
                val matchedAttackers = matchedAttackerOfBlocker.values.toSet()
                val culpritId = mustBeBlockedIfAbleAttackers.first {
                    it in matchedAttackers && attackerToBlockers[it].isNullOrEmpty()
                }
                val attackerName = publicName(state, culpritId)
                return "$attackerName must be blocked if able"
            }
        }

        return null
    }

    /**
     * Validate provoke "must block specific attacker" requirements.
     */
    private fun validateProvokeRequirements(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>
    ): String? {
        val projected = state.projectedState

        val provokeConstraints = state.floatingEffects
            .filter { it.effect.modification is SerializableModification.MustBlockSpecificAttacker }
            .flatMap { floatingEffect ->
                val modification = floatingEffect.effect.modification as SerializableModification.MustBlockSpecificAttacker
                floatingEffect.effect.affectedEntities.map { blockerId ->
                    blockerId to modification.attackerId
                }
            }

        for ((blockerId, attackerId) in provokeConstraints) {
            val controller = projected.getController(blockerId)
            if (controller !in state.sharedTurnTeam(blockingPlayer)) continue

            val blockerContainer = state.getEntity(blockerId) ?: continue
            if (blockerId !in state.getBattlefield()) continue
            if (TappedBlockBypass.tappedPreventsBlocking(state, blockerId, cardRegistry, predicateEvaluator)) continue

            val attackerContainer = state.getEntity(attackerId) ?: continue
            if (!attackerContainer.has<AttackingComponent>()) continue

            if (!canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected)) continue

            val actuallyBlocking = blockers[blockerId] ?: emptyList()
            if (attackerId !in actuallyBlocking) {
                val blockerName = publicName(state, blockerId)
                val attackerName = publicName(state, attackerId)
                return "$blockerName must block $attackerName (provoke)"
            }
        }

        return null
    }

    /**
     * Validate projected "must block" requirements (e.g., from Grand Melee).
     */
    private fun validateProjectedMustBlockRequirements(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>
    ): String? {
        val projected = state.projectedState
        val potentialBlockers = findPotentialBlockers(state, blockingPlayer)

        for (blockerId in potentialBlockers) {
            if (!projected.mustBlock(blockerId)) continue

            val attackers = state.findEntitiesWith<AttackingComponent>().map { it.first }
            val canBlockAny = attackers.any { attackerId ->
                canCreatureBlockAttacker(state, blockerId, attackerId, blockingPlayer, projected)
            }

            if (!canBlockAny) continue

            if (blockerId !in blockers.keys) {
                val cardName = publicName(state, blockerId)
                return "$cardName must block this combat if able"
            }
        }

        return null
    }

    // =========================================================================
    // Helpers
    // =========================================================================

    /**
     * Which potential blockers a "must be blocked by all" requirement on one attacker binds. Every
     * creature for a plain Lure; only those matching a [MustBeBlocked.blockers] filter (evaluated
     * with the static's holder as source) for the filtered form. Several requirements on the same
     * attacker bind the union of their blockers.
     */
    private inner class ByAllRequirement(private val gates: List<MustBeBlockedHit>) {
        fun binds(state: GameState, blockerId: EntityId): Boolean = gates.any { gate ->
            gate.blockers?.binds(state, blockerId) ?: true
        }
    }

    /** Whether [blockerId] is inside this [MustBeBlocked.blockers] filter (projected state). */
    private fun BlockerGate.binds(state: GameState, blockerId: EntityId): Boolean =
        predicateEvaluator.matches(state, state.projectedState, blockerId, filter, context)

    /**
     * Every attacker with a "must be blocked by all" requirement active (Lure effects), mapped to
     * the blockers that requirement binds.
     */
    private fun findMustBeBlockedByAll(state: GameState): Map<EntityId, ByAllRequirement> {
        val attackers = state.findEntitiesWith<AttackingComponent>().map { it.first }.toSet()

        val fromFloating = state.floatingEffects
            .filter { floatingEffect ->
                floatingEffect.effect.modification is SerializableModification.MustBeBlockedByAll
            }
            .flatMap { floatingEffect ->
                floatingEffect.effect.affectedEntities.filter { it in attackers }
                    .map { MustBeBlockedHit(it) }
            }
        return (fromFloating + attackersWithMustBeBlockedStatic(state) { it == BlockerQuota.EVERY })
            .groupBy { it.attacker }
            .mapValues { (_, hits) -> ByAllRequirement(hits) }
    }

    /**
     * One attacker bound by a must-be-blocked requirement, with the blocker filter that requirement
     * carries (none: binds every blocker) and, for the static form, how many blockers it asks for.
     */
    private data class MustBeBlockedHit(
        val attacker: EntityId,
        val blockers: BlockerGate? = null,
        val quota: BlockerQuota = BlockerQuota.AT_LEAST_ONE,
    )

    /** A [MustBeBlocked.blockers] filter with the static holder's context it is evaluated in. */
    private data class BlockerGate(val filter: GameObjectFilter, val context: PredicateContext)

    /**
     * Attackers that carry a [MustBeBlocked] static ability whose quota passes [wanted], including the
     * conditional form (e.g. Frodo Baggins: gated on `SourceIsRingBearer`). The gating condition is
     * evaluated with the static's holder as the source.
     *
     * A holder's *printed* statics count only while it has its abilities: a face-down permanent has
     * none (CR 708.2a) and one that has lost all abilities (projected `lostAllAbilities`) no longer
     * imposes the requirement. Runtime grants ([ProjectedState.liveStaticGrants]) are read alongside
     * the printed ones, as the granted "can't be blocked by more than N" form is.
     */
    private fun attackersWithMustBeBlockedStatic(
        state: GameState,
        wanted: (BlockerQuota) -> Boolean,
    ): List<MustBeBlockedHit> {
        val attackers = state.findEntitiesWith<AttackingComponent>().map { it.first }
        if (attackers.isEmpty()) return emptyList()
        val projected = state.projectedState
        val attackerSet = attackers.toSet()
        val battlefield = state.getBattlefield()
        val result = mutableSetOf<MustBeBlockedHit>()

        fun apply(holder: EntityId, ability: StaticAbility) {
            val unwrapped = if (ability is ConditionalStaticAbility) ability.ability else ability
            if (unwrapped !is MustBeBlocked || !wanted(unwrapped.quota)) return
            val controller = projected.getController(holder) ?: return
            if (ability is ConditionalStaticAbility &&
                !conditionEvaluator.evaluate(
                    state, ability.condition, EffectContext(sourceId = holder, controllerId = controller)
                )
            ) return
            val filter = unwrapped.filter
            val bound = if (filter == null) {
                // Source-scoped: the holder itself must be blocked (Goblin Fire Fiend, Frodo Baggins).
                listOf(holder).filter { it in attackerSet }
            } else {
                // Projected onto other creatures via a filter, resolved relative to the holder - e.g.
                // The Masamune's "equipped creature ... must be blocked if able".
                resolveFilteredAttackers(state, projected, holder, controller, filter, attackerSet)
            }
            val gate = unwrapped.blockers?.let { f ->
                BlockerGate(f, PredicateContext(sourceId = holder, controllerId = controller))
            }
            bound.mapTo(result) { MustBeBlockedHit(it, gate, unwrapped.quota) }
        }

        for (holder in battlefield) {
            val container = state.getEntity(holder) ?: continue
            if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(holder)) continue
            val cardName = container.get<CardComponent>()?.cardDefinitionId ?: continue
            cardRegistry.getCard(cardName)?.staticAbilities.orEmpty().forEach { apply(holder, it) }
        }
        for (grant in projected.liveStaticGrants) {
            if (grant.entityId !in battlefield) continue
            apply(grant.entityId, grant.ability)
        }

        return result.toList()
    }

    /**
     * Resolve which declared attackers a filtered static (carried by [sourceId]) applies to —
     * [MustBeBlocked] and [CantBeBlockedByMoreThan] both read it. Source-relative scopes resolve against [sourceId]: `AttachedTo` -> the creature it
     * is attached to (equipped creature), `Self` -> the source, `Specific` -> the bound entity;
     * `Battlefield` matches every attacker against the base filter. Only attackers pass, and each
     * must also satisfy the base filter (evaluated with the static's source as context).
     */
    private fun resolveFilteredAttackers(
        state: GameState,
        projected: ProjectedState,
        sourceId: EntityId,
        controllerId: EntityId,
        filter: GroupFilter,
        attackerSet: Set<EntityId>,
    ): List<EntityId> {
        return attackerSet.filter { id ->
            predicateEvaluator.matchesCombatGroup(state, projected, sourceId, id, filter, controllerId)
        }
    }

    /**
     * Every "must be blocked if able" requirement on an attacker, with the blocker filter it
     * carries (Slayer's Cleaver: only an Eldrazi obeys it). These ask for one blocker, not all; with
     * [BlockerQuota.EXACTLY_ONE], for no second one either.
     */
    private fun findMustBeBlockedIfAble(state: GameState): List<MustBeBlockedHit> {
        val attackers = state.findEntitiesWith<AttackingComponent>().map { it.first }.toSet()

        val fromFloating = state.floatingEffects
            .filter { floatingEffect ->
                floatingEffect.effect.modification is SerializableModification.MustBeBlockedIfAble
            }
            .flatMap { floatingEffect ->
                floatingEffect.effect.affectedEntities.filter { it in attackers }.map { MustBeBlockedHit(it) }
            }
        return (fromFloating + attackersWithMustBeBlockedStatic(state) { it != BlockerQuota.EVERY }).distinct()
    }

    /**
     * Find all potential blockers (untapped creatures controlled by the blocking player, plus tapped
     * ones a [com.wingedsheep.sdk.scripting.CanBlockAsThoughUntapped] covers).
     */
    private fun findPotentialBlockers(state: GameState, blockingPlayer: EntityId): List<EntityId> {
        val projected = state.projectedState
        return state.getBattlefield()
            .filter { entityId ->
                val container = state.getEntity(entityId) ?: return@filter false
                container.get<CardComponent>() ?: return@filter false
                val controller = projected.getController(entityId)

                projected.isCreature(entityId) &&
                    !projected.isBattle(entityId) &&
                    controller in state.sharedTurnTeam(blockingPlayer) &&
                    !TappedBlockBypass.tappedPreventsBlocking(state, entityId, cardRegistry, predicateEvaluator)
            }
    }

    // =========================================================================
    // CantBlockUnless
    // =========================================================================

    /**
     * Validate CantBlockUnless restrictions for a blocker.
     */
    private fun validateCantBlockUnless(
        state: GameState,
        blockerId: EntityId,
        blockingPlayer: EntityId,
        projected: ProjectedState
    ): String? {
        val container = state.getEntity(blockerId) ?: return null
        // A face-down creature has no printed abilities (CR 708.2a); one that lost all abilities
        // no longer has this one either (CR 604.2).
        if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(blockerId)) return null
        val cardComponent = container.get<CardComponent>() ?: return null
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return null

        val restriction = cardDef.staticAbilities
            .filterIsInstance<CantBlockUnless>()
            .firstOrNull { it.filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self } ?: return null

        val attackers = state.entities.filter { (_, c) -> c.has<AttackingComponent>() }
        if (attackers.isEmpty()) return null

        val anyAttacker = attackers.keys.first()
        val attackingPlayer = projected.getController(anyAttacker) ?: return null

        val effectContext = EffectContext(
            sourceId = blockerId,
            controllerId = projected.getController(blockerId) ?: blockingPlayer,
        )
        if (!conditionEvaluator.evaluate(state, restriction.condition, effectContext)) {
            return "${publicName(state, blockerId)} ${restriction.description}"
        }

        return null
    }

    /**
     * Check if a creature has a CantBlockUnless restriction.
     */
    private fun hasCantBlockUnlessRestriction(
        state: GameState,
        blockerId: EntityId,
        blockingPlayer: EntityId,
        projected: ProjectedState
    ): Boolean {
        val container = state.getEntity(blockerId) ?: return false
        if (container.has<FaceDownComponent>() || projected.hasLostAllAbilities(blockerId)) return false
        val cardComponent = container.get<CardComponent>() ?: return false
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return false

        val restriction = cardDef.staticAbilities
            .filterIsInstance<CantBlockUnless>()
            .firstOrNull { it.filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self } ?: return false

        val attackers = state.entities.filter { (_, c) -> c.has<AttackingComponent>() }
        if (attackers.isEmpty()) return false

        val anyAttacker = attackers.keys.first()
        val attackingPlayer = projected.getController(anyAttacker) ?: return false

        val effectContext = EffectContext(
            sourceId = blockerId,
            controllerId = projected.getController(blockerId) ?: blockingPlayer,
        )
        return !conditionEvaluator.evaluate(state, restriction.condition, effectContext)
    }

    // =========================================================================
    // Block Taxes
    // =========================================================================

    internal fun pauseForBlockTaxConfirmation(
        state: GameState,
        blockingPlayer: EntityId,
        blockers: Map<EntityId, List<EntityId>>,
        taxes: Map<EntityId, Int>,
        selections: List<BlockTaxSelection> = emptyList(),
        tapPayments: List<CombatTapPayment> = emptyList(),
    ): ExecutionResult {
        val (payingPlayer, totalTax) = taxes.entries.first()
        val life = CombatTaxes.blockLifePayments(state, cardRegistry, blockers, predicateEvaluator)[payingPlayer] ?: 0
        val price = listOfNotNull(
            "{$totalTax}".takeIf { totalTax > 0 },
            "$life life".takeIf { life > 0 }
        ).joinToString(" and ")
        val manaCost = com.wingedsheep.sdk.core.ManaCost(
            List(totalTax) { com.wingedsheep.sdk.core.ManaSymbol.generic(1) }
        )
        val manaSolver = com.wingedsheep.engine.mechanics.mana.ManaSolver(cardRegistry, predicateEvaluator)
        // Sources with a "tap another permanent" sub-cost (Springleaf Drum, Gene Pollinator) stay
        // off the menu: the combat-tax resumer can't ask for the extra permanent. The player can
        // still activate them inside the payment window (CR 605.3a), as ManaPaymentWindow does.
        val reserved = tapPayments.mapTo(mutableSetOf()) { it.permanent }
        val sources = manaSolver.findAvailableManaSources(state, payingPlayer)
            .filter { it.entityId !in reserved && it.tapPermanentsSubCost == null }
        val sourceOptions = sources.pickOptions()
        val solution = manaSolver.solve(state, payingPlayer, manaCost, excludeSources = reserved)
        val autoPaySuggestion = solution?.sources?.map { it.entityId } ?: emptyList()

        val continuation = com.wingedsheep.engine.core.BlockTaxManaSelectionContinuation(
            blockingPlayer = blockingPlayer,
            blockers = blockers,
            manaCost = manaCost,
            availableSources = sourceOptions,
            autoPaySuggestion = autoPaySuggestion,
            payingPlayer = payingPlayer,
            remainingTaxes = taxes - payingPlayer,
            selections = selections,
            tapPayments = tapPayments,
        )
        return state.suspendForDecision(
            question = { decisionId ->
                com.wingedsheep.engine.core.SelectManaSourcesDecision(
                    id = decisionId,
                    playerId = payingPlayer,
                    prompt = "Pay $price to block with the declared creatures",
                    context = com.wingedsheep.engine.core.DecisionContext(
                        sourceId = null,
                        sourceName = "Block tax",
                        phase = com.wingedsheep.engine.core.DecisionPhase.COMBAT,
                    ),
                    availableSources = sourceOptions,
                    requiredCost = manaCost.toString(),
                    autoPaySuggestion = autoPaySuggestion,
                    canDecline = true,
                )
            },
            answer = continuation
        )
    }

}
