package com.wingedsheep.ai.engine

import com.wingedsheep.engine.handlers.actions.decision.legalOrComplete
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent
import com.wingedsheep.ai.engine.advisor.AdvisorDecisionContext
import com.wingedsheep.ai.engine.advisor.CardAdvisorRegistry
import com.wingedsheep.ai.engine.budget.BudgetPolicy
import com.wingedsheep.ai.engine.budget.DecisionBudget
import com.wingedsheep.ai.engine.budget.LegacyBudgetPolicy
import com.wingedsheep.ai.engine.evaluation.BoardEvaluator
import com.wingedsheep.ai.engine.evaluation.BoardPresence
import com.wingedsheep.ai.engine.evaluation.CardAdvantage
import com.wingedsheep.ai.engine.evaluation.LifeDifferential
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.ExpiringGrantWindow
import com.wingedsheep.ai.engine.knowledge.GraveyardSynergy
import com.wingedsheep.ai.engine.knowledge.IntentCatalog
import com.wingedsheep.ai.engine.knowledge.TargetPolarity
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.engine.rollout.FastDecisionResponder
import com.wingedsheep.engine.core.CastWhileSearchingContinuation
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.mechanics.cost.isFreeManaPayment
import com.wingedsheep.engine.handlers.effects.composite.asConditional
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.targeting.NumericTargetEquality
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.engine.handlers.effects.permanent.types.ChangeWordInTextExecutor
import com.wingedsheep.engine.handlers.effects.player.VoteExecutor
import com.wingedsheep.engine.handlers.effects.stack.ContestedRetargetLogic
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.ControllerComponent
import com.wingedsheep.engine.state.components.identity.OwnerComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.player.LandDropsComponent
import com.wingedsheep.engine.state.components.player.PlayerLostComponent
import com.wingedsheep.engine.state.components.player.SkipDrawStepComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Sector
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.BecomeBlockingEffect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.SecretChoice
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.serialization.CardSerialization
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.random.Random

/**
 * Handles all [PendingDecision] types by evaluating possible responses
 * and picking the one that leads to the best board state.
 *
 * For decisions with small branching factors (yes/no, color, mode), it
 * simulates each option. For larger spaces, it uses MTG-aware heuristics.
 *
 * Card-specific overrides are checked first via [CardAdvisorRegistry].
 *
 * **On the decision budget:** every scan in here is already bounded to at most ~11 simulations by
 * construction (a yes/no is 2, a colour is 5, a number is sampled to 11, targets are pre-ranked and
 * truncated), which is at or below what even [com.wingedsheep.ai.engine.budget.BudgetTier.ROUTINE]
 * allows. The one place a budget can genuinely bind is the target pre-rank cut, so that is the one
 * place it is wired. Threading it through the other twenty responders would be plumbing that
 * changes no number.
 */
class DecisionResponder(
    private val simulator: GameSimulator,
    private val evaluator: BoardEvaluator,
    private val advisorRegistry: CardAdvisorRegistry = CardAdvisorRegistry(),
    private val budgetPolicy: BudgetPolicy = LegacyBudgetPolicy,
    /**
     * Phase 6: structural card knowledge. Reaches the two places this class ranks *permanents* —
     * which one to sacrifice, and which one a removal decision should kill — so a mid-resolution
     * decision prices an opposing Icy Manipulator the way `Strategist` now does.
     * [IntentCatalog.NONE] is the off position and leaves both at their pre-Phase-6 behaviour.
     */
    private val intents: IntentCatalog = IntentCatalog.NONE,
    /**
     * [AiProfile.castabilityAwareCardSelection]: rank keep / take / discard / search choices with
     * [CardSelectionValue] instead of the battlefield-land-count heuristic. Off leaves every one of
     * those answers exactly as it was.
     */
    private val castabilityAwareCardSelection: Boolean = false,
    /**
     * [AiProfile.informedChoiceDecisions]: break simulation ties on colour, land-type,
     * creature-type and card-name choices with [ChoicePriors], shortlist the open-ended name and
     * creature-type lists instead of simulating every entry, and price a pending "skip your draw
     * step" marker as the card it costs. Off is the historical behaviour, byte for byte.
     */
    private val informedChoices: Boolean = false,
    /**
     * [AiProfile.fillUpToMaxTargets]: grow an "up to N" target answer past its first pick while
     * each added target improves the simulated result, and always fill a requirement to its
     * minimum. Off answers every requirement with exactly one target, as it always has.
     */
    private val fillUpToMaxTargets: Boolean = false,
    /**
     * [AiProfile.selectionCountsByValue]: an unlabelled "choose up to N" takes N even when the
     * options don't outnumber it, and a scry-to-bottom or surveil-to-graveyard choice sends exactly
     * the cards worth less than [LOOK_KEEP_THRESHOLD] — possibly none, possibly all. Off is the
     * historical count logic.
     */
    private val selectionCountsByValue: Boolean = false,
    /**
     * [AiProfile.holdUnusablePumps]: decline an optional payment whose only payoff is an
     * end-of-turn grant on creatures that cannot attack or block this turn. Off is the historical
     * tie-to-yes.
     */
    private val holdUnusablePumps: Boolean = false,
    /**
     * [AiProfile.pumpsNeedAPlannedAttack]: under [holdUnusablePumps], a beginning-of-combat
     * payment on our own turn asks this advisor which creatures it would attack with on the yes
     * branch, and grants on the creatures left home count as unspendable. Null (the default)
     * keeps "can attack" as the only test.
     */
    private val combatAdvisor: CombatAdvisor? = null,
    /**
     * [AiProfile.surplusAwareLands]: an optional target is not picked when the pick returns one of
     * our own lands to a hand whose other lands already cover this turn's and next turn's land
     * drops ([strandsALand]). Off is the historical evaluator-only comparison.
     */
    private val surplusAwareLands: Boolean = false,
    /** Secret commitments are chosen independently of other players' unrevealed answers. */
    private val secretChoiceRandom: Random = Random.Default,
    /**
     * [AiProfile.targetPolarityFromEffect]: a target slot the ability's effect reads as
     * [TargetPolarity.BENEFICIAL] — a shield counter, a pump, an untap — draws from our own side
     * whenever our side has a legal target, and ties break toward our most valuable permanent
     * instead of toward the best *removal* target. Off is the historical removal-oriented ranking.
     */
    private val targetPolarityFromEffect: Boolean = false,
    /**
     * [AiProfile.selectionSeesWhoseCards]: a card choice off the battlefield is read by what the
     * choice does to whom ([selectionFate]) — which player's card moves, and whether it leaves a
     * hand or arrives in one — instead of by its prompt's wording. An opponent's discard or
     * exile takes the card most valuable to *them*; our own takes our least valuable; a choice
     * that hands us cards takes as many as it may. Off is the prompt-word routing.
     */
    private val selectionSeesWhoseCards: Boolean = false,
    /**
     * [AiProfile.topOrBottomWeighsTheDraw]: "put it on the top or bottom of its owner's library"
     * keeps the card on top only when it is worth at least an average draw from that library
     * ([CardSelectionValue], so a land-short hand digs for a land). Off is the simulation tie,
     * which always resolved to the first option, the top.
     */
    private val topOrBottomWeighsTheDraw: Boolean = false,
    /**
     * [AiProfile.lookDigsForLand]: under [selectionCountsByValue], a scry or surveil by a hand
     * short of lands ([CardSelectionValue.landShort]) keeps a card on top only when it is worth at
     * least an average draw from the library, not merely [LOOK_KEEP_THRESHOLD] — so a spell that
     * would queue behind the spells already waiting on lands goes, to dig for the land. Off keeps
     * the fixed threshold.
     */
    private val lookDigsForLand: Boolean = false,
) {
    private val priors: ChoicePriors? = if (informedChoices) ChoicePriors(simulator.cardRegistry) else null
    private val spellRedirect = SpellRedirectChoice(simulator.cardRegistry, intents)

    var forcedPlayPicker: (GameState, EntityId) -> GameAction = simulator::completeForcedPlay

    /**
     * Everyone loses the life they bid and the lowest bidder is punished on top (Goblin Game): the
     * floor is always the lowest bid, so go over it by an amount nobody can predict, up to a third of
     * our life. Null for every other bid, and when we are too low to afford more than the floor.
     */
    private fun lowestPaysExtraBid(
        state: GameState, decision: ChooseNumberDecision, bid: SecretChoice.Number?, playerId: EntityId,
    ): Int? {
        if (bid?.lowestEffect == null || bid.highestEffect != null || bid.eachEffect !is LoseLifeEffect) return null
        val most = minOf(state.lifeTotal(playerId) / 3, decision.maxValue)
        val least = decision.minValue + 1
        return if (most < least) null else secretChoiceRandom.nextInt(least, most + 1)
    }

    fun respond(state: GameState, decision: PendingDecision, playerId: EntityId): DecisionResponse {
        // Secret commitments must bypass both simulation and advisors: either can inspect the
        // saved private answers and let the last chooser respond to information they cannot see.
        val secret = (state.peekContinuation() as? Suspension)?.takeIf {
            it.question.id == decision.id
        }?.answer as? SecretChoiceContinuation
        if (secret != null) {
            when (decision) {
                is ChooseNumberDecision -> {
                    val numeric = secret.effect.choice as? SecretChoice.Number
                    // Ranked bids can cost the chosen amount of life. Stay at the allowed floor
                    // rather than risking a lethal bid or consulting opponents' hidden numbers.
                    lowestPaysExtraBid(state, decision, numeric, playerId)?.let { return NumberChosenResponse(decision.id, it) }
                    val ranked = numeric != null && (numeric.eachEffect != null || numeric.highestEffect != null ||
                        numeric.lowestEffect != null || numeric.tiedEffect != null)
                    return NumberChosenResponse(decision.id, if (ranked) decision.minValue else
                        secretChoiceRandom.nextLong(decision.minValue.toLong(), decision.maxValue.toLong() + 1).toInt())
                }
                is SelectCardsDecision -> return respondSecretEntity(state, decision, playerId)
                is ChooseOptionDecision -> if (secret.effect.choice is SecretChoice.Word) {
                    return OptionChosenResponse(decision.id, secretChoiceRandom.nextInt(decision.options.size))
                }
                else -> {}
            }
        }
        if (decision is YesNoDecision && LifeAuction.mustPass(state, decision)) {
            return YesNoResponse(decision.id, choice = false)
        }
        // Try card-specific advisor first
        val sourceName = decision.context.sourceName
        if (sourceName != null) {
            val advisor = advisorRegistry.getAdvisor(sourceName)
            if (advisor != null) {
                val ctx = AdvisorDecisionContext(
                    state = state,
                    projected = state.projectedState,
                    playerId = playerId,
                    decision = decision,
                    sourceCardName = sourceName,
                    evaluator = evaluator,
                    simulator = simulator
                )
                advisor.respondToDecision(ctx)?.let { return it }
            }
        }

        // Fall through to generic logic
        respondVote(state, decision, playerId)?.let { return it }
        return when (decision) {
            is PlayCardDecision -> PlayCardResponse(decision.id,
                forcedPlayPicker(state, decision.playerId))
            is ChooseTargetsDecision ->
                decision.legalOrComplete(state, respondTargets(state, decision, playerId, budgetPolicy.budgetForDecision(state, playerId)))
            is SelectCardsDecision -> respondSelectCards(state, decision, playerId)
            is YesNoDecision -> if (!decision.yesAvailable) YesNoResponse(decision.id, false)
                else respondYesNo(state, decision, playerId)
            is BatchYesNoDecision -> respondBatchYesNo(state, decision, playerId)
            is ChooseModeDecision -> respondModes(state, decision, playerId)
            is ChooseColorDecision -> respondColor(state, decision, playerId)
            is ChooseNumberDecision -> respondNumber(state, decision, playerId)
            is DistributeDecision -> respondDistribute(state, decision, playerId)
            is OrderObjectsDecision -> respondOrder(state, decision, playerId)
            // The AI never turns automatic ordering off; answering for a seat that did (a timeout)
            // keeps the order the abilities triggered in, which is what automatic ordering does.
            is OrderTriggersDecision -> TriggerOrderResponse(decision.id, decision.triggers.indices.toList())
            is SplitPilesDecision -> respondSplitPiles(state, decision, playerId)
            is ChooseOptionDecision -> respondOption(state, decision, playerId)
            is ChooseReplacementDecision -> respondReplacement(state, decision, playerId)
            is BudgetModalDecision -> respondBudgetModal(state, decision, playerId)
            is FlipOntoBattlefieldDecision -> FlipAim.respond(state, decision, playerId)
            is AssignDamageDecision -> respondDamageAssignment(state, decision)
            is CombatResolutionDecision -> respondCombatResolution(state, decision, playerId)
            is SearchLibraryDecision -> respondSearchLibrary(state, decision, playerId)
            is ReorderLibraryDecision -> respondReorderLibrary(state, decision, playerId)
            is SelectManaSourcesDecision -> respondManaSelection(decision)
        }
    }

    /**
     * A vote (CR 701.38) is worth what it would do if it carried: the plain simulation stops at the
     * next voter's ballot, where every choice still looks the same.
     */
    private fun respondVote(state: GameState, decision: PendingDecision, playerId: EntityId): DecisionResponse? {
        val answers: List<DecisionResponse> = when (decision) {
            is ChooseOptionDecision -> decision.options.indices.map { OptionChosenResponse(decision.id, it) }
            is SelectCardsDecision -> decision.options.map { CardsSelectedResponse(decision.id, listOf(it)) } +
                if (decision.minSelections == 0) listOf(CardsSelectedResponse(decision.id, emptyList())) else emptyList()
            else -> return null
        }
        val onlyVote = VoteExecutor.asOnlyVote(state, decision.id) ?: return null
        return answers.maxByOrNull { evaluateResult(state, simulator.simulateDecision(onlyVote, it), playerId) }
    }

    /** Ballot desirability uses only the visible board, never earlier private votes. */
    private fun respondSecretEntity(
        state: GameState,
        decision: SelectCardsDecision,
        playerId: EntityId,
    ): CardsSelectedResponse {
        val projected = state.projectedState
        fun publicValue(id: EntityId): Int =
            (projected.getPower(id) ?: 0).coerceAtLeast(0) + (projected.getToughness(id) ?: 0).coerceAtLeast(0)
        val candidates = decision.options.filter {
            projected.isCreature(it) &&
                projected.getController(it)?.let { controller -> state.isOpponentOf(controller, playerId) } == true &&
                !projected.hasKeyword(it, Keyword.INDESTRUCTIBLE)
        }
        val best = candidates.maxByOrNull(::publicValue)
            ?: if (decision.minSelections > 0) decision.options.minByOrNull(::publicValue) else null
        return CardsSelectedResponse(decision.id, listOfNotNull(best))
    }

    // ── Text-change replacement (Crystal Spray, Artificial Evolution) ────

    /**
     * Which word becomes which. A color word or basic land type change (Alter Reality, Glamerdye,
     * Crystal Spray) simulates every legal replacement of each word the target carries, plus one
     * that changes a word it doesn't carry, which leaves the target as it is: the best board wins,
     * so "nonblack" on an opposing Terror becomes "nonwhite" to save a white creature, and our own
     * protection is never turned away from the opponent's colour for nothing. The first replacement
     * was the old answer whatever the board, so the spell was judged, and cast, by a random edit.
     *
     * A creature-type change (Artificial Evolution) offers hundreds of types a side, too many to
     * simulate: it keeps the pre-selected word and the first valid replacement.
     */
    private fun respondReplacement(
        state: GameState,
        decision: ChooseReplacementDecision,
        playerId: EntityId,
    ): DecisionResponse {
        val change = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? ChooseReplacementContinuation
        if (change?.mode == ReplacementMode.WORD) {
            val carried = ChangeWordInTextExecutor.relevantWords(state, change.targetId)
            val (onTarget, absent) = decision.fromOptions.indices.partition { decision.fromOptions[it] in carried }
            val pairs = absent.take(1).flatMap { from -> decision.allowedToByFrom[from].take(1).map { from to it } } +
                onTarget.flatMap { from -> decision.allowedToByFrom[from].map { from to it } }
            // The harmless replacement is listed first, so it keeps every tie.
            if (pairs.isNotEmpty()) {
                val (from, to) = if (onTarget.isEmpty()) pairs.first() else bestWithTieBreak(pairs, { 0.0 }) { (from, to) ->
                    val answer = ReplacementChosenResponse(decision.id, from, to)
                    evaluateResult(state, simulator.simulateDecision(state, answer), playerId)
                }
                return ReplacementChosenResponse(decision.id, from, to)
            }
        }
        val fromIndex = decision.defaultFromIndex?.takeIf { it in decision.fromOptions.indices } ?: 0
        val allowed = decision.allowedToByFrom.getOrNull(fromIndex)
        val toIndex = allowed?.firstOrNull()
            ?: decision.toOptions.indices.firstOrNull { decision.toOptions[it] != decision.fromOptions.getOrNull(fromIndex) }
            ?: 0
        return ReplacementChosenResponse(decision.id, fromIndex, toIndex)
    }

    // ── Target selection ─────────────────────────────────────────────────

    private fun respondTargets(
        state: GameState,
        decision: ChooseTargetsDecision,
        playerId: EntityId,
        budget: DecisionBudget,
    ): DecisionResponse {
        val maxCandidates = budget.allowances.targetCandidates
        val polarities = if (targetPolarityFromEffect) {
            TargetSelection.decisionPolarities(state, decision, intents)
        } else {
            emptyMap()
        }
        val taken = if (targetPolarityFromEffect) TargetSelection.decisionTakenSlots(state, decision, intents) else emptySet()
        val blockers = if (targetPolarityFromEffect) TargetSelection.decisionBlockerSlots(state, decision, intents) else emptySet()
        fun poolFor(req: TargetRequirementInfo, legal: List<EntityId>): List<EntityId> =
            polarityPool(state, legal, playerId, polarities[req.index], optional = req.minTargets == 0, taken = req.index in taken)
                .let { if (req.index in blockers) TargetSelection.withoutNonBlockers(state, it, req.minTargets, playerId, intents) else it }
        fun heuristicFor(req: TargetRequirementInfo): (EntityId) -> Double =
            when (polarities[req.index]) {
                TargetPolarity.BENEFICIAL -> { id -> beneficialTargetHeuristic(state, id, playerId, req.index in taken) }
                TargetPolarity.HARMFUL -> { id -> harmfulTargetHeuristic(state, id, playerId) }
                else -> { id -> targetHeuristic(state, id, playerId) }
            }
        if (decision.targetRequirements.size == 1) {
            val req = decision.targetRequirements.first()
            val shieldPool = if (targetPolarityFromEffect) TargetSelection.dividedPreventionPool(state, decision, intents) else null
            if (shieldPool != null) {
                val shielded = PreventionDivision.targets(
                    state, decision.legalTargets[req.index].orEmpty(), playerId, shieldPool, req.maxTargets,
                ) { creatureKillValue(state, it) }
                if (shielded.size >= req.minTargets) return TargetsResponse(decision.id, mapOf(req.index to shielded))
            }
            val damagePool = if (targetPolarityFromEffect) TargetSelection.dividedDamagePool(state, decision, intents) else null
            if (damagePool != null && req.exclusiveGroups == null && req.distinctCategories == null &&
                req.selectionGroups == null && req.totalCap == null
            ) {
                val killed = DamageDivision.targets(
                    state, decision.legalTargets[req.index].orEmpty(), playerId, decision.context.sourceId, damagePool, req.maxTargets,
                ) { creatureKillValue(state, it) }
                if (killed.isNotEmpty() && killed.size >= req.minTargets) {
                    return TargetsResponse(decision.id, mapOf(req.index to killed))
                }
            }
            if (req.exclusiveGroups != null || req.distinctCategories != null) {
                val picks = constrainedTargetSelection(decision.legalTargetsFor(req.index, emptyMap()), req.minTargets, req.maxTargets,
                    req.selectionGroups, req.exclusiveGroups, heuristicFor(req), req.distinctCategories)
                return TargetsResponse(decision.id, mapOf(req.index to picks))
            }
            val equalityGroups = req.selectionGroups
            if (equalityGroups != null) {
                val best = groupedTargets(state, playerId, req, equalityGroups, polarities[req.index], heuristicFor(req)) {
                    TargetsResponse(decision.id, mapOf(req.index to it))
                }
                return TargetsResponse(decision.id, mapOf(req.index to best))
            }
            val legal = decision.legalTargets[req.index]
                // A target whose own value is over a "total … N or less" cap can never be picked;
                // growTargets' simulation rejects the combinations that go over.
                ?.let { all -> req.totalCap?.let { cap -> all.filter { (req.targetValues?.get(it) ?: 0) <= cap } } ?: all }
                ?: return cancelOrFirst(decision)
            if (legal.isEmpty()) return cancelOrFirst(decision)
            val targets = poolFor(req, legal)
            // An optional slot whose every legal target is on the wrong side stays empty.
            if (targets.isEmpty()) return TargetsResponse(decision.id, mapOf(req.index to emptyList()))
            // While a trigger is still going on the stack, simulation can tie all its targets.
            // A tap-or-untap choice can use our tapped permanent or an opponent's untapped one.
            val trigger = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
                ?.answer as? TriggeredAbilityContinuation
            val heuristic: (EntityId) -> Double = if (polarities[req.index] == TargetPolarity.FLEXIBLE &&
                trigger != null && TargetPolarityAnalyzer.isTapOrUntapChoice(trigger.effect)
            ) {
                { id -> untapValue(state, id, playerId, mayTapInstead = true) }
            } else heuristicFor(req)

            // For small target pools, simulate each; for large pools, use heuristics then simulate top candidates
            val candidates = if (targets.size <= maxCandidates) {
                targets
            } else if (targetPolarityFromEffect) {
                TargetSelection.simulationCandidates(
                    state, targets.sortedByDescending(heuristic), maxCandidates, playerId, polarities[req.index],
                )
            } else {
                targets.sortedByDescending(heuristic).take(maxCandidates)
            }

            val optional = req.minTargets == 0
            val best = pickBestBySimulation(
                state, candidates, playerId,
                reject = { optional && strandsALand(state, it.state, playerId) },
                heuristic = heuristic,
                beneficial = polarities[req.index] == TargetPolarity.BENEFICIAL,
            ) { target ->
                TargetsResponse(decision.id, mapOf(req.index to listOf(target)))
            }
            val picks = if (fillUpToMaxTargets) {
                growTargets(state, playerId, req, best, candidates, targets) { picked ->
                    TargetsResponse(decision.id, mapOf(req.index to picked))
                }
            } else {
                listOf(best)
            }
            val bestResponse = TargetsResponse(decision.id, mapOf(req.index to picks))

            // For optional targets (minTargets == 0), also consider picking no targets
            if (optional) {
                val skipResponse = TargetsResponse(decision.id, mapOf(req.index to emptyList()))
                val bestResult = simulator.simulateDecision(state, bestResponse)
                if (strandsALand(state, bestResult.state, playerId)) return skipResponse
                val bestScore = evaluateResult(state, bestResult, playerId)
                val skipScore = evaluateResult(state,simulator.simulateDecision(state, skipResponse), playerId)
                // An even trade is still worth taking when it strips the opponent's graveyard (or
                // mills them) — the part of the result the evaluator can't see.
                val even = skipScore == bestScore ||
                    kotlin.math.abs(skipScore - bestScore) <= TIE_EPSILON * maxOf(1.0, kotlin.math.abs(bestScore))
                val evenButUseful = even && bestScore != Double.NEGATIVE_INFINITY &&
                    libraryAndGraveyardPreference(state, bestResult.state, playerId) > 0.0
                // A spell copy's slot left empty keeps the original's target. On the wrong side of a
                // read one-sided slot that is the worse pick even when the simulation can't tell the
                // two apart — a copied Giant Growth wears off before the evaluator sees it.
                val keepsWrongSide = TargetSelection.keptCopyTarget(state, decision, req.index)?.let { kept ->
                    when (polarities[req.index]) {
                        TargetPolarity.BENEFICIAL -> !TargetSelection.isOurs(state, kept, playerId)
                        TargetPolarity.HARMFUL -> TargetSelection.isOurs(state, kept, playerId)
                        else -> false
                    }
                } ?: false
                if (skipScore >= bestScore && !evenButUseful && !(even && keepsWrongSide)) return skipResponse
            }

            return bestResponse
        }

        // Multi-target: choose each requirement against a complete, progressively updated answer. Every probe
        // still has to be a *complete* answer to the decision — `DecisionValidators.validateTargets`
        // rejects a response that leaves a mandatory requirement out, and a rejected probe comes
        // back as `SimulationResult.Illegal` carrying the unchanged state, so every candidate would
        // score identically: the pick would collapse to "the first legal target", and the optional
        // pick-vs-skip comparison below would tie and always skip. Varying one requirement against a
        // complete baseline for the others keeps the comparison meaningful. Carry each selected
        // answer into the next probe: independently legal replacements can conflict when combined
        // (two copy slots choosing the same object for one target requirement).
        // A slot that reads an earlier target draws from the earlier picks' table, and every probe
        // re-picks the later slots that probe would unseat, so no probe is illegal for that reason.
        var selected = minimalCompleteSelection(decision)
        fun probe(index: Int, picks: List<EntityId>) =
            TargetsResponse(decision.id, decision.repairSlotsAfter(index, selected + (index to picks)))
        for (req in decision.targetRequirements) {
            val targets = poolFor(req, decision.legalTargetsFor(req.index, selected))
            val heuristic = heuristicFor(req)
            val groups = req.selectionGroups
            val answer = if (req.exclusiveGroups != null || req.distinctCategories != null) {
                constrainedTargetSelection(targets, req.minTargets, req.maxTargets, req.selectionGroups,
                    req.exclusiveGroups, heuristic, req.distinctCategories)
            } else if (groups != null) {
                groupedTargets(
                    state, playerId, req, groups.map { group -> group.filter { it in targets } }, polarities[req.index], heuristic,
                ) { probe(req.index, it) }
            } else if (targets.isEmpty()) {
                emptyList()
            } else {
                val candidates = if (targetPolarityFromEffect && targets.size > maxCandidates) {
                    TargetSelection.simulationCandidates(
                        state, targets.sortedByDescending(heuristic), maxCandidates, playerId, polarities[req.index],
                    )
                } else {
                    targets.take(maxCandidates)
                }
                val best = pickBestBySimulation(
                    state, candidates, playerId,
                    reject = { req.minTargets == 0 && strandsALand(state, it.state, playerId) },
                    heuristic = heuristic,
                    beneficial = polarities[req.index] == TargetPolarity.BENEFICIAL,
                ) { target ->
                    probe(req.index, listOf(target))
                }
                val picks = if (fillUpToMaxTargets) {
                    growTargets(state, playerId, req, best, candidates, targets) { picked ->
                        probe(req.index, picked)
                    }
                } else {
                    listOf(best)
                }
                // For optional targets, compare best pick against skipping
                if (req.minTargets == 0) {
                    val pickResponse = probe(req.index, picks)
                    val skipResponse = probe(req.index, emptyList())
                    val pickResult = simulator.simulateDecision(state, pickResponse)
                    val pickScore = evaluateResult(state, pickResult, playerId)
                    val skipScore = evaluateResult(state,simulator.simulateDecision(state, skipResponse), playerId)
                    if (skipScore >= pickScore || strandsALand(state, pickResult.state, playerId)) emptyList()
                    else picks
                } else {
                    picks
                }
            }
            selected = decision.repairSlotsAfter(req.index, selected + (req.index to answer))
        }
        return TargetsResponse(decision.id, selected)
    }

    /**
     * The targets of a slot whose picks must share a trait — "up to two target cards from a single
     * graveyard" (Gravegouger): the best answer inside any one of [groups]. The board evaluator can't
     * see a graveyard, so equal scores go to [libraryAndGraveyardPreference]. Without it Gravegouger
     * exiled our own cards, which came first. An optional slot takes nothing from the wrong side.
     */
    private fun groupedTargets(
        state: GameState,
        playerId: EntityId,
        req: TargetRequirementInfo,
        groups: List<List<EntityId>>,
        polarity: TargetPolarity?,
        heuristic: (EntityId) -> Double,
        respond: (List<EntityId>) -> DecisionResponse,
    ): List<EntityId> {
        val optional = req.minTargets == 0
        val minimum = maxOf(1, req.minTargets)
        val answers = groups.flatMap { group ->
            val pool = if (optional) polarityPool(state, group, playerId, polarity, optional = true) else group
            val ranked = pool.sortedByDescending(heuristic)
            val maximum = minOf(if (fillUpToMaxTargets) req.maxTargets else minimum, ranked.size)
            (minimum..maximum).map { ranked.take(it) }
        }.toMutableList()
        if (optional) answers.add(emptyList())
        val scored = answers.map { picks ->
            val result = simulator.simulateDecision(state, respond(picks))
            Triple(picks, result, evaluateResult(state, result, playerId))
        }
        val top = scored.maxOfOrNull { it.third } ?: return emptyList()
        if (top == Double.NEGATIVE_INFINITY) return scored.first().first
        val tolerance = TIE_EPSILON * maxOf(1.0, kotlin.math.abs(top))
        return scored.filter { top - it.third <= tolerance }.maxBy { libraryAndGraveyardPreference(state, it.second.state, playerId) }.first
    }

    /**
     * Grow a one-target answer for [req] toward [TargetRequirementInfo.maxTargets], under
     * [fillUpToMaxTargets]. Each round simulates every remaining candidate added to the picks so
     * far and keeps the best one if it beats the current answer — "up to two other target
     * creatures" takes the second counter when a second creature is worth countering, and stops
     * before one on the opponent's side. Below [TargetRequirementInfo.minTargets] a pick is taken
     * whatever it scores (only a legal one), drawing on [allTargets] once [candidates] run out: a
     * mandatory "two target creatures" answered with one is not a weaker answer but an illegal one.
     */
    private fun growTargets(
        state: GameState,
        playerId: EntityId,
        req: TargetRequirementInfo,
        first: EntityId,
        candidates: List<EntityId>,
        allTargets: List<EntityId>,
        respond: (List<EntityId>) -> DecisionResponse,
    ): List<EntityId> {
        val picks = mutableListOf(first)
        if (req.maxTargets <= 1 && req.minTargets <= 1) return picks
        var score = evaluateResult(state,simulator.simulateDecision(state, respond(picks)), playerId)
        while (picks.size < req.maxTargets) {
            val mandatory = picks.size < req.minTargets
            val pool = (if (mandatory) candidates + allTargets else candidates).distinct().filterNot(picks::contains)
            val scored = pool.map { it to evaluateResult(state,simulator.simulateDecision(state, respond(picks + it)), playerId) }
            val (next, nextScore) = scored.maxByOrNull { it.second } ?: break
            // Short of the minimum every probe is illegal, so an unscorable pick is still taken.
            val stillShort = picks.size + 1 < req.minTargets
            if (nextScore == Double.NEGATIVE_INFINITY && !stillShort) break
            if (!mandatory && nextScore <= score) break
            picks += next
            score = nextScore
        }
        return picks
    }

    /**
     * The legal targets a slot of [polarity] should draw from: for a [TargetPolarity.BENEFICIAL]
     * slot, our own side when it has any legal target, else anything but an opponent's, else
     * everything (a mandatory slot still needs an answer). Every other polarity keeps [legal].
     *
     * A filter rather than a tie-break because the simulation rarely separates the sides: a
     * triggered ability's target is scored with the ability still on the stack, so a shield counter
     * on our creature and on theirs evaluate the same, and the removal-oriented tie-break then
     * hands it to them.
     *
     * An [optional] slot ("up to one target …") has no "a mandatory slot still needs an answer" to
     * fall back on: it draws only from the right side — anything but an opponent's for a
     * BENEFICIAL slot, anything but ours for a HARMFUL one — and may come back empty, which leaves
     * the slot empty.
     */
    private fun polarityPool(
        state: GameState,
        legal: List<EntityId>,
        playerId: EntityId,
        polarity: TargetPolarity?,
        optional: Boolean,
        /** The slot's graveyard card comes under our control whoever owns it ([TargetSelection.takenSlots]). */
        taken: Boolean = false,
    ): List<EntityId> {
        if (optional) {
            return when (polarity) {
                TargetPolarity.BENEFICIAL -> legal.filter { TargetSelection.isOurs(state, it, playerId, taken) }
                    .ifEmpty { legal.filterNot { TargetSelection.isTheirs(state, it, playerId, taken) } }
                TargetPolarity.HARMFUL -> legal.filterNot { TargetSelection.isOurs(state, it, playerId) }
                TargetPolarity.FLEXIBLE, TargetPolarity.UNKNOWN, null -> legal
            }
        }
        if (polarity != TargetPolarity.BENEFICIAL) return legal
        return legal.filter { TargetSelection.isOurs(state, it, playerId, taken) }
            .ifEmpty { legal.filterNot { TargetSelection.isTheirs(state, it, playerId, taken) } }
            .ifEmpty { legal }
    }

    /**
     * [targetHeuristic] for a [TargetPolarity.HARMFUL] slot: the same ranking, plus a side term
     * that also separates permanents [targetHeuristic] scores alike — every noncreature permanent
     * reads 0 there, whoever controls it. The term is small enough to leave the creature ranking
     * as it was; it decides only the ties the simulation cannot break. A triggered ability's
     * target is scored with the ability still on the stack, and a "destroy target land" whose
     * victim fetches a tapped basic leaves a board of tapped lands unchanged either way: Sandworm
     * (2026-10-31 server review, game a28f7a90 turn 11) took the first legal land — the AI's own
     * Plains.
     */
    private fun harmfulTargetHeuristic(state: GameState, targetId: EntityId, playerId: EntityId): Double {
        val side = when {
            TargetSelection.isTheirs(state, targetId, playerId) -> 1.0
            TargetSelection.isOurs(state, targetId, playerId) -> -1.0
            else -> 0.0
        }
        return targetHeuristic(state, targetId, playerId) + side * (1.0 + graveyardCardWorth(state, targetId, playerId))
    }

    /**
     * What a card in a graveyard is worth to its owner: what it would be back in play
     * ([TargetSelection.rank]), and more than any of those if it works from where it is
     * (flashback, Ichorid). 0 for anything not in a graveyard.
     */
    private fun graveyardCardWorth(state: GameState, id: EntityId, playerId: EntityId): Double {
        if (state.logicalZone(id)?.zoneType != Zone.GRAVEYARD) return 0.0
        val definition = state.getEntity(id)?.get<CardComponent>()?.let { intents.definition(it.name) }
        val works = definition?.let(GraveyardSynergy::worksFromGraveyard) == true &&
            !state.projectedState.hasLostAbilitiesInGraveyard(id)
        return -TargetSelection.rank(state, id, playerId, intents) + if (works) WORKS_FROM_GRAVEYARD else 0.0
    }

    /**
     * [targetHeuristic]'s mirror for a [TargetPolarity.BENEFICIAL] slot: our side first, our most
     * valuable creature ahead of a lesser one, an opponent's permanent last. A [taken] slot's
     * graveyard card is ours whoever owns it ([TargetSelection.takenSlots]).
     */
    private fun beneficialTargetHeuristic(state: GameState, targetId: EntityId, playerId: EntityId, taken: Boolean = false): Double {
        val side = when {
            TargetSelection.isOurs(state, targetId, playerId, taken) -> 10.0
            TargetSelection.isTheirs(state, targetId, playerId, taken) -> -10.0
            else -> 0.0
        }
        val projected = state.projectedState
        val value = if (projected.isCreature(targetId)) {
            (projected.getPower(targetId) ?: 0) + (projected.getToughness(targetId) ?: 0).toDouble()
        } else if (targetId !in state.getBattlefield() && state.getEntity(targetId)?.get<CardComponent>() != null) {
            // A recursion's graveyard card has no board presence; it is worth what it would be
            // once it lands (TargetSelection.rank's off-battlefield reading, sign flipped back).
            -TargetSelection.rank(state, targetId, playerId, intents)
        } else {
            0.0
        }
        return side + if (side < 0) -value else value
    }

    /** Heuristic for pre-ranking targets before simulation. Higher = better target. */
    private fun targetHeuristic(state: GameState, targetId: EntityId, playerId: EntityId): Double {
        val projected = state.projectedState
        val controller = projected.getController(targetId)

        if (projected.isCreature(targetId)) {
            val power = projected.getPower(targetId) ?: 0
            val toughness = projected.getToughness(targetId) ?: 0
            val value = power + toughness.toDouble()
            // Opponent's creatures are better targets for removal
            return if (controller != playerId) value + 5.0 else -value
        }

        // Players — prefer an opponent (any of them; CR 810 teammates are not opponents)
        if (state.isOpponentTo(targetId, playerId)) return 3.0

        return 0.0
    }

    // ── Card selection ───────────────────────────────────────────────────

    /** Positive for a useful untap, negative for one we give away. An unchanged permanent costs nothing. */
    private fun untapValue(state: GameState, id: EntityId, playerId: EntityId, mayTapInstead: Boolean): Double {
        val entity = state.getEntity(id) ?: return 0.0
        val projected = state.projectedState
        val tapped = entity.has<TappedComponent>()
        if (tapped && projected.hasKeyword(id, AbilityFlag.CANT_BECOME_UNTAPPED)) return 0.0
        val opponent = TargetSelection.isTheirs(state, id, playerId)
        val card = entity.get<CardComponent>() ?: return 0.0
        val value = BoardPresence.permanentValue(state, projected, id, card, intents).coerceAtLeast(0.1)
        return when {
            tapped && TargetSelection.isOurs(state, id, playerId) -> value
            mayTapInstead && !tapped && opponent -> value
            !mayTapInstead && tapped && opponent -> -value
            else -> 0.0
        }
    }

    private fun respondSelectCards(
        state: GameState,
        offered: SelectCardsDecision,
        playerId: EntityId
    ): DecisionResponse {
        // A pick that must stay inside one selection group (reveal cards that share a color) is
        // answered over that group alone, so every ranking below stays legal.
        val decision = offered.narrowedToSelectionGroup()
        if (decision.minDistinctCardTypes != null) {
            return CardsSelectedResponse(decision.id, decision.cardTypePayment())
        }
        if (decision.minTotalPower != null) {
            val projected = state.projectedState
            val selected = decision.powerPayment { projected.getPower(it) ?: 0 }
            val payment = CardsSelectedResponse(decision.id, selected)
            if (selected.isEmpty() || decision.minSelections > 0) return payment
            val decline = CardsSelectedResponse(decision.id, emptyList())
            val payScore = evaluateChoice(state, simulator.simulateDecision(state, payment), playerId)
            val declineScore = evaluateChoice(state, simulator.simulateDecision(state, decline), playerId)
            return if (payScore > declineScore) payment else decline
        }
        if (decision.selectionLimits != null) {
            val allocation = CounterAllocation.fullPayment(decision)
            val decline = CardsSelectedResponse(decision.id, emptyList())
            if (allocation == null) return decline
            val payment = CardsSelectedResponse(decision.id, allocation)
            if (decision.minSelections > 0) return payment
            val payScore = evaluateChoice(state, simulator.simulateDecision(state, payment), playerId)
            val declineScore = evaluateChoice(state, simulator.simulateDecision(state, decline), playerId)
            return if (payScore >= declineScore) payment else decline
        }

        val options = decision.options
        val min = decision.minSelections
        val max = decision.maxSelections

        if (min == options.size) {
            return CardsSelectedResponse(decision.id, options)
        }

        val untapChoice = (state.peekContinuation() as? Suspension)?.takeIf {
            it.question.id == decision.id
        }?.answer as? UntapChoiceContinuation
        if (untapChoice != null) {
            // Start with a legal keep set, then release valuable permanents while every cap holds.
            // The displayed minimum is only a lower bound when restrictions overlap or are disjoint.
            // A "may choose not to untap" permanent stays tapped only while an effect of its own
            // rides on it (KeepTappedChoice); with no cap at all, everything else untaps. The
            // generic "choose up to N" ranking below kept Lwaxana Troi tapped with nothing chosen.
            val keep = options.toMutableSet()
            val ranked = rankCardsContextual(state, options, playerId, wantToKeep = true, legacyOnly = true)
            for (id in ranked) {
                if (KeepTappedChoice.worthKeepingTapped(state, id, playerId)) continue
                keep.remove(id)
                if (untapChoice.untapLimits.any { limit ->
                        limit.matchingPermanents.count { it !in keep } > limit.max
                    }) keep.add(id)
            }
            return CardsSelectedResponse(decision.id, options.filter { it in keep })
        }

        // "While you're searching your library, you may cast this card from your library" (Panglacial
        // Wurm): the engine only offers what we can pay for, and the card costs none of our hand, so
        // cast the biggest one. Not judged by simulation: the search picks up where it left off with
        // the spell still on the stack, so the leaf shows the mana gone and no creature for it.
        // Deciding for an opponent whose search we control (Opposition Agent), leave it uncast.
        ((state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? CastWhileSearchingContinuation)?.let { offer ->
            if (offer.searcher != playerId) return CardsSelectedResponse(decision.id, emptyList())
            return CardsSelectedResponse(decision.id, options.sortedByDescending { manaValueOf(state, it) }.take(max))
        }

        // A redirect ("change the target of target spell"): the new target — or, with the new
        // target fixed, the target to change — is read off what the redirected object does to
        // that slot. The generic "keep the best" ranking below sent an opponent's Shock onto our
        // own best creature.
        ((state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? ChangeSpellTargetContinuation)?.let { redirect ->
            spellRedirect.choose(state, decision, playerId, redirect)?.let { return CardsSelectedResponse(decision.id, it) }
        }
        ((state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? ContestedRetargetContinuation)?.let { return respondOptionalRetarget(state, decision, playerId, it) }

        val sourceChoice = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }?.answer
        if (sourceChoice is OpeningHandDecisionContinuation) return respondOpeningHand(state, decision, playerId)
        if (min == 0 && max == 1 && isImmediateCastOrCopy(state, sourceChoice, options)) {
            // A spell must be payable now, and a copy can be worse than entering unchanged.
            // Decline wins ties, including a cast that failed and left its card in exile.
            val candidates = if (options.size <= PICK_SIMULATION_CAP) options else
                rankCardsContextual(state, options, playerId, wantToKeep = true).take(PICK_SIMULATION_CAP)
            val picks = listOf(emptyList<EntityId>()) + candidates.map { listOf(it) }
            return picks.map { CardsSelectedResponse(decision.id, it) }
                .maxBy { evaluateChoice(state, simulator.simulateDecision(state, it), playerId) }
        }
        if (min == max && sourceChoice is SelectFromCollectionContinuation && sourceChoice.restrictions.isEmpty()) {
            val program = state.continuationStack.lastOrNull { it is EffectProgram } as? EffectProgram
            val leaves = program?.let { EffectWalker.leaves(it.root) }.orEmpty()
            if (min == 1 && EffectWalker.linkedExileSelection(leaves)?.storeSelected == sourceChoice.storeSelected &&
                options.all { state.projectedState.getController(it) == playerId }
            ) {
                // A tapped basic costs less to lose for the turn than an untapped land.
                val cheapest = SelectionCostPayment.CandidateOrder(state, playerId, intents).permanents(options)
                return CardsSelectedResponse(decision.id, cheapest.take(1))
            }
            // "Choose a creature you control … that opponent gains control of that creature" (Risky Move).
            if (program != null && EffectWalker.givesPickAway(program.root, sourceChoice.storeSelected) &&
                options.all { state.projectedState.getController(it) == playerId }
            ) {
                val cheapest = SelectionCostPayment.CandidateOrder(state, playerId, intents).permanents(options)
                return CardsSelectedResponse(decision.id, cheapest.take(min))
            }
            val pick = EffectWalker.untapSelection(leaves)
            if (pick?.storeSelected == sourceChoice.storeSelected) {
                // Fill excess mandatory picks with already untapped permanents before helping an opponent.
                val ranked = options.map { it to untapValue(state, it, playerId, mayTapInstead = false) }
                    .sortedByDescending { it.second }
                return CardsSelectedResponse(decision.id, ranked.take(min).map { it.first })
            }
        }
        if (min == 0 && max == options.size && sourceChoice is SelectFromCollectionContinuation) {
            // The player loop collects everyone's picks before the outer program exiles them.
            val frames = state.continuationStack
            val loop = frames.getOrNull(frames.lastIndex - 2) as? ForEachContinuation
            val outer = frames.getOrNull(frames.lastIndex - 3) as? EffectProgram
            if (loop != null && outer != null && sourceChoice.storeSelected in loop.effect.collectCollections &&
                EffectWalker.exileBeforeGraveyardLoss(outer.root)?.storeSelected == sourceChoice.storeSelected
            ) {
                // Leaving the cards in the graveyard can be lethal. Keep them if exiling buys nothing.
                val keep = CardsSelectedResponse(decision.id, emptyList())
                val exile = CardsSelectedResponse(decision.id, options)
                return listOf(keep, exile).maxBy { evaluateChoice(state, simulator.simulateDecision(state, it), playerId) }
            }
        }
        // "A source of your choice" for a damage shield: the threat it is raised against, not the
        // card worth keeping most — the generic ranking named one of our own creatures.
        if (DamageSourceChoice.isSourceChoice(sourceChoice)) {
            DamageSourceChoice.choose(state, decision, playerId)?.let { return CardsSelectedResponse(decision.id, it) }
        }

        // Proliferate: each recipient is its own yes/no. The generic branches below answer an
        // "any number of" selection all-or-nothing, which proliferated the opponent's +1/+1 and
        // loyalty counters along with ours.
        if ((state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
                ?.answer is ProliferateContinuation
        ) {
            return CardsSelectedResponse(decision.id, proliferateRecipients(state, decision, playerId))
        }

        // "Then it blocks an attacking creature of your choice" (Balduvian Warlord, False Orders): the
        // attacker is ours as often as theirs, and which fight is best is the combat's to say. The
        // "keep the best" ranking below read our attackers as cards in hand and fed it our mana Elf.
        if (max == 1 && choosesAttackerToBlock(state, decision)) {
            val none = if (min == 0) listOf(emptyList<EntityId>()) else emptyList()
            // The biggest attackers are the fights worth looking at when there are too many to simulate.
            val biggest = options.sortedByDescending { state.projectedState.getPower(it) ?: 0 }.take(PICK_SIMULATION_CAP)
            return (none + biggest.map { listOf(it) })
                .map { CardsSelectedResponse(decision.id, it) }
                .maxBy { evaluateChoice(state, simulator.simulateDecision(state, it), playerId) }
        }

        // "As you cascade, you may put a land card from among the exiled cards onto the battlefield"
        // (Averna, the Chaos Bloom): a free extra land, and whatever isn't picked goes to the bottom
        // of the library anyway — always take the best one. The generic "choose up to N" below
        // declined a lone option under profiles that don't count selections by value.
        if ((state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
                ?.answer is CascadePutOntoBattlefieldContinuation
        ) {
            val ranked = rankCardsContextual(state, options, playerId, wantToKeep = true)
            return CardsSelectedResponse(decision.id, ranked.take(max.coerceAtLeast(min)))
        }

        // "Reveal X cards from your hand" as an activation cost: the cards stay in hand, so X is as big
        // as serves us. Usually that is all of them (Martyr of Sands' life), but Martyr of Ashes' X
        // damage hits our creatures too, so a smaller X that simulates better is taken.
        if (RevealForX.isAsked(state, decision)) {
            return (options.size downTo 0).map { x -> CardsSelectedResponse(decision.id, options.take(x)) }
                .maxBy { evaluateChoice(state, simulator.simulateDecision(state, it), playerId) }
        }

        // A `minTotalManaValue` floor (collect evidence N, CR 701.59a) is a *sum* gate, so none of
        // the count-based branches below can satisfy it — taking `min` cheap cards submits an
        // illegal selection the validator rejects, and taking zero silently declines an optional
        // one (a ward cost) every time. Pay it with the fewest cards, highest mana values first,
        // which is the same choice `CollectEvidenceResolver.autoSelect` makes; submit nothing when
        // the pool can't reach the floor, which CR 701.59b makes the only legal answer anyway.
        decision.minTotalManaValue?.let { floor ->
            val byValueDesc = options.sortedByDescending { manaValueOf(state, it) }
            val payment = mutableListOf<EntityId>()
            var total = 0
            for (cardId in byValueDesc) {
                if (total >= floor || payment.size >= max) break
                payment.add(cardId)
                total += manaValueOf(state, cardId)
            }
            return CardsSelectedResponse(decision.id, if (total >= floor) payment else emptyList())
        }

        // Keep the stronger creature untapped for the opponent's turn.
        if (sourceChoice is CombatTapSelectionContinuation) {
            val cheapest = options.minBy { CombatMath.creatureValue(state, state.projectedState, it) }
            return CardsSelectedResponse(decision.id, listOf(cheapest))
        }

        // An attack paid with permanents ("can't attack unless you sacrifice two Islands" /
        // "return an enchantment you control to its owner's hand"): the attack is already
        // declared, so pay as cheaply as possible. A sacrifice loses the permanent, so give up the
        // ones worth least on the board; a bounce keeps the card and costs only the mana to recast
        // it, so return the cheapest first. The bounce prompt used to fall through to "pick best"
        // and return the enchantment the AI most wanted to keep.
        ((state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? AttackPermanentCostSelectionContinuation)?.let { attackCost ->
            val projected = state.projectedState
            fun boardValue(id: EntityId): Double {
                val card = state.getEntity(id)?.get<CardComponent>() ?: return 0.0
                return BoardPresence.permanentValue(state, projected, id, card, intents)
            }
            val ranked = when (attackCost.action) {
                com.wingedsheep.sdk.scripting.AttackPermanentCostAction.SACRIFICE -> options.sortedBy(::boardValue)
                com.wingedsheep.sdk.scripting.AttackPermanentCostAction.RETURN_TO_HAND ->
                    options.sortedWith(compareBy<EntityId>({ manaValueOf(state, it) }, ::boardValue))
            }
            return CardsSelectedResponse(decision.id, ranked.take(min))
        }

        // Permanents that pay for a spell an effect casts ("return X creatures you control to their
        // owner's hand", "blight 2"): the cost is owed, so it takes the ones worth least. The "pick
        // best" ranking below gave up our best creature.
        val spellCost = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? CastSpellAdditionalCostContinuation
        if (spellCost != null && min > 0 && min == max && options.all { it in state.getBattlefield() }) {
            return CardsSelectedResponse(decision.id, SelectionCostPayment.CandidateOrder(state, playerId, intents).permanents(options).take(min))
        }

        // "Sacrifice it unless you [cost]" / "you may [cost]" answered with cards: all of the cost or none
        // of it. The prompt-word routing below offered one card for "sacrifice two lands" (Cosmic
        // Larva), which the engine reads as declining.
        // Showing a card is the same question, its price what the opponent learns: "you may reveal a Goblin card from your hand.
        // If you don't, this land enters tapped" (Auntie's Hovel), "you may behold a Dragon. If you do, …"
        // (Dragon's Disciple). The prompt names no word the routing below knows, and a lone card to
        // show was declined under profiles that don't count selections by value.
        val payment = sourceChoice
        // "Exile seven cards from your graveyard" (False Memories), "exile a black creature card … if you
        // do, return this card" (Ichorid): cards given up, so the ones we can best spare go.
        if (min == max && exilesPickAsAPrice(state, decision, playerId)) {
            // An X read off the exiled card wants the greatest mana value (Cemetery Desecrator's -X/-X).
            val readsManaValue = usesOfPickLater(state).isNotEmpty()
            val spare = options.sortedWith(
                compareByDescending<EntityId> { if (readsManaValue) manaValueOf(state, it) else 0 }
                    .thenBy { graveyardCardWorth(state, it, playerId) }
            )
            return CardsSelectedResponse(decision.id, spare.take(min))
        }
        // Return good future draws, but keep cards whose abilities work from the graveyard when possible.
        if (payment is ActivateAbilityPutOnLibraryContinuation &&
            options.all { state.logicalZone(it)?.zoneType == Zone.GRAVEYARD }
        ) {
            val ranked = rankCardsContextual(state, options, playerId, wantToKeep = true)
            val spare = SelectionCostPayment.CandidateOrder(state, playerId, intents).exileFromGraveyard(ranked, max)
            return CardsSelectedResponse(decision.id, spare)
        }
        if (min == 0 && payment is PayOrSufferContinuation && payment.costType == PayOrSufferCostType.EXILE &&
            payment.zone == Zone.GRAVEYARD
        ) {
            val spare = SelectionCostPayment.CandidateOrder(state, playerId, intents).exileFromGraveyard(options, max)
            return payOrDecline(state, decision, playerId, spendable = spare)
        }
        if (min == 0 && (payment is CostPaymentContinuation || payment is PayOrSufferContinuation ||
                payment is MayRevealCardFromHandContinuation)
        ) {
            return payOrDecline(state, decision, playerId)
        }
        // Beholding a permanent shows the opponent nothing new, so a card in hand is shown only
        // when no permanent will do.
        if (min == 0 && payment is BeholdContinuation) {
            val permanents = options.filterNot { it in payment.handOptionIds }
            return payOrDecline(state, decision, playerId, spendable = permanents.ifEmpty { options })
        }

        // Context-aware ranking
        val prompt = decision.prompt.lowercase()
        // A library search says so on the decision; its prompt and label name the filter and the
        // destination ("… to put into your graveyard"), so the word-matching below must not read it.
        val isSearch = decision.librarySearch
        val isDiscard = !isSearch && prompt.contains("discard")
        val isSacrifice = !isSearch && prompt.contains("sacrifice")
        val isScryBottom = !isSearch && decision.selectedLabel?.lowercase()?.contains("bottom") == true
        val isSurveilGraveyard = !isSearch && decision.selectedLabel?.lowercase()?.contains("graveyard") == true
        val isChooseToKeep = prompt.contains("put") && prompt.contains("hand")

        if (selectionCountsByValue && !isDiscard && (isScryBottom || isSurveilGraveyard) &&
            decision.conditionalMinimums.isEmpty()
        ) {
            return CardsSelectedResponse(decision.id, cardsBelowKeepThreshold(state, decision, playerId))
        }

        if (selectionSeesWhoseCards && !isSearch && castabilityAwareCardSelection) {
            selectionByFate(state, decision, playerId)?.let { return it }
        }

        if (!isSearch && !isDiscard && !isSacrifice) {
            opponentPermanentPick(state, decision, playerId)?.let { return it }
        }

        return when {
            isDiscard || isScryBottom -> {
                // Pick cards we want LEAST (to discard / put on bottom)
                val ranked = rankCardsContextual(state, options, playerId, wantToKeep = false, drawnLater = isScryBottom)
                CardsSelectedResponse(decision.id, minimumLegalSelection(decision, ranked))
            }
            isSacrifice -> {
                // Sacrifice least valuable permanents
                val ranked = options.sortedBy { entityId ->
                    val card = state.getEntity(entityId)?.get<CardComponent>() ?: return@sortedBy 0.0
                    BoardPresence.permanentValue(state, state.projectedState, entityId, card, intents)
                }
                val pick = CardsSelectedResponse(decision.id, ranked.take(min.coerceAtLeast(1).coerceAtMost(max)))
                if (min > 0) return pick
                // An optional sacrifice ("you may sacrifice …. If you do, …") asked as one pick:
                // weigh paying with the cheapest permanent against declining, as the yes/no did.
                val decline = CardsSelectedResponse(decision.id, emptyList())
                val pickScore = evaluateChoice(state,simulator.simulateDecision(state, pick), playerId)
                val declineScore = evaluateChoice(state,simulator.simulateDecision(state, decline), playerId)
                if (pickScore >= declineScore) pick else decline
            }
            isChooseToKeep -> {
                // Keep best cards
                val ranked = distinctPicks(state, decision, rankCardsContextual(state, options, playerId, wantToKeep = true))
                CardsSelectedResponse(decision.id, ranked.take(max.coerceAtMost(options.size)))
            }
            max > 0 && max < options.size -> {
                // Generic "select up to N" — pick best
                val ranked = distinctPicks(state, decision, rankCardsContextual(state, options, playerId, wantToKeep = true))
                if (isSearch && max == 1 && ranked.size >= 2 && sourceChoice is SelectFromCollectionContinuation &&
                    sourceChoice.storeRemainder != null && sourceChoice.restrictions.isEmpty()
                ) {
                    return firstSearchPick(state, decision, ranked[0], ranked[1])
                }
                CardsSelectedResponse(decision.id, ranked.take(max))
            }
            selectionCountsByValue && (isSearch || decision.selectedLabel == null) && max > 0 -> {
                // A library search is a gain (a Landscape's [Plains]), as is any other unlabelled
                // "choose up to N". The branch above already takes N when the options outnumber
                // it; taking `min` (zero) here declined every search with ≤ N candidates.
                val ranked = distinctPicks(state, decision, rankCardsContextual(state, options, playerId, wantToKeep = true))
                CardsSelectedResponse(decision.id, ranked.take(max.coerceAtMost(options.size)))
            }
            else -> {
                val ranked = rankCardsContextual(state, options, playerId, wantToKeep = true)
                CardsSelectedResponse(decision.id, ranked.take(min.coerceAtLeast(0)))
            }
        }
    }

    private fun isImmediateCastOrCopy(
        state: GameState, choice: AnswerContinuation?, options: List<EntityId>,
    ): Boolean = when (choice) {
        is CloneEntersContinuation, is CloneEntersOnBattlefieldContinuation ->
            options.all { state.logicalZone(it)?.zoneType == Zone.GRAVEYARD }
        is SelectFromCollectionContinuation -> choice.spellFaces != null &&
            (state.continuationStack.lastOrNull { it is EffectProgram } as? EffectProgram)?.let { program ->
                EffectWalker.leaves(program.root).any {
                    it is CastFromCollectionWithoutPayingCostEffect && it.from == choice.storeSelected &&
                        it.payManaCost && it.caster == Chooser.Controller
                }
            } == true
        else -> false
    }

    /**
     * Whether [decision] picks cards out of [playerId]'s own graveyard that are exiled and never looked
     * at again: every step of the effects still resolving gathers, picks, exiles exactly this pick, or
     * moves the source itself. A step that could use the exiled card — a copy, a cast, an amount read off
     * it, a pile the source keeps — makes the best card the right pick, and this false. So does a "when you
     * do" or "if you do" waiting for these steps that names the pick for more than its mana value.
     */
    private fun exilesPickAsAPrice(state: GameState, decision: SelectCardsDecision, playerId: EntityId): Boolean {
        val pick = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? SelectFromCollectionContinuation ?: return false
        val graveyard = state.getGraveyard(playerId).toSet()
        if (decision.options.isEmpty() || decision.options.any { it !in graveyard }) return false
        if (usesOfPickLater(state).any { it != STORED_MANA_VALUE }) return false
        val leaves = state.continuationStack.filterIsInstance<EffectProgram>().flatMap { EffectWalker.payoffLeaves(it.root) }
        val exiles = leaves.filterIsInstance<MoveCollectionEffect>()
        return exiles.isNotEmpty() && exiles.all {
            it.from == pick.storeSelected && !it.linkToSource && (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
        } && leaves.all {
            it is GatherCardsEffect || it is SelectFromCollectionEffect || it is MoveCollectionEffect ||
                (it is MoveToZoneEffect && it.target == EffectTarget.Self)
        }
    }

    /**
     * What a "when you do" or "if you do" still waiting for the pending card choice reads the chosen cards
     * for: the serial name of each node naming them, a target, a set of cards or [STORED_MANA_VALUE].
     */
    private fun usesOfPickLater(state: GameState): Set<String> {
        val chosen = ((state.peekContinuation() as? Suspension)?.answer as? SelectFromCollectionContinuation)?.storeSelected
            ?: return emptySet()
        val uses = mutableSetOf<String>()
        fun visit(element: JsonElement, node: String) {
            when (element) {
                is JsonPrimitive -> if (element.isString && element.content == chosen) uses += node
                is JsonArray -> element.forEach { visit(it, node) }
                is JsonObject -> {
                    val type = (element["type"] as? JsonPrimitive)?.content ?: node
                    element.values.forEach { visit(it, type) }
                }
            }
        }
        for (frame in state.continuationStack) {
            val waiting = when (frame) {
                is ReflexiveTriggerTargetContinuation -> listOf(frame.reflexiveEffect)
                is GatedActionContinuation -> listOfNotNull(frame.then, frame.otherwise)
                else -> emptyList()
            }
            waiting.forEach { visit(CardSerialization.json.encodeToJsonElement(Effect.serializer(), it), "") }
        }
        return uses
    }

    /** Reserve a dual land when picking it first would leave the next pick empty. */
    private fun firstSearchPick(
        state: GameState, decision: SelectCardsDecision, best: EntityId, alternative: EntityId,
    ): CardsSelectedResponse {
        fun next(pick: CardsSelectedResponse): List<EntityId>? {
            val followUp = simulator.nextDecisionAfter(state, pick) as? SelectCardsDecision ?: return null
            return followUp.options.takeIf {
                followUp.librarySearch && followUp.playerId == decision.playerId &&
                    followUp.context.sourceId == decision.context.sourceId
            }
        }
        val preferred = CardsSelectedResponse(decision.id, listOf(best))
        if (next(preferred)?.isEmpty() != true) return preferred
        val other = CardsSelectedResponse(decision.id, listOf(alternative))
        return if (best in next(other).orEmpty()) other else preferred
    }

    /**
     * A resolution-time cost paid with cards ([CostPaymentContinuation], [PayOrSufferContinuation]), or a
     * card to show ([MayRevealCardFromHandContinuation], [BeholdContinuation]): the full count of the ones
     * we can best spare among [spendable], or nothing, whichever leaves the better board.
     */
    private fun payOrDecline(
        state: GameState,
        decision: SelectCardsDecision,
        playerId: EntityId,
        spendable: List<EntityId> = decision.options,
    ): DecisionResponse {
        val decline = CardsSelectedResponse(decision.id, emptyList())
        if (spendable.size < decision.maxSelections) return decline
        val battlefield = state.getBattlefield().toSet()
        val ranked = if (spendable.all { it in battlefield }) {
            spendable.sortedBy { id ->
                val card = state.getEntity(id)?.get<CardComponent>() ?: return@sortedBy 0.0
                BoardPresence.permanentValue(state, state.projectedState, id, card, intents)
            }
        } else {
            rankCardsContextual(state, spendable, playerId, wantToKeep = false)
        }
        val payment = CardsSelectedResponse(decision.id, ranked.take(decision.maxSelections))
        val payScore = evaluateChoice(state, simulator.simulateDecision(state, payment), playerId)
        val declineScore = evaluateChoice(state, simulator.simulateDecision(state, decline), playerId)
        return if (payScore >= declineScore) payment else decline
    }

    /**
     * The proliferate recipients worth another counter of each kind for [playerId]: every option
     * whose one-recipient simulation scores above choosing none. Where the evaluation can't tell
     * (a charge counter, a counter it doesn't price) the counters' own polarity decides — ours
     * when every kind on it reads as good or unread, an opponent's (or an opponent) only when
     * every kind reads as harmful (-1/-1, stun, poison).
     */
    private fun proliferateRecipients(
        state: GameState,
        decision: SelectCardsDecision,
        playerId: EntityId,
    ): List<EntityId> {
        val projected = state.projectedState
        val noneScore = evaluateChoice(
            state, simulator.simulateDecision(state, CardsSelectedResponse(decision.id, emptyList())), playerId,
        )
        return decision.options.filter { id ->
            val score = evaluateChoice(
                state, simulator.simulateDecision(state, CardsSelectedResponse(decision.id, listOf(id))), playerId,
            )
            when {
                score > noneScore + PROLIFERATE_EPSILON -> true
                score < noneScore - PROLIFERATE_EPSILON -> false
                else -> {
                    val kinds = state.getEntity(id)?.get<CountersComponent>()?.counters
                        ?.filterValues { it > 0 }?.keys.orEmpty()
                    val polarities = kinds.map(TargetPolarityAnalyzer::counterPolarity)
                    val holder = if (id in state.turnOrder) id else projected.getController(id)
                    if (holder == playerId) polarities.none { it == TargetPolarity.HARMFUL }
                    else holder != null && state.isOpponentTo(holder, playerId) &&
                        polarities.isNotEmpty() && polarities.all { it == TargetPolarity.HARMFUL }
                }
            }
        }
    }

    /** Who a card selection moves a card for, and whether that player gains or loses it. */
    private data class SelectionFate(val player: EntityId, val gains: Boolean)

    /** Re-entrancy guard: the probe's own simulation answers nested selections the old way. */
    private var probingSelectionFate = false

    /**
     * What choosing a card in [decision] does, read off a simulation of choosing one: a card that
     * leaves a hand for a graveyard, exile or a library is its owner's loss (a discard, Null
     * Summoner's exile); a card that arrives in a hand, or on the battlefield, is a gain for its
     * new holder (Seismic Sense's "put it into your hand"). Null when the options are permanents,
     * span several owners, or the probe moves nothing before the next decision — the prompt-word
     * routing answers those.
     *
     * The prompt cannot carry this: Tinybones' "each opponent discards a card" once asked "Choose 1
     * card", and the generic branch then *kept* the best card, i.e. discarded it.
     */
    private fun selectionFate(state: GameState, decision: SelectCardsDecision): SelectionFate? {
        if (probingSelectionFate || decision.maxSelections <= 0) return null
        val options = decision.options
        if (options.isEmpty()) return null
        val owners = options.map { id ->
            val entity = state.getEntity(id)
            entity?.get<OwnerComponent>()?.playerId ?: entity?.get<CardComponent>()?.ownerId
        }
        val owner = owners.first() ?: return null
        if (owners.any { it != owner }) return null
        val battlefield = state.getBattlefield().toSet()
        if (options.any { it in battlefield }) return null

        val probe = options.take(decision.minSelections.coerceAtLeast(1).coerceAtMost(decision.maxSelections))
        val result = try {
            probingSelectionFate = true
            simulator.simulateDecision(state, CardsSelectedResponse(decision.id, probe))
        } finally {
            probingSelectionFate = false
        }
        if (result is SimulationResult.Illegal) return null
        val move = result.events.filterIsInstance<ZoneChangeEvent>().firstOrNull { it.entityId == probe.first() }
            ?: return null
        return when {
            move.fromZone == Zone.HAND && move.toZone in LOSS_ZONES -> SelectionFate(move.ownerId, gains = false)
            move.toZone == Zone.HAND && move.fromZone != Zone.HAND -> SelectionFate(move.ownerId, gains = true)
            move.toZone == Zone.BATTLEFIELD -> SelectionFate(
                result.state.projectedState.getController(move.entityId) ?: move.ownerId, gains = true,
            )
            else -> null
        }
    }

    /**
     * [AiProfile.selectionSeesWhoseCards]: answer a card choice by [selectionFate] — the card
     * valued from the point of view of the player it moves for. Null leaves the choice to the
     * prompt-word routing.
     */
    private fun selectionByFate(state: GameState, decision: SelectCardsDecision, playerId: EntityId): CardsSelectedResponse? {
        val fate = selectionFate(state, decision) ?: return null
        val options = decision.options
        val ours = fate.player == playerId
        if (!ours && !state.isOpponentTo(fate.player, playerId)) return null
        val holder = CardSelectionValue.of(state, fate.player, intents, denial = !ours && !fate.gains)
        val scored = options.map { it to holder.score(it) }
        val best = scored.sortedByDescending { it.second }.map { it.first }
        val worst = scored.sortedBy { it.second }.map { it.first }
        val selected = when {
            // Our discard / exile: the cards we can best spare, as few as the decision allows.
            ours && !fate.gains -> minimumLegalSelection(decision, worst)
            // Cards coming to us: the best of them, as many as we may take.
            ours -> distinctPicks(state, decision, best).take(decision.maxSelections)
            // An opponent loses what we pick: what they would most want to keep, as many as allowed.
            !fate.gains -> distinctPicks(state, decision, best).take(decision.maxSelections)
            // An opponent gets what we pick: the least useful to them, as few as allowed.
            else -> worst.take(decision.minSelections.coerceAtMost(decision.maxSelections))
        }
        return CardsSelectedResponse(decision.id, selected)
    }

    /**
     * One of an opponent's permanents chosen on resolution — "you may exile one of those creatures"
     * (Godsend, among the creatures its equipped creature was paired with in combat). What the pick
     * does to the board is the whole question, and the card-in-hand ranking the generic branches
     * use can't answer it: it took the cheaper blocker, and a lone option under "up to one" was
     * declined outright. Each pick (and, when optional, picking none) is simulated and the best
     * board wins, so an exile takes the biggest threat and a pick that would help the opponent is
     * left alone.
     *
     * Only single picks among at most [PICK_SIMULATION_CAP] permanents, every one controlled
     * by an opponent; anything else stays with the routing below.
     */
    private fun opponentPermanentPick(state: GameState, decision: SelectCardsDecision, playerId: EntityId): CardsSelectedResponse? {
        val options = decision.options
        if (decision.maxSelections != 1 || decision.minSelections > 1 || options.isEmpty() ||
            options.size > PICK_SIMULATION_CAP
        ) return null
        val projected = state.projectedState
        val battlefield = state.getBattlefield().toSet()
        if (options.any { id ->
                id !in battlefield || projected.getController(id)?.let { state.isOpponentTo(it, playerId) } != true
            }
        ) return null
        val picks = options.map { listOf(it) } + if (decision.minSelections == 0) listOf(emptyList()) else emptyList()
        return picks.map { CardsSelectedResponse(decision.id, it) }
            .maxByOrNull { evaluateChoice(state, simulator.simulateDecision(state, it), playerId) }
    }

    /**
     * Scry / surveil: send away exactly the looked-at cards not worth drawing — every card whose
     * [CardSelectionValue] falls below [LOOK_KEEP_THRESHOLD] (or, under [lookDigsForLand] with a
     * hand short of lands, below an average draw), widened to the decision's minimum
     * with the least valuable cards and capped at its maximum. Zero is a legal and common answer.
     */
    private fun cardsBelowKeepThreshold(
        state: GameState,
        decision: SelectCardsDecision,
        playerId: EntityId,
    ): List<EntityId> {
        val value = CardSelectionValue.of(state, playerId, intents, drawnLater = true)
        val scored = decision.options.map { it to value.score(it) }.sortedBy { it.second }
        // Short of lands, the card on top is weighed against what replaces it — a random draw,
        // with a land's chance in it — as a top-or-bottom choice is ([topOrBottomByDraw]).
        val keepLine = if (lookDigsForLand && value.landShort) {
            maxOf(LOOK_KEEP_THRESHOLD, value.averageDraw())
        } else LOOK_KEEP_THRESHOLD
        val count = scored.count { it.second < keepLine }
            .coerceIn(decision.minSelections.coerceAtMost(decision.maxSelections), decision.maxSelections)
        return scored.take(count).map { it.first }
    }

    /**
     * Mana value of a card in a non-battlefield zone — intrinsic to the card (CR 202.3), so the
     * base [CardComponent] is the correct read. Unreadable entities count 0, which keeps a
     * mana-value floor failing closed.
     */
    private fun manaValueOf(state: GameState, cardId: EntityId): Int =
        state.getEntity(cardId)?.get<CardComponent>()?.manaValue ?: 0

    /**
     * [ranked] with every card after the first of its mana value, printed power or name dropped,
     * per the decision's `onePerManaValue` / `onePerPower` / `onePerCardName` flags. The server
     * keeps only the first card of each value a response names, so a "keep the best N" answer
     * that named two cards sharing one (Seasons Past returning two mana-value-2 cards) gave up a
     * pick it could have spent on the next-best distinct card.
     */
    private fun distinctPicks(state: GameState, decision: SelectCardsDecision, ranked: List<EntityId>): List<EntityId> {
        val onePerName = decision.onePerCardName || selectionCountedByName(state, decision)
        if (!decision.onePerManaValue && !decision.onePerPower && !onePerName) return ranked
        val claimed = mutableSetOf<Any>()
        return ranked.filter { id ->
            val card = state.getEntity(id)?.get<CardComponent>()
            val keys = buildList {
                if (decision.onePerManaValue) add("mv" to NumericTargetEquality.value(state, id, CardNumericProperty.MANA_VALUE))
                if (decision.onePerPower) {
                    val power = NumericTargetEquality.value(state, id, CardNumericProperty.POWER) ?: return@filter false
                    add("power" to power)
                }
                if (onePerName) add("name" to card?.name)
            }
            if (keys.any { it in claimed }) false else { claimed.addAll(keys); true }
        }
    }

    /**
     * Whether a later step of the resolving program counts the cards this selection stores by
     * different names — "if you reveal three cards with different names, …" (Signal the Clans,
     * a `Compare` over [com.wingedsheep.sdk.scripting.values.DynamicAmount.DistinctNamesInCollections]).
     * Two copies of one card would switch the payoff off, so the picks are kept one per name, as
     * an `onePerCardName` restriction would keep them.
     */
    private fun selectionCountedByName(state: GameState, decision: SelectCardsDecision): Boolean {
        val select = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? SelectFromCollectionContinuation ?: return false
        // The program that owns this suspension is the topmost one below it.
        val owner = state.continuationStack.lastOrNull { it is EffectProgram } as? EffectProgram ?: return false
        return countsByName(owner.root, select.storeSelected)
    }

    /** Whether the resolving program makes a creature block the permanent this selection stores ([BecomeBlockingEffect]). */
    private fun choosesAttackerToBlock(state: GameState, decision: SelectCardsDecision): Boolean {
        val select = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? SelectFromCollectionContinuation ?: return false
        val owner = state.continuationStack.lastOrNull { it is EffectProgram } as? EffectProgram ?: return false
        val stored = EffectTarget.PipelineTarget(select.storeSelected)
        return EffectWalker.leaves(owner.root).any { it is BecomeBlockingEffect && it.attacker == stored }
    }

    private fun countsByName(effect: com.wingedsheep.sdk.scripting.effects.Effect, key: String): Boolean {
        effect.asConditional()?.let { branch ->
            val condition = branch.condition as? com.wingedsheep.sdk.scripting.conditions.Compare
            if (condition != null && listOf(condition.left, condition.right).any {
                    it is com.wingedsheep.sdk.scripting.values.DynamicAmount.DistinctNamesInCollections && key in it.collections
                }
            ) return true
            return countsByName(branch.then, key) || branch.otherwise?.let { countsByName(it, key) } == true
        }
        return effect is com.wingedsheep.sdk.scripting.effects.CompositeEffect && effect.effects.any { countsByName(it, key) }
    }

    /**
     * Which cards to begin the game with, or to reveal (CR 103.6): each one that leaves us no worse
     * off given the ones already picked. One with an "if you do" goes last, so that Gemstone
     * Caverns exiles a card from a hand the Leylines have already left.
     */
    private fun respondOpeningHand(state: GameState, decision: SelectCardsDecision, playerId: EntityId): DecisionResponse {
        fun score(picks: List<EntityId>) =
            evaluateChoice(state, simulator.simulateDecision(state, CardsSelectedResponse(decision.id, picks)), playerId)
        fun hasRider(id: EntityId) = state.getEntity(id)?.get<CardComponent>()
            ?.let { simulator.cardRegistry.getCard(it.cardDefinitionId) }?.script?.beginOnBattlefield?.then != null
        var picks = emptyList<EntityId>()
        var best = score(picks)
        for (id in decision.options.sortedBy(::hasRider)) {
            val value = score(picks + id)
            if (value >= best) {
                picks = picks + id
                best = value
            }
        }
        return CardsSelectedResponse(decision.id, picks)
    }

    /** Prefer the smallest legal selection, honoring reductions such as “discard two unless one is a creature.” */
    private fun minimumLegalSelection(
        decision: SelectCardsDecision,
        ranked: List<EntityId>,
    ): List<EntityId> {
        val ordinaryCount = decision.minSelections.coerceAtLeast(1).coerceAtMost(decision.maxSelections)
        val reduced = decision.conditionalMinimums
            .sortedBy { it.minimumSelections }
            .firstNotNullOfOrNull { condition ->
                val matches = ranked.filter { it in condition.matchingOptions }.take(condition.requiredMatches)
                if (matches.size < condition.requiredMatches) return@firstNotNullOfOrNull null
                val count = condition.minimumSelections.coerceAtLeast(matches.size)
                if (count > decision.maxSelections) return@firstNotNullOfOrNull null
                matches + ranked.filterNot(matches::contains).take(count - matches.size)
            }
        return reduced ?: ranked.take(ordinaryCount)
    }

    // ── Yes / No ─────────────────────────────────────────────────────────

    private fun respondYesNo(
        state: GameState,
        decision: YesNoDecision,
        playerId: EntityId
    ): DecisionResponse {
        val yesResult = simulator.simulateDecision(state, YesNoResponse(decision.id, true))
        val noResult = simulator.simulateDecision(state, YesNoResponse(decision.id, false))
        if (onlyYesIsLethal(yesResult, noResult, playerId)) return YesNoResponse(decision.id, true)
        val yesScore = evaluateChoice(state, yesResult, playerId)
        val noScore = evaluateChoice(state, noResult, playerId)
        if (holdUnusablePumps && yesScore >= noScore && payoffIsUnspendable(state, yesResult, noResult, yesScore, noScore, playerId)) {
            return YesNoResponse(decision.id, false)
        }
        if (yesScore == noScore && yesOnlySilencesOurCreature(state, yesResult, playerId)) {
            return YesNoResponse(decision.id, false)
        }
        if (yesScore >= noScore && yesOnlyDeclinesThePayment(state, decision)) {
            return YesNoResponse(decision.id, false)
        }
        if (castabilityAwareCardSelection) {
            returnedCardsGain(state, yesResult, noResult, playerId)?.let { gain ->
                return YesNoResponse(decision.id, yesScore + gain * RETURNED_CARD_WEIGHT > noScore)
            }
        }
        if (castabilityAwareCardSelection && yesScore < noScore && sacrificeTradesUp(state, yesResult, noResult, playerId)) {
            return YesNoResponse(decision.id, true)
        }
        return YesNoResponse(decision.id, yesScore >= noScore)
    }

    /**
     * Whether yes makes the attack already declared kill a defending side that survives it on no —
     * "whenever this creature attacks, you may … discard a card. If you do, this creature gets +2/+0"
     * (Contract Hero). The simulation stops before blocks are declared, so neither branch has dealt its
     * combat damage, and the leaf's own lethal bonus adds up all our power without letting a blocker
     * stop any attacker. At 9 life behind one 1/2 it read 12 power as lethal already and kept the card,
     * where the best block held 12 to 8 and 14 to 9 (2026-12-30 AI-vs-AI logs, game 2 turn 11). Once
     * blocks are in, the simulation carries on through the damage and the leaf sees it.
     */
    private fun onlyYesIsLethal(yesResult: SimulationResult, noResult: SimulationResult, playerId: EntityId): Boolean {
        if (yesResult !is SimulationResult.Terminal || noResult !is SimulationResult.Terminal) return false
        val killed = sidesKilledByDeclaredAttack(yesResult.state, playerId)
        return killed.isNotEmpty() && !sidesKilledByDeclaredAttack(noResult.state, playerId).containsAll(killed)
    }

    /**
     * The defending sides the attackers declared by [playerId]'s side kill through the best blocks
     * their untapped creatures can make. Empty outside the declare attackers step. A side is one
     * player, or the whole team where a team shares its turn, blocks and life.
     */
    private fun sidesKilledByDeclaredAttack(state: GameState, playerId: EntityId): Set<List<EntityId>> {
        if (state.gameOver || state.step != Step.DECLARE_ATTACKERS || !CombatDefenders.isAttackingPlayer(state, playerId)) {
            return emptySet()
        }
        val projected = state.projectedState
        return state.getBattlefield()
            .mapNotNull { id -> state.getEntity(id)?.get<AttackingComponent>()?.let { id to it.defenderId } }
            .filter { (id, defender) ->
                // Neither kind of attacker takes life: infect deals its damage to a player as poison counters.
                defender in state.turnOrder && !projected.hasKeyword(id, Keyword.INFECT) &&
                    !projected.hasKeyword(id, AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE)
            }
            .groupBy({ (_, defender) -> state.sharedTurnTeam(defender) }, { (id, _) -> id })
            .filter { (side, attackers) ->
                val blockers = side.flatMap { CombatMath.getOpponentUntappedCreatures(state, projected, it) }
                val life = LifeDifferential.expendableLife(state, side.first())
                CombatMath.isLethalAttack(state, projected, attackers, blockers, life, simulator.cardRegistry) ||
                    side.any { CombatMath.commanderDamageLethal(state, projected, attackers, it, blockers) }
            }
            .keys
    }

    /**
     * Whether yes trades one permanent of ours for a far better card back in hand — "whenever you discard
     * a card, you may sacrifice this creature. If you do, return the discarded card" (Pitchstone Wall).
     * The evaluator prices every card in hand alike and low, so it kept the Wall over a discarded Shivan
     * Dragon. The returned permanent must be castable off the lands we have and worth
     * [SACRIFICE_TRADE_FACTOR] times what we give up, as recasting it costs a turn, and the attackers
     * across the table must not be lethal without the blocker.
     */
    private fun sacrificeTradesUp(
        state: GameState,
        yesResult: SimulationResult,
        noResult: SimulationResult,
        playerId: EntityId,
    ): Boolean {
        if (yesResult is SimulationResult.Illegal || yesResult.state.gameOver) return false
        fun moved(result: SimulationResult, from: Zone, to: Zone) = result.events.filterIsInstance<ZoneChangeEvent>()
            .filter { it.ownerId == playerId && it.fromZone == from && it.toZone == to }.map { it.entityId }
        val given = moved(yesResult, Zone.BATTLEFIELD, Zone.GRAVEYARD).singleOrNull() ?: return false
        val returned = moved(yesResult, Zone.GRAVEYARD, Zone.HAND).singleOrNull() ?: return false
        if (moved(noResult, Zone.BATTLEFIELD, Zone.GRAVEYARD).isNotEmpty() || moved(noResult, Zone.GRAVEYARD, Zone.HAND).isNotEmpty()) return false
        val projected = state.projectedState
        val givenCard = state.getEntity(given)?.get<CardComponent>() ?: return false
        val card = state.getEntity(returned)?.get<CardComponent>() ?: return false
        if (CardSelectionValue.of(state, playerId, intents).turnsUntilCastable(returned, card) > 0.0) return false
        val gain = BoardPresence.spellValue(state, projected, card, playerId, intents) ?: return false
        if (gain < SACRIFICE_TRADE_FACTOR * BoardPresence.permanentValue(state, projected, given, givenCard, intents)) return false
        val attackers = state.getBattlefield().filter { isOpponentCreature(state, it, playerId) }
        return attackers.sumOf { (projected.getPower(it) ?: 0).coerceAtLeast(0) } < state.lifeTotal(playerId)
    }

    /**
     * Whether yes leaves a creature of ours assigning no combat damage this turn — "any player may
     * exile three cards from their graveyard. If a player does, this creature assigns no combat damage
     * this turn" (Carrion Wurm), asked of the Wurm's own controller. Asked only on a tie: the leaf
     * doesn't price the cards exiled, and it ties whenever an opponent is expected to stop the
     * creature anyway, so yes used to win it and shut off our own attacker. Where yes buys something
     * for the damage it gives up (Farrel's Zealot, Ophidian) it scores above no and is left alone.
     */
    private fun yesOnlySilencesOurCreature(state: GameState, yesResult: SimulationResult, playerId: EntityId): Boolean =
        newExpiringCreatureGrants(state, yesResult.state, playerId).any {
            it.effect.modification is SerializableModification.SetAssignsNoCombatDamage
        }

    /**
     * How much better the cards yes brings back are than the ones no does, on [CardSelectionValue]'s
     * scale, when the question only decides *which* of our graveyard cards return to hand: "you may
     * pay {B}. If you do, [that opponent chooses another card]" (Shrouded Lore). The evaluator counts
     * cards in hand and not how good they are, so on its own it tied the two branches with floating
     * mana and paid to swap the Angel it was getting for a one-drop, and never paid by tapping a land.
     * Null when either branch returns nothing, or they return different numbers of cards, which the
     * evaluator does see. Only graveyard cards are compared, so nothing hidden is read.
     */
    private fun returnedCardsGain(
        state: GameState,
        yesResult: SimulationResult,
        noResult: SimulationResult,
        playerId: EntityId,
    ): Double? {
        fun returned(result: SimulationResult): Set<EntityId> =
            result.events.filterIsInstance<ZoneChangeEvent>()
                .filter { it.ownerId == playerId && it.fromZone == Zone.GRAVEYARD && it.toZone == Zone.HAND }
                .mapTo(HashSet()) { it.entityId }
        val withYes = returned(yesResult)
        val withNo = returned(noResult)
        if (withYes.isEmpty() || withYes.size != withNo.size) return null
        val value = CardSelectionValue.of(state, playerId, intents)
        return withYes.sumOf(value::score) - withNo.sumOf(value::score)
    }

    /**
     * Whether yes opens an optional mana payment that [respondManaSelection] would decline — the
     * "Pay {1}?" half of the same rule. The engine offers yes whenever the cost is payable at all,
     * counting sources this AI never picks on an optional payment (Gene Pollinator's "tap an
     * untapped permanent you control"). The yes then reaches a source prompt with no auto-pay
     * solution and an empty selection follows: a no in two steps. The simulated branches tie
     * (nothing was paid on either), and a tie goes to yes, so the decline has to be read off the
     * prompt itself.
     *
     * 2026-10-31 AI-vs-humans review, game eee158b2 T13/T17: Wooden Sphere's "Pay {1}?" answered
     * yes with only Pollinator untapped, then an empty payment, on every green spell.
     */
    private fun yesOnlyDeclinesThePayment(state: GameState, decision: YesNoDecision): Boolean {
        val next = simulator.nextDecisionAfter(state, YesNoResponse(decision.id, true))
        return next is SelectManaSourcesDecision && next.playerId == decision.playerId &&
            declinesPayment(next)
    }

    /** [respondManaSelection]'s decline: an optional payment with no auto-pay solution. */
    private fun declinesPayment(decision: SelectManaSourcesDecision): Boolean =
        !decision.autoPayable && decision.canDecline

    /**
     * Whether saying yes buys nothing but end-of-turn grants on creatures that cannot use them —
     * the yes/no half of [AiProfile.holdUnusablePumps].
     *
     * The leaf reads an until-end-of-turn pump as if it were permanent, so a "you may pay {E}{E}.
     * When you do, …" whose payoff is a pump always scores at least as well as declining — and the
     * energy it spends has no price at all. 2026-10-10 logs, game 3 turn 15: Voltstorm Angel paid
     * {E}{E} at the beginning of combat the turn it was cast, to give itself vigilance and lifelink
     * it could not attack with.
     *
     * Read off the simulation rather than the card: the grants are the floating effects the yes
     * branch created, so a modal payoff is judged by the mode the AI would actually pick. Each one
     * that lasts until end of turn and lands only on our creatures, none of which can still attack
     * or block this turn ([ExpiringGrantWindow.creatureCanStillFight]), is stripped, and the yes
     * branch is re-scored without them. Anything else it bought — a card, a counter, a token —
     * survives the strip, so yes still wins when it buys something real; a bare tie goes to no.
     *
     * The same tie with nothing stripped — a mode that pumped nobody — goes to no when yes spent
     * energy: the leaf has no price for energy, so a tie there is a resource given away for nothing.
     *
     * With a [combatAdvisor] ([AiProfile.pumpsNeedAPlannedAttack]), a creature that can attack but
     * that the yes branch's attack plan leaves home counts as unable to use its grant too
     * ([plannedAttackers]) — game 3 turn 19, a ready Angel that paid and then never attacked.
     */
    private fun payoffIsUnspendable(
        state: GameState,
        yesResult: SimulationResult,
        noResult: SimulationResult,
        yesScore: Double,
        noScore: Double,
        playerId: EntityId,
    ): Boolean {
        if (yesResult !is SimulationResult.Terminal && yesResult !is SimulationResult.NeedsDecision) return false
        val yesState = yesResult.state
        if (yesState.gameOver) return false
        val grants = newExpiringCreatureGrants(state, yesState, playerId)
        val idle: (EntityId) -> Boolean = { id -> !ExpiringGrantWindow.creatureCanStillFight(state, playerId, id) }
        var unspendable = grants.filter { effect -> effect.effect.affectedEntities.all(idle) }
        if (unspendable.size < grants.size) {
            // Some grant lands on a creature that *can* attack. Whether it will is the attack
            // plan's call — asked only when that plan is the very next thing this turn decides.
            val planned = plannedAttackers(state, yesState, playerId)
            if (planned != null) {
                unspendable = grants.filter { effect ->
                    effect.effect.affectedEntities.all { id -> idle(id) || id !in planned }
                }
            }
        }
        if (unspendable.isEmpty()) {
            return yesScore == noScore && energyOf(yesState, playerId) < energyOf(noResult.state, playerId)
        }
        val stripped = yesState.copy(floatingEffects = yesState.floatingEffects - unspendable.toSet())
        val strippedScore = evaluateChoice(state, SimulationResult.Terminal(stripped, yesResult.events), playerId)
        return strippedScore <= noScore
    }

    /**
     * The until-end-of-turn effects [result] created that land only on [playerId]'s creatures —
     * the grants whose whole value has to be spent in a fight this turn.
     */
    private fun newExpiringCreatureGrants(root: GameState, result: GameState, playerId: EntityId): List<ActiveFloatingEffect> {
        val before = root.floatingEffects.mapTo(HashSet()) { it.id }
        val projected = root.projectedState
        return result.floatingEffects.filter { effect ->
            effect.id !in before &&
                effect.duration == Duration.EndOfTurn &&
                effect.effect.dynamicGroupFilter == null &&
                effect.effect.affectedEntities.isNotEmpty() &&
                effect.effect.affectedEntities.all { id ->
                    projected.isCreature(id) && projected.getController(id) == playerId
                }
        }
    }

    /**
     * Whether [result] spent an until-end-of-turn grant where no fight this turn can use it: it
     * made at least one such grant on our creatures, and none of them lands on a creature that
     * can still attack or block ([ExpiringGrantWindow.creatureCanStillFight]). A permanent
     * payoff — a counter, a token — makes no floating effect, so it never reads as wasted.
     *
     * [pickBestBySimulation]'s tie-break ahead of the target heuristic: under
     * [com.wingedsheep.ai.engine.evaluation.CreatureValuation.expiringStatsNeedAFight] a pump on
     * a creature that is not yet attacking scores at its settled stats, so every pick ties and
     * the heuristic's bigger body won.
     * 2026-10-16 AI-vs-AI logs, game 2 turn 11: Ezekiel Sims's beginning-of-combat +2/+2 went to a
     * Spider-Man cast that main phase, and Ezekiel attacked unpumped.
     */
    private fun wastesExpiringGrant(root: GameState, result: GameState, playerId: EntityId): Boolean {
        val grants = newExpiringCreatureGrants(root, result, playerId)
        return grants.isNotEmpty() && grants.none { grant ->
            grant.effect.affectedEntities.any { ExpiringGrantWindow.creatureCanStillFight(root, playerId, it) }
        }
    }

    /**
     * The creatures [combatAdvisor] would attack with on the yes branch — the
     * [AiProfile.pumpsNeedAPlannedAttack] half of [payoffIsUnspendable]. Null whenever the plan
     * cannot be read cheaply and exactly: the flag is off, the decision is not a
     * beginning-of-combat one on our own turn, it is being answered inside another simulation
     * (where a full attack search per yes/no would compound), or advancing the yes state does not
     * land on our declare-attackers step. Null falls back to "can attack".
     *
     * The yes state is advanced by passing priority — exactly what the AI does at a quiet
     * beginning of combat — and the plan is the one `Strategist` would submit there, local search
     * included, so a creature the AI would keep home reads as kept home.
     */
    private fun plannedAttackers(state: GameState, yesState: GameState, playerId: EntityId): Set<EntityId>? {
        val advisor = combatAdvisor ?: return null
        if (simulator.resolvingNestedDecision) return null
        if (!state.isActiveTurnFor(playerId) || state.step != Step.BEGIN_COMBAT) return null
        if (yesState.step != Step.BEGIN_COMBAT && yesState.step != Step.DECLARE_ATTACKERS) return null
        return advisor.plannedAttackersFrom(yesState, playerId) { budgetPolicy.budgetForDecision(it, playerId) }
    }

    private fun energyOf(state: GameState, playerId: EntityId): Int =
        state.getEntity(playerId)?.get<CountersComponent>()?.getCount(CounterType.ENERGY) ?: 0

    /**
     * Batched "you may …" raised once for a run of identical optional triggers. The AI evaluates the
     * two whole-run outcomes (yes-to-all vs no-to-all) and applies the better one to the entire run —
     * the same value the AI would reach answering each instance the same way, in one decision.
     */
    private fun respondBatchYesNo(
        state: GameState,
        decision: BatchYesNoDecision,
        playerId: EntityId
    ): DecisionResponse {
        val yesResult = simulator.simulateDecision(state, BatchYesNoResponse(decision.id, choice = true, applyToAll = true))
        val noResult = simulator.simulateDecision(state, BatchYesNoResponse(decision.id, choice = false, applyToAll = true))
        val yesScore = evaluateChoice(state, yesResult, playerId)
        val noScore = evaluateChoice(state, noResult, playerId)
        return BatchYesNoResponse(decision.id, choice = yesScore >= noScore, applyToAll = true)
    }

    // ── Mode selection ───────────────────────────────────────────────────

    private fun respondModes(
        state: GameState,
        decision: ChooseModeDecision,
        playerId: EntityId
    ): DecisionResponse {
        val available = decision.modes.filter { it.available }
        if (available.size <= decision.minModes) {
            return ModesChosenResponse(decision.id, available.map { it.index })
        }

        val best = available.maxByOrNull { mode ->
            evaluateResult(state,
                simulator.simulateDecision(state, ModesChosenResponse(decision.id, listOf(mode.index))),
                playerId
            )
        }!!
        return ModesChosenResponse(decision.id, listOf(best.index))
    }

    // ── Color choice ─────────────────────────────────────────────────────

    private fun respondColor(
        state: GameState,
        decision: ChooseColorDecision,
        playerId: EntityId
    ): DecisionResponse {
        if (decision.minColors > 1) {
            // "Choose two colors" (Tablet of the Guilds): a one-color simulation can't answer it,
            // and what the pick pays off is the colours this player casts — rank by own demand.
            val weights = priors?.let {
                it.colorWeights(state, playerId, it.polarityOf(state, decision.context.sourceId, ChoicePriors.Polarity.OWN))
            }.orEmpty()
            return decision.answerWith(decision.availableColors.sortedByDescending { weights[it] ?: 0.0 })
        }
        priors?.let { priors ->
            // Most colour choices are invisible to a one-step simulation — the colour a land will
            // tap for, the colour a creature gains protection from — so every option ties and the
            // first one (white) used to win. Break the tie towards the colour that matters.
            val polarity = priors.polarityOf(state, decision.context.sourceId, ChoicePriors.Polarity.OPPONENT)
            val weights = priors.colorWeights(state, playerId, polarity)
            val best = bestWithTieBreak(decision.availableColors.toList(), { weights[it] ?: 0.0 }) { color ->
                evaluateChoice(state,simulator.simulateDecision(state, ColorChosenResponse(decision.id, color)), playerId)
            }
            return ColorChosenResponse(decision.id, best)
        }
        val best = decision.availableColors.maxByOrNull { color ->
            evaluateResult(state,
                simulator.simulateDecision(state, ColorChosenResponse(decision.id, color)),
                playerId
            )
        }!!
        return ColorChosenResponse(decision.id, best)
    }

    // ── Number choice ────────────────────────────────────────────────────

    /** How many of the smallest numbers a wide "choose a number" range tries one by one. */
    private val SMALL_NUMBER_SPAN = 20

    private fun respondNumber(
        state: GameState,
        decision: ChooseNumberDecision,
        playerId: EntityId
    ): DecisionResponse {
        val min = decision.practicalRange.first
        val max = decision.practicalRange.last
        val range = max - min
        val candidates = when {
            range <= 10 -> (min..max).toList()
            range <= 50 -> (min..max step (range / 10).coerceAtLeast(1)).toList() +
                listOf(max)
            // "Any number" (Volcano Hellion's "an amount of damage of your choice to you and target
            // creature"): the bounds alone are 0 and a lethal amount, so the small amounts that do
            // the work — exactly enough to kill the target — are tried one by one too.
            else -> (min..min + SMALL_NUMBER_SPAN).toList() +
                listOf(max, min + range / 2)
        }

        val best = candidates.maxByOrNull { n ->
            evaluateResult(state,
                simulator.simulateDecision(state, NumberChosenResponse(decision.id, n)),
                playerId
            )
        }!!
        return NumberChosenResponse(decision.id, best)
    }

    // ── Distribute ───────────────────────────────────────────────────────

    private fun respondDistribute(
        state: GameState,
        decision: DistributeDecision,
        playerId: EntityId
    ): DecisionResponse {
        // A divided prevention shield goes to what should live, the reverse of the damage reading below.
        if (decision.preventsDamage) {
            return DistributionResponse(
                decision.id,
                PreventionDivision.shares(state, decision, playerId) { creatureKillValue(state, it) },
            )
        }
        val projected = state.projectedState
        divideAmongOurOwn(state, decision, playerId)?.let { return DistributionResponse(decision.id, it) }

        val distribution = mutableMapOf<EntityId, Int>()
        var remaining = decision.totalAmount

        // Assign minimums
        for (target in decision.targets) {
            distribution[target] = decision.minPerTarget
            remaining -= decision.minPerTarget
        }

        // What each opposing creature still needs to die, on top of its minimum. -1/-1 counters and the
        // like aren't damage: they only have to bring its toughness down.
        val toKill = decision.targets.filter { isOpponentCreature(state, it, playerId) }.mapNotNull { target ->
            val needed = if (decision.dealsDamage) DamageDivision.toKill(state, target, decision.context.sourceId) else {
                (projected.getToughness(target) ?: 0) -
                    (state.getEntity(target)?.get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()?.amount ?: 0)
            }
            needed?.let { target to (it - decision.minPerTarget).coerceAtLeast(0) }
        }.toMap()

        // Smart distribution: try to kill creatures, then hit opponent
        val targetPriority = decision.targets.sortedByDescending { target ->
            when {
                // Opponent player — good target but creatures first. Any opponent, not just the
                // first one in turn order; a teammate is never one (CR 810).
                state.isOpponentTo(target, playerId) -> 5.0

                // Opponent creature — value killing it, if what there is to divide can
                isOpponentCreature(state, target, playerId) ->
                    if ((toKill[target] ?: Int.MAX_VALUE) <= remaining) 10.0 + creatureKillValue(state, target) else 1.0

                // Own creature — avoid
                else -> -10.0
            }
        }

        fun give(target: EntityId, amount: Int) {
            val room = (decision.maxPerTarget[target] ?: Int.MAX_VALUE) - distribution.getValue(target)
            val given = amount.coerceAtMost(remaining).coerceAtMost(room).coerceAtLeast(0)
            distribution[target] = distribution.getValue(target) + given
            remaining -= given
        }
        // Each creature it can kill gets just enough, so the rest can kill the next one …
        for (target in targetPriority) toKill[target]?.takeIf { it <= remaining }?.let { give(target, it) }
        // … and what is left over hits an opponent before it is wasted on something already dying.
        val (opponents, others) = targetPriority.partition { state.isOpponentTo(it, playerId) }
        for (target in opponents + others) give(target, remaining)

        return DistributionResponse(decision.id, distribution)
    }

    /**
     * All of an attacker's freely divided damage on one of our own, when banding handed us the
     * division (CR 702.22j): a creature it doesn't kill, else us while that costs us neither the game
     * nor as many cards ([takingItIsFine]), else the creature we miss least. Null when there is anything of an opponent's to deal it to instead.
     */
    private fun divideAmongOurOwn(state: GameState, decision: DistributeDecision, playerId: EntityId): Map<EntityId, Int>? {
        if (!decision.dealsDamage || decision.minPerTarget > 0 || decision.maxPerTarget.isNotEmpty()) return null
        val projected = state.projectedState
        val creatures = decision.targets.filter { projected.isCreature(it) && projected.getController(it) == playerId }
        val permanents = decision.targets - playerId
        if (creatures.isEmpty() || permanents.any { projected.getController(it) != playerId }) return null
        val damage = decision.totalAmount
        val deathtouch = decision.context.sourceId?.let { projected.hasKeyword(it, Keyword.DEATHTOUCH) } == true
        val survivor = creatures.firstOrNull { id ->
            val marked = state.getEntity(id)?.get<com.wingedsheep.engine.state.components.battlefield.DamageComponent>()?.amount ?: 0
            projected.hasKeyword(id, Keyword.INDESTRUCTIBLE) ||
                (!deathtouch && damage < projected.lethalDamageThreshold(id) - marked)
        }
        val leastMissed = creatures.minBy { creatureKillValue(state, it) }
        val soaks = survivor
            ?: playerId.takeIf { it in decision.targets && takingItIsFine(state, decision, playerId, damage, leastMissed) }
            ?: leastMissed
        return mapOf(soaks to damage)
    }

    /**
     * Whether we live through the rest of this combat after taking [damage] ourselves, however the
     * other attackers' damage, poison or commander damage adds up, and end it with no fewer cards
     * than if [creature] took it: under a "0 life doesn't lose" shield damage can cost cards (Lich).
     */
    private fun takingItIsFine(state: GameState, decision: DistributeDecision, playerId: EntityId, damage: Int, creature: EntityId): Boolean {
        fun after(target: EntityId) =
            combatPlayedOut(state, DistributionResponse(decision.id, mapOf(target to damage)), playerId)
        fun cards(end: GameState) = end.getHand(playerId).size +
            end.getBattlefield().count { end.projectedState.getController(it) == playerId }
        try {
            val taken = after(playerId) ?: return false
            if (LifeDifferential.expendableLife(taken, playerId) <= 0 || taken.getEntity(playerId)?.has<PlayerLostComponent>() == true) return false
            return after(creature)?.let { cards(taken) >= cards(it) } != false
        } finally {
            combatSimulator.forgetSimulations()
        }
    }

    /**
     * The end of this combat once [response] answers the pending decision, or null if it can't be
     * played out. Whatever damage an opponent divides freely goes to us if it can.
     */
    private fun combatPlayedOut(state: GameState, response: DecisionResponse, playerId: EntityId): GameState? {
        var result = combatSimulator.simulateDecision(state, response)
        repeat(MAX_COMBAT_STEPS) {
            val current = result.state
            if (result is SimulationResult.Illegal || result is SimulationResult.StoppedAtLimit) return null
            if (current.gameOver || current.phase != Phase.COMBAT) return current
            val next = current.pendingDecision
            result = if (next != null) {
                if (next is PlayCardDecision) return null
                val answer = if (next is DistributeDecision && next.dealsDamage && next.playerId != playerId && playerId in next.targets &&
                    next.minPerTarget == 0 && next.maxPerTarget.isEmpty()
                ) DistributionResponse(next.id, mapOf(playerId to next.totalAmount))
                else combatResponder.respond(current, next, next.playerId)
                combatSimulator.simulateDecision(current, answer)
            } else {
                combatSimulator.simulate(current, PassPriority(current.priorityPlayerId ?: return current))
            }
        }
        return null
    }

    /** Hands every real decision back, for [combatPlayedOut] to answer. */
    private val combatSimulator by lazy { GameSimulator(simulator.cardRegistry) }
    private val combatResponder by lazy { FastDecisionResponder(intents) }

    // ── Order objects ────────────────────────────────────────────────────

    private fun respondOrder(
        state: GameState,
        decision: OrderObjectsDecision,
        playerId: EntityId
    ): DecisionResponse {
        // The payer is ordering future draws. A card still in a graveyard or in hand
        // has no battlefield combat stats by which to rank it.
        val answer = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }?.answer
        if (answer is ActivateAbilityPutOnLibraryContinuation ||
            answer is CostPaymentContinuation && (answer.cost as? PayCost.Atom)?.atom is CostAtom.PutOnLibrary
        ) {
            val ranked = rankCardsContextual(state, decision.objects, playerId, wantToKeep = true, drawnLater = true)
            return OrderedResponse(decision.id, ranked)
        }
        val projected = state.projectedState
        copiesBeingOrdered(state, decision)?.let { return orderCopies(state, decision, it, playerId) }
        // For blocker ordering: kill the most threatening blocker first
        val ordered = decision.objects.sortedByDescending { entityId ->
            val power = projected.getPower(entityId) ?: 0
            val toughness = projected.getToughness(entityId) ?: 0
            val keywords = projected.getKeywords(entityId)

            var threat = power * 2.0 + toughness
            // Deathtouch blockers must die first
            if (Keyword.DEATHTOUCH.name in keywords) threat += 20.0
            // First strike blockers deal damage before us
            if (Keyword.FIRST_STRIKE.name in keywords) threat += 5.0
            if (Keyword.LIFELINK.name in keywords) threat += 3.0
            threat
        }
        return OrderedResponse(decision.id, ordered)
    }

    /** The copies [decision] orders (Radiate, Zada), or null when it orders something else. */
    private fun copiesBeingOrdered(state: GameState, decision: OrderObjectsDecision): CopyForPossibleTargetsContinuation? =
        (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? CopyForPossibleTargetsContinuation

    /**
     * Copies of one spell or ability, one per target, first to resolve first. A copy that helps its
     * target resolves on our side first. Any other resolves on opponents first, then their
     * permanents, then ours, and on us last: if a burn copy ends the game, ours should still be
     * waiting. The best permanents go first within each group.
     */
    private fun orderCopies(
        state: GameState,
        decision: OrderObjectsDecision,
        copies: CopyForPossibleTargetsContinuation,
        playerId: EntityId,
    ): DecisionResponse {
        val projected = state.projectedState
        val opponents = state.getOpponents(playerId).toSet()
        val helps = copiedSlots(state, copies.originalId).let { slots ->
            slots.isNotEmpty() && slots.all { it == TargetPolarity.BENEFICIAL }
        }
        fun group(id: EntityId): Int {
            val player = id in state.turnOrder
            val ours = (if (player) id else projected.getController(id)) !in opponents
            return when {
                helps -> if (ours) 0 else 1
                id == playerId -> 4
                player -> if (ours) 3 else 0
                else -> if (ours) 2 else 1
            }
        }
        fun value(id: EntityId): Double =
            if (id in state.turnOrder) -state.lifeTotal(id).toDouble()
            else state.getEntity(id)?.get<CardComponent>()
                ?.let { BoardPresence.permanentValue(state, projected, id, it, intents) } ?: 0.0
        return OrderedResponse(
            decision.id, decision.objects.sortedWith(compareBy(::group).thenByDescending(::value)),
        )
    }

    /** What the copied object [id] does to each of its targets. */
    private fun copiedSlots(state: GameState, id: EntityId): List<TargetPolarity> {
        val original = state.getEntity(id) ?: return emptyList()
        val requirements = original.get<TargetsComponent>()?.targetRequirements.orEmpty()
        original.get<TriggeredAbilityOnStackComponent>()
            ?.let { return intents.effectTargetPolarities(it.effect, requirements, it.sourceName) }
        original.get<ActivatedAbilityOnStackComponent>()
            ?.let { return intents.effectTargetPolarities(it.effect, requirements, it.sourceName) }
        return original.get<CardComponent>()?.let { intents.spellTargetPolarities(it.name) }.orEmpty()
    }

    // ── Split piles ──────────────────────────────────────────────────────

    private fun respondSplitPiles(
        state: GameState,
        decision: SplitPilesDecision,
        playerId: EntityId
    ): DecisionResponse {
        decision.suggestedPiles?.let { return PilesSplitResponse(decision.id, it) }
        // For Fact or Fiction style: opponent splits, we choose.
        // When WE split: make one pile clearly better so opponent's choice is harder.
        // Simple heuristic: put the best card alone, rest in other pile.
        val ranked = rankCardsByInfo(decision.cards, decision.cardInfo, state, playerId)
        val piles = List(decision.numberOfPiles) { mutableListOf<EntityId>() }
        for ((index, card) in ranked.withIndex()) piles[index % piles.size].add(card)
        return PilesSplitResponse(decision.id, piles)
    }

    // ── Choose option ────────────────────────────────────────────────────

    /**
     * These state-based choices change no immediate board score. With space sculptor, group
     * creatures for a shared counter and avoid blockers. Against it, spread out to limit a
     * sector wipe and cover opposing attackers if they already have assignments.
     */
    private fun chooseSector(state: GameState, playerId: EntityId): Int {
        val projected = state.projectedState
        val controlsSculptor = state.getBattlefield().any {
            projected.getController(it) == playerId && projected.hasKeyword(it, Keyword.SPACE_SCULPTOR)
        }
        val creatures = state.getBattlefield().filter { projected.isCreature(it) }
        return Sector.entries.maxBy { sector ->
            val occupants = creatures.filter { state.sectorOf(it) == sector }
            val mine = occupants.count { projected.getController(it) == playerId }
            val others = occupants.size - mine
            if (controlsSculptor) mine - 2 * others else others - 2 * mine
        }.ordinal
    }

    private fun respondOption(
        state: GameState,
        decision: ChooseOptionDecision,
        playerId: EntityId
    ): DecisionResponse {
        if (decision.options.size == 1) return OptionChosenResponse(decision.id, 0)
        val suspension = state.peekContinuation() as? Suspension
        DieChoices.choose(state, decision, playerId)?.let { return OptionChosenResponse(decision.id, it) }
        StickerChoices.choose(state, decision)?.let { return OptionChosenResponse(decision.id, it) }
        if (suspension?.question?.id == decision.id && suspension.answer is SectorChoiceContinuation) {
            return OptionChosenResponse(decision.id, chooseSector(state, playerId))
        }
        // The exiled card is announced before paying X, so simulating just this decision
        // would price the mana spent and never see the token made on resolution.
        val announcement = suspension?.takeIf { it.question.id == decision.id }
            ?.answer as? ActivateAbilityChooseManaXContinuation
        if (announcement?.choosingCard == true) {
            val best = announcement.entityChoices.indices.maxBy { index ->
                val card = state.getEntity(announcement.entityChoices[index])?.get<CardComponent>() ?: return@maxBy 0.0
                val body = card.baseStats
                (body?.basePower ?: 0) + 0.4 * (body?.baseToughness ?: 0) + 0.2 * card.manaValue
            }
            return OptionChosenResponse(decision.id, best)
        }
        (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }?.answer
            ?.let { DamageSourceChoice.chooseOption(state, it, playerId) }
            ?.let { return OptionChosenResponse(decision.id, it) }
        if ((state.peekContinuation() as? Suspension)?.answer is RestartAgendaContinuation) {
            return OptionChosenResponse(decision.id, restartAgendaChoice(state, decision, playerId))
        }
        if (topOrBottomWeighsTheDraw && castabilityAwareCardSelection) {
            topOrBottomByDraw(state, decision)?.let { return it }
        }
        enteringPlayerChoice(state, decision, playerId)?.let { return it }
        freeCostLeg(state, decision, playerId)?.let { return it }
        if (priors != null) return respondOptionInformed(state, decision, playerId, priors)

        val best = decision.options.indices.maxByOrNull { index ->
            evaluateResult(state,
                simulator.simulateDecision(state, OptionChosenResponse(decision.id, index)),
                playerId
            )
        }!!
        return OptionChosenResponse(decision.id, best)
    }

    /**
     * A name or a mana value for a conspiracy of a restarted game: the one most of our creatures
     * share, then most of our other spells. Every card of the deck is somewhere in the game being
     * restarted, and no simulation can tell the options apart before the new game exists.
     */
    private fun restartAgendaChoice(state: GameState, decision: ChooseOptionDecision, playerId: EntityId): Int {
        val weights = mutableMapOf<String, Int>()
        for ((_, container) in state.entities) {
            val card = container.get<CardComponent>() ?: continue
            if (container.has<TokenComponent>() || container.has<ConspiracyComponent>()) continue
            val owner = container.get<OwnerComponent>()?.playerId ?: card.ownerId
            if (owner != playerId || card.typeLine.isLand) continue
            val weight = if (card.typeLine.isCreature) 10 else 1
            weights.merge(card.name, weight, Int::plus)
            weights.merge(card.manaValue.toString(), weight, Int::plus)
        }
        return decision.options.indices.maxBy { weights[decision.options[it]] ?: 0 }
    }

    /**
     * "Pay {1}{R}" / "Pay {0}" / "Sacrifice it" — a resolution-time cost choice with a {0} leg (a
     * [com.wingedsheep.sdk.scripting.FreeKeywordCosts] waiver: Thick-Skinned Goblin on an echo
     * cost). Picking a dearer leg only selects it — its mana is asked for next — so it simulates to
     * the same board as the {0} leg, and the plain tie fell to the first option, the printed cost.
     * Ties lean to the free leg; a simulated difference (a sacrifice that is better) still wins.
     * Null for any other question.
     */
    private fun freeCostLeg(
        state: GameState,
        decision: ChooseOptionDecision,
        playerId: EntityId,
    ): OptionChosenResponse? {
        val payment = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? CostPaymentContinuation ?: return null
        val choice = payment.cost as? com.wingedsheep.sdk.scripting.costs.PayCost.Choice ?: return null
        val free = choice.options.indexOfFirst(::isFreeManaPayment)
        if (free < 0) return null
        val best = bestWithTieBreak(decision.options.indices.toList(), { if (it == free) 1.0 else 0.0 }) { index ->
            evaluateResult(state, simulator.simulateDecision(state, OptionChosenResponse(decision.id, index)), playerId)
        }
        return OptionChosenResponse(decision.id, best)
    }

    /**
     * "As this enters, choose a player" ([com.wingedsheep.sdk.scripting.ChoiceType.PLAYER]). The
     * choice only records a name on the permanent, so every option simulates to the same board and
     * the plain tie fell to the first seat — the AI named itself as Stuffy Doll's victim whenever it
     * sat first. Such a player is the one the permanent acts on later (Stuffy Doll's damage), so
     * ties lean to an opponent; a simulated difference still wins. Null for any other question.
     */
    private fun enteringPlayerChoice(
        state: GameState,
        decision: ChooseOptionDecision,
        playerId: EntityId,
    ): OptionChosenResponse? {
        val answer = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }?.answer
        val playerIds = when (answer) {
            is EntersWithChoiceSpellContinuation ->
                answer.playerIds.takeIf { answer.choiceType == com.wingedsheep.sdk.scripting.ChoiceType.PLAYER }
            is EntersWithChoiceOnBattlefieldContinuation ->
                answer.playerIds.takeIf { answer.choiceType == com.wingedsheep.sdk.scripting.ChoiceType.PLAYER }
            else -> null
        }?.takeIf { it.size == decision.options.size } ?: return null
        val best = bestWithTieBreak(
            decision.options.indices.toList(),
            { if (playerIds[it] == playerId) 0.0 else 1.0 },
        ) { index -> evaluateResult(state, simulator.simulateDecision(state, OptionChosenResponse(decision.id, index)), playerId) }
        return OptionChosenResponse(decision.id, best)
    }

    /**
     * [AiProfile.topOrBottomWeighsTheDraw]: "its owner puts it on the top or bottom of their
     * library" (Plan for All Outcomes). The card on top *is* the
     * owner's next draw; on the bottom, the next draw is a random library card. So the card stays
     * on top only when its [CardSelectionValue] (as a card drawn later) is at least the mean value
     * of the library's cards — a land-short hand bottoms a spell to dig for the land it needs.
     * The simulation can't tell the two apart (the library's order is not on the board), and its
     * tie always fell to the first option, the top. Valued from the owner's side, who is the one
     * choosing; null when the decision is not that choice or the library is empty.
     */
    private fun topOrBottomByDraw(state: GameState, decision: ChooseOptionDecision): OptionChosenResponse? {
        val choice = (state.peekContinuation() as? Suspension)?.takeIf { it.question.id == decision.id }
            ?.answer as? PutOnTopOrBottomContinuation ?: return null
        val positions = choice.positions.takeIf { it.size == decision.options.size } ?: return null
        val top = positions.indexOf(com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.Top)
        val bottom = positions.indexOf(com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition.Bottom)
        if (top < 0 || bottom < 0) return null
        val library = state.getZone(choice.ownerId, Zone.LIBRARY)
        if (library.isEmpty()) return null
        val value = CardSelectionValue.of(state, choice.ownerId, intents, drawnLater = true)
        val averageDraw = library.sumOf { value.score(it) } / library.size
        return OptionChosenResponse(decision.id, if (value.score(choice.cardId) >= averageDraw) top else bottom)
    }

    /**
     * [respondOption] with [ChoicePriors]. Five shapes are recognised by their option lists, since
     * a [ChooseOptionDecision] carries no type tag:
     *
     * - **Basic land types** and **colours**: simulate all five, break ties with the prior. A
     *   landwalk grant leans to the land types the opponent controls; a mana source's own choice
     *   leans to its controller's colours.
     * - **Amounts of mana** ("Add {W}{U}"): simulate all, break ties with the most mana, then our colours.
     * - **Creature types** and **card names** — the open-ended lists, hundreds or thousands long.
     *   Simulating each was the old cost, and it bought nothing: almost every entry names nothing in
     *   the game, so they all tie and the alphabetically first won ("A Killer Among Us" against a
     *   Lorwyn deck). Only names and types that actually occur among the players' cards are
     *   simulated — the best few of each side — and a tie leans to the opponent's cards for names
     *   (strip, mill, shut off) and to our own for creature types (lords, tribal payoffs). Creature
     *   types also simulate each type that picks out a distinct group of battlefield creatures
     *   ([boardTypeCandidates]), since a board-reading effect turns on those.
     *
     * Anything else (modes, opponents, a short custom list) keeps the plain simulation.
     */
    private fun respondOptionInformed(
        state: GameState,
        decision: ChooseOptionDecision,
        playerId: EntityId,
        priors: ChoicePriors,
    ): DecisionResponse {
        val options = decision.options
        val simulate = { index: Int ->
            evaluateChoice(state,simulator.simulateDecision(state, OptionChosenResponse(decision.id, index)), playerId)
        }
        val sourceId = decision.context.sourceId

        val landTypes = options.map { option ->
            ChoicePriors.BASIC_LAND_COLORS.keys.firstOrNull { it.equals(option, ignoreCase = true) }
        }
        if (landTypes.all { it != null }) {
            val polarity = priors.polarityOf(state, sourceId, ChoicePriors.Polarity.OPPONENT)
            val weights = priors.landTypeWeights(state, playerId, polarity)
            val best = bestWithTieBreak(options.indices.toList(), { weights[landTypes[it]] ?: 0.0 }, simulate)
            return OptionChosenResponse(decision.id, best)
        }

        val colors = options.map { option -> Color.entries.firstOrNull { it.displayName.equals(option, ignoreCase = true) } }
        if (colors.all { it != null }) {
            val polarity = priors.polarityOf(state, sourceId, ChoicePriors.Polarity.OPPONENT)
            val weights = priors.colorWeights(state, playerId, polarity)
            val best = bestWithTieBreak(options.indices.toList(), { weights[colors[it]] ?: 0.0 }, simulate)
            return OptionChosenResponse(decision.id, best)
        }

        // "Add {W}{W}" / "Add {W}{U}" / "Add {U}{U}": floating mana isn't on the board the simulation
        // scores, so these tie. Most mana first ({C}{C} over {W}), then the colours our cards still want,
        // each further mana of one colour counting half: two colours we play about equally come mixed.
        val mana = options.map(::manaAddedBy)
        if (mana.all { it != null }) {
            val weights = priors.colorWeights(state, playerId, ChoicePriors.Polarity.OWN)
            val total = weights.values.sum().takeIf { it > 0.0 } ?: 1.0
            val preference = { index: Int ->
                val symbols = mana[index]!!
                val wanted = symbols.flatMap { it.colors }.groupingBy { it }.eachCount().entries
                    .sumOf { (color, count) -> (weights[color] ?: 0.0) * (2.0 - 1.0 / (1 shl (count - 1).coerceAtMost(30))) }
                symbols.size + wanted / (total * (symbols.size + 1))
            }
            return OptionChosenResponse(decision.id, bestWithTieBreak(options.indices.toList(), preference, simulate))
        }

        if (options.size <= OPEN_LIST_THRESHOLD) {
            return OptionChosenResponse(decision.id, options.indices.maxByOrNull(simulate)!!)
        }

        val creatureTypes = options.all { it.lowercase() in CREATURE_TYPES_LOWER }
        if (!creatureTypes && options.none { simulator.cardRegistry.getCard(it) != null }) {
            // A long list that is neither creature types nor card names: no prior applies. One hit
            // is enough: a split half or an Adventure is a name to choose but no registered card.
            return OptionChosenResponse(decision.id, options.indices.maxByOrNull(simulate)!!)
        }
        val ours = listOf(playerId)
        val theirs = state.getOpponents(playerId)
        val (mine, opposing) = if (creatureTypes) {
            (priors.chosenTribeWeights(state, playerId, sourceId)
                ?: priors.creatureTypeWeights(state, ours)) to priors.creatureTypeWeights(state, theirs)
        } else {
            priors.nameWeights(state, ours) to priors.nameWeights(state, theirs)
        }
        val key = { option: String -> if (creatureTypes) option.lowercase() else option }
        fun shortlist(weights: Map<String, Double>): List<Int> = options.indices
            .filter { (weights[key(options[it])] ?: 0.0) > 0.0 }
            .sortedByDescending { weights[key(options[it])] }
            .take(OPEN_LIST_CANDIDATES_PER_SIDE)
        val lean = if (creatureTypes) mine else opposing
        val preference = { index: Int -> lean[key(options[index])] ?: 0.0 }
        val onBoard = if (creatureTypes) boardTypeCandidates(state, options, preference) else emptyList()
        val candidates = (shortlist(mine) + shortlist(opposing) + onBoard).distinct()
        if (candidates.isEmpty()) return OptionChosenResponse(decision.id, 0)

        val best = bestWithTieBreak(candidates, preference, simulate)
        return OptionChosenResponse(decision.id, best)
    }

    /** The mana an option that reads "Add {W}{U}" and nothing else adds, one symbol each, or null. */
    private fun manaAddedBy(option: String): List<ManaSymbol>? =
        option.takeIf(ADDS_MANA_OPTION::matches)?.let { ManaCost.parse(it.removePrefix("Add ")).symbols }

    /**
     * One creature-type option per distinct group of battlefield creatures a type picks out — the
     * candidates a board-reading choice ("destroy all creatures that aren't of the chosen type")
     * has to simulate. The deck-wide shortlist misses them: Kindred Judgment cast from a deck full
     * of Wizards named Wizard and wiped its own board too, because the creature it could have
     * kept was the only one of its type in the deck.
     *
     * Types that pick out the same creatures leave the board identically, so each group is
     * simulated once, through the type [preference] rates highest (a lord's tribe stays the pick
     * among equals). That bounds the cost by the board, not the type list: a changeling carries
     * every type, yet the types only it has collapse into one group. Types that pick out no
     * creature are left to the shortlist.
     */
    private fun boardTypeCandidates(state: GameState, options: List<String>, preference: (Int) -> Double): List<Int> {
        val projected = state.projectedState
        val members = HashMap<String, MutableSet<EntityId>>()
        for (id in state.getBattlefield()) {
            if (!projected.isCreature(id)) continue
            for (type in projected.getSubtypes(id)) members.getOrPut(type.lowercase()) { HashSet() } += id
        }
        if (members.isEmpty()) return emptyList()
        val bestPerGroup = HashMap<Set<EntityId>, Int>()
        for (index in options.indices) {
            val group = members[options[index].lowercase()] ?: continue
            val held = bestPerGroup[group]
            if (held == null || preference(index) > preference(held)) bestPerGroup[group] = index
        }
        return bestPerGroup.values.sorted()
    }

    /**
     * The highest-scoring candidate, with ties — equal up to floating-point noise — going to the
     * one [preference] rates highest, and any tie left after that to the earliest.
     */
    private fun <T> bestWithTieBreak(candidates: List<T>, preference: (T) -> Double, score: (T) -> Double): T {
        val scored = candidates.map { it to score(it) }
        val top = scored.maxOf { it.second }
        val tolerance = TIE_EPSILON * maxOf(1.0, kotlin.math.abs(top))
        val tied = scored.filter { (_, s) -> s == top || top - s <= tolerance }.map { it.first }
        var best = tied.first()
        for (candidate in tied) if (preference(candidate) > preference(best)) best = candidate
        return best
    }

    // ── Budget modal ─────────────────────────────────────────────────────

    /**
     * "Choose up to five {P} worth of modes" (the Bloomburrow Seasons). Every spend of the budget
     * is simulated — each multiset of modes whose pawprints fit, the empty one included, since the
     * modes run in printed order whatever order they were picked in — and the one leaving the best
     * board wins. A five-pawprint Season has sixteen such spends, so this stays cheap.
     *
     * Cheapest-first was the old answer and is still the fallback (an answer asked for outside a
     * live decision, or a budget too wide to enumerate): it cast Season of Loss as five rounds of
     * "each player sacrifices a creature" even with lethal sitting in the three-pawprint mode.
     */
    private fun respondBudgetModal(state: GameState, decision: BudgetModalDecision, playerId: EntityId): DecisionResponse {
        if (state.pendingDecision?.id == decision.id) {
            val spends = budgetSpends(decision)
            if (spends != null) {
                val best = spends.maxByOrNull { selected ->
                    evaluateResult(state, simulator.simulateDecision(state, BudgetModalResponse(decision.id, selected)), playerId)
                }
                if (best != null) return BudgetModalResponse(decision.id, best)
            }
        }
        return BudgetModalResponse(decision.id, greedyBudgetModes(decision))
    }

    /**
     * Every multiset of mode indices whose costs fit [BudgetModalDecision.budget], largest spends
     * first so a tie keeps the fuller one; a free mode is taken at most once. Null when there are
     * more than [MAX_BUDGET_SPENDS] — the caller falls back to the greedy answer.
     */
    private fun budgetSpends(decision: BudgetModalDecision): List<List<Int>>? {
        val spends = mutableListOf<List<Int>>()
        fun extend(from: Int, remaining: Int, chosen: List<Int>): Boolean {
            spends += chosen
            if (spends.size > MAX_BUDGET_SPENDS) return false
            for (index in from until decision.modes.size) {
                val cost = decision.modes[index].cost
                if (cost > remaining) continue
                // A free mode never consumes budget: take it once, then move past it.
                val next = if (cost <= 0) index + 1 else index
                if (!extend(next, remaining - cost.coerceAtLeast(0), chosen + index)) return false
            }
            return true
        }
        if (!extend(0, decision.budget, emptyList())) return null
        return spends.sortedByDescending { selected -> selected.sumOf { decision.modes[it].cost } }
    }

    private fun greedyBudgetModes(decision: BudgetModalDecision): List<Int> {
        // Greedy: pick cheapest mode repeatedly until budget exhausted
        val sorted = decision.modes.withIndex().sortedBy { it.value.cost }
        val selected = mutableListOf<Int>()
        var remaining = decision.budget
        for ((idx, mode) in sorted) {
            if (mode.cost > remaining) continue
            // A free mode never consumes budget, so repeating it would spin forever.
            // Take it once and move on. (Rare in production, frequent under playouts.)
            if (mode.cost <= 0) {
                selected.add(idx)
                continue
            }
            while (mode.cost <= remaining) {
                selected.add(idx)
                remaining -= mode.cost
            }
        }
        return selected
    }

    // ── Damage assignment ────────────────────────────────────────────────

    private fun respondDamageAssignment(
        state: GameState,
        decision: AssignDamageDecision
    ): DecisionResponse {
        // Use the engine's defaults — lethal to each in order, rest to player
        return DamageAssignmentResponse(decision.id, decision.defaultAssignments)
    }

    private fun respondCombatResolution(
        state: GameState,
        decision: CombatResolutionDecision,
        playerId: EntityId,
    ): DecisionResponse {
        // The engine's defaults are lethal-in-declaration-order, which can waste a kill; divide the
        // damage to kill the most valuable creatures instead (CR 510.1c has no assignment order).
        val projected = state.projectedState
        return CombatDamagePlanner.plan(
            decision,
            playerId,
            controllerOf = projected::getController,
            value = { id -> if (projected.hasKeyword(id, Keyword.INDESTRUCTIBLE)) 0.0 else creatureKillValue(state, id) },
        )
    }

    // ── Library search ───────────────────────────────────────────────────

    private fun respondSearchLibrary(
        state: GameState,
        decision: SearchLibraryDecision,
        playerId: EntityId
    ): DecisionResponse {
        if (decision.options.isEmpty() || decision.maxSelections == 0) {
            return CardsSelectedResponse(decision.id, emptyList())
        }

        // Context-aware search: what does my board need?
        val ranked = if (castabilityAwareCardSelection) {
            rankCardsContextual(state, decision.options, playerId, wantToKeep = true)
        } else {
            decision.options.sortedByDescending { entityId ->
                searchCardContextualScore(state, decision.cards[entityId], playerId)
            }
        }

        val count = decision.maxSelections.coerceAtMost(ranked.size)
        return CardsSelectedResponse(decision.id, ranked.take(count))
    }

    // ── Library reorder ──────────────────────────────────────────────────

    private fun respondReorderLibrary(
        state: GameState,
        decision: ReorderLibraryDecision,
        playerId: EntityId
    ): DecisionResponse {
        val ranked = if (castabilityAwareCardSelection) {
            rankCardsContextual(state, decision.cards, playerId, wantToKeep = true, drawnLater = true)
        } else {
            decision.cards.sortedByDescending { entityId ->
                searchCardContextualScore(state, decision.cardInfo[entityId], playerId)
            }
        }
        return OrderedResponse(decision.id, ranked)
    }

    // ── Mana sources ─────────────────────────────────────────────────────

    private fun respondManaSelection(decision: SelectManaSourcesDecision): DecisionResponse {
        if (!decision.payAvailable) return ManaSourcesSelectedResponse(decision.id, declined = true)
        // Auto-pay uses the engine's solver, which excludes Treasures (sacrifice
        // sub-cost) and Springleaf-Drum-style sources (tap-permanent sub-cost). When
        // the solver finds no solution, [autoPaySuggestion] is empty — submitting
        // autoPay=true would error inside the resumer ("Cannot pay mana cost with
        // auto-pay") and the engine would re-prompt the same decision, freezing the
        // AI in an infinite retry loop.
        if (decision.autoPayable) {
            return ManaSourcesSelectedResponse(decision.id, autoPay = true)
        }

        // No auto-pay solution. If declining is allowed (e.g. "you may pay"),
        // decline rather than burn permanents on an optional effect.
        if (declinesPayment(decision)) {
            return ManaSourcesSelectedResponse(
                decision.id,
                autoPay = false,
                selectedSources = emptyList()
            )
        }

        // Mandatory payment (ward, counter-unless-pays) — fall back to manual
        // selection of every available source so the resumer sacrifices Treasures
        // and taps lands as needed. Skip sub-cost sources (Springleaf Drum) since
        // the AI can't currently answer the follow-up tap-permanent prompt.
        return ManaSourcesSelectedResponse(
            decision.id,
            autoPay = false,
            selectedSources = decision.availableSources
                .filterNot { it.requiresTappingAnotherPermanent }
                .map { it.entityId }
        )
    }

    // ═════════════════════════════════════════════════════════════════════
    // Card ranking engine
    // ═════════════════════════════════════════════════════════════════════

    /**
     * Rank cards considering board context. [wantToKeep] = true means higher = better to keep;
     * false means higher = better to discard/bottom.
     */
    private fun rankCardsContextual(
        state: GameState,
        cards: List<EntityId>,
        playerId: EntityId,
        wantToKeep: Boolean,
        // The untap-limit choice ranks *permanents* by how much they are worth untapped, a
        // different question from which card to hold; it keeps the legacy reading either way.
        legacyOnly: Boolean = false,
        // The cards stay in the library for a later draw (see [CardSelectionValue.of]).
        drawnLater: Boolean = false,
    ): List<EntityId> {
        if (castabilityAwareCardSelection && !legacyOnly) {
            val value = CardSelectionValue.of(state, playerId, intents, drawnLater)
            // A stable sort on the score keeps the decision's own order for ties, so identical
            // copies resolve the same way they always did.
            val scored = cards.map { it to value.score(it) }
            return if (wantToKeep) scored.sortedByDescending { it.second }.map { it.first }
            else scored.sortedBy { it.second }.map { it.first }
        }
        val projected = state.projectedState
        val myLands = projected.getBattlefieldControlledBy(playerId).count { entityId ->
            state.getEntity(entityId)?.get<CardComponent>()?.isLand == true
        }
        val myCreatures = projected.getBattlefieldControlledBy(playerId).count { entityId ->
            projected.isCreature(entityId)
        }
        val handSize = state.getZone(playerId, Zone.HAND).size

        val scored = cards.map { entityId ->
            val card = state.getEntity(entityId)?.get<CardComponent>()
            val score = if (card != null) {
                contextualCardScore(card, myLands, myCreatures, handSize)
            } else 0.0
            entityId to score
        }

        return if (wantToKeep) {
            scored.sortedByDescending { it.second }.map { it.first }
        } else {
            scored.sortedBy { it.second }.map { it.first }
        }
    }

    /**
     * Score a card based on what we need right now.
     * Higher = more valuable to have/keep.
     */
    private fun contextualCardScore(
        card: CardComponent,
        myLands: Int,
        myCreatures: Int,
        handSize: Int
    ): Double {
        val mv = card.manaValue
        val canCastNow = mv <= myLands

        // Lands: valuable early, bad late
        if (card.isLand) {
            return when {
                myLands <= 2 -> 8.0  // desperately need land
                myLands <= 4 -> 5.0  // still want land
                myLands <= 6 -> 2.0  // could use one more
                else -> 0.5          // flood — land is nearly worthless
            }
        }

        var score = 0.0

        // Castable spells are more valuable than ones we can't cast yet
        if (canCastNow) {
            score += 3.0
        } else {
            // Expensive spells we can't cast are less useful right now
            val turnsAway = (mv - myLands).coerceAtLeast(0)
            score -= turnsAway * 0.5
        }

        // Creatures are always useful
        if (card.isCreature) {
            score += 2.0
            if (myCreatures == 0) score += 3.0  // first creature is critical
            // Keyword value
            val keywords = card.baseKeywords
            if (Keyword.FLYING in keywords) score += 1.0
            if (Keyword.DEATHTOUCH in keywords) score += 1.0
            if (Keyword.LIFELINK in keywords) score += 0.5
        }

        // Removal / instants are flexible
        if (card.typeLine.isInstant) score += 2.5
        if (card.typeLine.isSorcery) score += 2.0

        // Higher mana value cards are generally more powerful (but only if castable)
        if (canCastNow) score += mv * 0.3

        return score
    }

    /** Score a SearchCardInfo for library search / reorder, considering board context. */
    private fun searchCardContextualScore(
        state: GameState,
        info: SearchCardInfo?,
        playerId: EntityId
    ): Double {
        if (info == null) return 0.0
        val projected = state.projectedState

        val myLands = projected.getBattlefieldControlledBy(playerId).count { entityId ->
            state.getEntity(entityId)?.get<CardComponent>()?.isLand == true
        }
        val myCreatures = projected.getBattlefieldControlledBy(playerId).count { entityId ->
            projected.isCreature(entityId)
        }

        val isLand = info.typeLine.contains("Land", ignoreCase = true)
        val isCreature = info.typeLine.contains("Creature", ignoreCase = true)
        val isInstant = info.typeLine.contains("Instant", ignoreCase = true)

        if (isLand) {
            return when {
                myLands <= 2 -> 9.0
                myLands <= 4 -> 5.0
                else -> 1.0
            }
        }

        var score = 3.0
        if (isCreature) {
            score += 2.0
            if (myCreatures == 0) score += 3.0
        }
        if (isInstant) score += 1.0

        return score
    }

    private fun rankCardsByInfo(
        cards: List<EntityId>,
        cardInfo: Map<EntityId, SearchCardInfo>?,
        state: GameState,
        playerId: EntityId
    ): List<EntityId> {
        return cards.sortedByDescending { entityId ->
            searchCardContextualScore(state, cardInfo?.get(entityId), playerId)
        }
    }

    // ═════════════════════════════════════════════════════════════════════
    // Helpers
    // ═════════════════════════════════════════════════════════════════════

    /**
     * The scoring chokepoint every `respond*` comparison runs through.
     *
     * A candidate whose automatic resolution never finished ranks below every candidate that
     * reached a real boundary: the AI still has to answer the decision it was asked, and refusing
     * to answer at all is how a live game wedges with no backstop able to see it.
     */
    private fun evaluateResult(root: GameState, result: SimulationResult, playerId: EntityId): Double {
        if (result is SimulationResult.Illegal) return Double.NEGATIVE_INFINITY
        // Rooted: every caller compares answers to one decision taken in [root], and a term that
        // prices what a line cost (the land-sequencing refund) has to know where the line started.
        val rooted = evaluator.rootedAt(root, playerId)
        return result.scoreOrRankLast { rooted.evaluate(it, it.projectedState, playerId) }
    }

    /**
     * [evaluateResult] plus, under [informedChoices], the price of every pending "skip your next
     * draw step" marker in the result.
     *
     * The marker is the whole cost of a Fasting-style "skip your draw step; if you do, gain 2 life",
     * and a one-step simulation can't see it: the choice is made in the upkeep, the simulation
     * stops at the next quiet state — still the upkeep — and the card that would have been drawn
     * never reaches the board either branch is scored on. So the "yes" branch showed +2 life against
     * nothing, and a player stuck on two lands skipped five draws in a row. Pricing the marker as
     * the card it costs restores the trade the choice actually is. The marker on an opponent is
     * the same card from the other side, and so counts for us.
     */
    private fun evaluateChoice(root: GameState, result: SimulationResult, playerId: EntityId): Double {
        val base = evaluateResult(root, result, playerId)
        if (!informedChoices || result is SimulationResult.Illegal || base.isInfinite()) return base
        val state = result.state
        if (state.gameOver) return base
        var adjusted = base
        for (player in state.turnOrder) {
            if (state.getEntity(player)?.has<SkipDrawStepComponent>() != true) continue
            adjusted -= drawValue(state, player, playerId)
        }
        return adjusted
    }

    /**
     * What [drawer] drawing one card is worth to [viewer]: the mean evaluation change of that card
     * arriving, over a spread of [drawer]'s library.
     *
     * A spread rather than the top card on purpose — the top card is hidden even from its owner,
     * and pricing the skip by it would let the answer depend on information the player doesn't
     * have. Sampling across the library uses only the library's contents, which its owner knows.
     *
     * A drawn land the drawer has a land drop waiting for is priced **on the battlefield**, not in
     * hand. The draw step is followed by a main phase, so that land is played this turn; pricing it
     * as a card in hand charges a land-starved player the hand curve's marginal rate (0.8 at a hand
     * of five) for the very land that unlocks the hand — Fasting's game-7 victim was on one mana
     * source with two-drops stuck behind it, and that is the trade it kept getting wrong. Any other
     * card is priced in hand.
     */
    private fun drawValue(state: GameState, drawer: EntityId, viewer: EntityId): Double {
        val library = state.getZone(drawer, Zone.LIBRARY)
        if (library.isEmpty()) return 0.0
        val samples = DRAW_VALUE_SAMPLES.coerceAtMost(library.size)
        val stride = library.size.toDouble() / samples
        // Rooted at the undrawn position, so the drawn card is priced as a card and never as
        // mana the drawer's tapped lands "would have" spent on it.
        val rooted = evaluator.rootedAt(state, viewer)
        val before = rooted.evaluate(state, state.projectedState, viewer)
        val from = ZoneKey(drawer, Zone.LIBRARY)
        val dropWaiting = landDropWaiting(state, drawer)
        return (0 until samples).sumOf { i ->
            val cardId = library[(i * stride).toInt()]
            val isLand = state.getEntity(cardId)?.get<CardComponent>()?.typeLine?.isLand == true
            val drawn = if (isLand && dropWaiting) {
                state.moveToZone(cardId, from, ZoneKey(drawer, Zone.BATTLEFIELD))
                    .updateEntity(cardId) { it.with(ControllerComponent(drawer)) }
            } else {
                state.moveToZone(cardId, from, ZoneKey(drawer, Zone.HAND))
            }
            rooted.evaluate(drawn, drawn.projectedState, viewer) - before
        } / samples
    }

    /**
     * Whether [player]'s next land drop is still open and no land in hand is already queued for it.
     * Off-turn the drop resets before their next main phase, so it is open by definition.
     */
    private fun landDropWaiting(state: GameState, player: EntityId): Boolean {
        val dropOpen = state.activePlayerId != player ||
            (state.getEntity(player)?.get<LandDropsComponent>()?.remaining ?: 1) > 0
        val landInHand = state.getZone(player, Zone.HAND).any {
            state.getEntity(it)?.get<CardComponent>()?.typeLine?.isLand == true
        }
        return dropOpen && !landInHand
    }

    /**
     * The target whose simulated result scores best, with ties broken deliberately rather than by
     * list order.
     *
     * Ties are common for effects the board evaluator can't see — it has no library or graveyard
     * term, so "target player mills N" aimed at either player, or "exile target card from a
     * graveyard" aimed at either graveyard, scores identically. Breaking that tie toward the first
     * legal target is how a Screaming Swarm milled its own controller ten cards over four attacks
     * (the 2026-10-12 VOW-vs-LRW engine log). Among tied candidates the pick goes to the best
     * [libraryAndGraveyardPreference] of its result, then to [targetHeuristic], then to the earliest.
     */
    /**
     * Whether the line from [root] to [leaf] returned one of [playerId]'s own lands to their hand
     * while the other lands there already cover this turn's land drop and the next — so the land
     * can only come back by pushing every later land drop back a turn. [AiProfile.surplusAwareLands].
     *
     * A static evaluation sees that line lose one land for one turn; it actually loses a land drop
     * for the rest of the game. 2026-10-12 AI-vs-AI logs (`live`), game 2 turn 9: Mirkwood
     * Nurturer's "return up to one other target permanent you control … if you do, put a +1/+1
     * counter on this creature" sent the AI's own tapped Plains back with Hobbit Hole and Forest in
     * hand. The evaluator put that pick 2.9 above skipping — the counter alone outscores a fifth land
     * on its scale — so this is a rule, not a re-weighting. A bounce that is free (no other land in
     * hand, or one with this turn's drop still unused) is left to the evaluator.
     */
    private fun strandsALand(root: GameState, leaf: GameState, playerId: EntityId): Boolean {
        if (!surplusAwareLands) return false
        val leafHand = leaf.getZone(playerId, Zone.HAND).toSet()
        if (leafHand.isEmpty()) return false
        val projected = root.projectedState
        val returned = projected.getBattlefieldControlledBy(playerId)
            .any { it in leafHand && projected.hasType(it, "LAND") }
        return returned && CardAdvantage.surplusLands(leaf, playerId, lookahead = 1) > 0
    }

    /**
     * "You may choose new targets for it" on an object already on the stack (Lightning Storm's own
     * ability), one slot at a time with the current target among the options: each is played out,
     * since how much the object does by now decides between lethal and a creature. The current
     * target and every player are always tried; permanents up to the budget.
     */
    private fun respondOptionalRetarget(
        state: GameState,
        decision: SelectCardsDecision,
        playerId: EntityId,
        retarget: ContestedRetargetContinuation,
    ): DecisionResponse {
        val current = ContestedRetargetLogic.entityIdOf(retarget.originalTargets[retarget.currentSlot])
        val polarity = spellRedirect.polarityOf(state, retarget.stackObjectId, retarget.currentSlot)
        val heuristic: (EntityId) -> Double =
            if (polarity == TargetPolarity.BENEFICIAL) { id -> beneficialTargetHeuristic(state, id, playerId) }
            else { id -> harmfulTargetHeuristic(state, id, playerId) }
        val limit = budgetPolicy.budgetForDecision(state, playerId).allowances.targetCandidates
        val permanents = TargetSelection.simulationCandidates(
            state, decision.options.filter { it !in state.turnOrder }.sortedByDescending(heuristic), limit, playerId, polarity,
        )
        val candidates = (decision.options.filter { it == current || it in state.turnOrder } + permanents).distinct()
        val best = pickBestBySimulation(
            state, candidates, playerId, heuristic = heuristic, beneficial = polarity == TargetPolarity.BENEFICIAL,
        ) { CardsSelectedResponse(decision.id, listOf(it)) }
        return CardsSelectedResponse(decision.id, listOf(best))
    }

    private fun pickBestBySimulation(
        state: GameState,
        candidates: List<EntityId>,
        playerId: EntityId,
        /** A candidate whose result this accepts ranks last, whatever it scores. */
        reject: (SimulationResult) -> Boolean = { false },
        /** The last tie-break between equally scored candidates. */
        heuristic: (EntityId) -> Double = { targetHeuristic(state, it, playerId) },
        /**
         * The slot hands its target a gift ([TargetPolarity.BENEFICIAL]): only then does the
         * [wastesExpiringGrant] tie-break apply. A harmful or unknown end-of-turn effect (a -X/-X,
         * a "can't block") is one we would rather land where no fight needs that creature.
         */
        beneficial: Boolean = false,
        buildResponse: (EntityId) -> DecisionResponse
    ): EntityId {
        val scored = candidates.map { candidate ->
            val result = simulator.simulateDecision(state, buildResponse(candidate))
            val score = if (reject(result)) Double.NEGATIVE_INFINITY else evaluateResult(state, result, playerId)
            Triple(candidate, result, score)
        }
        val top = scored.maxOfOrNull { it.third } ?: return candidates.first()
        if (top == Double.NEGATIVE_INFINITY) return candidates.first()
        val tolerance = TIE_EPSILON * maxOf(1.0, kotlin.math.abs(top))
        val tied = scored.filter { (_, _, score) -> score == top || top - score <= tolerance }
        if (tied.size == 1) return tied.single().first
        return tied.maxWith(
            compareBy<Triple<EntityId, SimulationResult, Double>>(
                { libraryAndGraveyardPreference(state, it.second.state, playerId) },
                { !beneficial || !wastesExpiringGrant(state, it.second.state, playerId) },
                { heuristic(it.first) },
            )
        ).first
    }

    /**
     * What the library and graveyard changes between [root] and [result] are worth to [playerId] —
     * the term the board evaluator lacks, used only to break ties between otherwise equal answers.
     *
     * Per player, it reads cards **milled** (moved from library to graveyard) and cards **removed
     * from the graveyard** (exiled, shuffled away):
     *
     *  - Milling an opponent is mildly good, and strongly good once their library is near empty —
     *    unless their deck feeds on its graveyard ([GraveyardSynergy]) and decking is still far off,
     *    in which case it is a gift.
     *  - Milling yourself is good only when your deck feeds on its graveyard *and* your library stays
     *    above [SAFE_LIBRARY_SIZE]; otherwise it is lost cards. It outbids a routine opponent mill,
     *    never one that threatens to deck them.
     *  - Emptying an opponent's graveyard is good (more so against a graveyard deck); emptying your
     *    own is a small loss, a large one when your deck uses it.
     */
    private fun libraryAndGraveyardPreference(root: GameState, result: GameState, playerId: EntityId): Double {
        var value = 0.0
        for (player in root.turnOrder) {
            val libraryBefore = root.getZone(player, Zone.LIBRARY)
            val libraryAfter = result.getZone(player, Zone.LIBRARY)
            val graveyardBefore = root.getZone(player, Zone.GRAVEYARD)
            val graveyardAfter = result.getZone(player, Zone.GRAVEYARD).toSet()
            val milled = libraryBefore.count { it in graveyardAfter }
            val removed = graveyardBefore.count { it !in graveyardAfter }
            if (milled == 0 && removed == 0) continue
            val synergy = GraveyardSynergy.benefitsFromGraveyard(root, player, simulator.cardRegistry)
            val nearDecked = libraryAfter.size <= NEAR_DECKED_LIBRARY_SIZE
            if (player == playerId) {
                val millValue = if (synergy && libraryAfter.size >= SAFE_LIBRARY_SIZE) SELF_MILL_PAYOFF else -SELF_MILL_COST
                value += milled * millValue - removed * (if (synergy) GRAVEYARD_LOSS_SYNERGY else GRAVEYARD_LOSS_PLAIN)
            } else if (root.isOpponentTo(player, playerId)) {
                val millValue = when {
                    nearDecked -> OPPONENT_MILL_NEAR_DECKED
                    synergy -> -SELF_MILL_PAYOFF
                    else -> OPPONENT_MILL
                }
                value += milled * millValue + removed * (if (synergy) GRAVEYARD_LOSS_SYNERGY else GRAVEYARD_LOSS_PLAIN)
            }
        }
        return value
    }

    /**
     * The cheapest *complete* answer to [decision]: every declared requirement filled to its
     * minimum from the targets that are legal for it, optional ones left empty.
     *
     * Completeness is the point. `DecisionValidators.validateTargets` rejects a response that omits
     * a mandatory requirement, so a partial map is not a weaker answer but an illegal one — which
     * is why this doubles as the fixed background a per-requirement probe varies one slot against.
     */
    internal fun minimalCompleteSelection(decision: ChooseTargetsDecision): Map<Int, List<EntityId>> =
        decision.minimalSelection()

    private fun cancelOrFirst(decision: ChooseTargetsDecision): DecisionResponse {
        if (decision.canCancel) return CancelDecisionResponse(decision.id)
        val selected = minimalCompleteSelection(decision)
        return TargetsResponse(decision.id, selected)
    }

    private fun isOpponentCreature(state: GameState, entityId: EntityId, playerId: EntityId): Boolean {
        val controller = state.projectedState.getController(entityId) ?: return false
        return controller != playerId && state.projectedState.isCreature(entityId)
    }

    private fun creatureKillValue(state: GameState, entityId: EntityId): Double {
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return 0.0
        return BoardPresence.permanentValue(state, state.projectedState, entityId, card, intents)
    }

    private companion object {
        /** Priorities and decisions one combat may take to play out before [combatPlayedOut] gives up. */
        const val MAX_COMBAT_STEPS = 50

        /** Score movement below this is the evaluation not seeing a proliferate recipient. */
        const val PROLIFERATE_EPSILON = 1e-6

        /**
         * The evaluator's points per [CardSelectionValue] point, for [returnedCardsGain]: an average
         * spell scores about six there and is worth about two points in a hand of a few cards.
         */
        const val RETURNED_CARD_WEIGHT = 0.3

        /** How much better than the permanent sacrificed the card it returns must be ([sacrificeTradesUp]). */
        const val SACRIFICE_TRADE_FACTOR = 2.0

        /** Puts a card with a graveyard ability ahead of any other when one is to be exiled. */
        const val WORKS_FROM_GRAVEYARD = 100.0

        /** The most individual card choices to simulate, in addition to declining. */
        const val PICK_SIMULATION_CAP = 8

        /** How a script names "the mana value of the chosen card" (see [usesOfPickLater]). */
        const val STORED_MANA_VALUE = "StoredCardManaValue"

        /**
         * The most budget-modal spends simulated one by one. A five-pawprint Season with {P},
         * {P}{P} and {P}{P}{P} modes has 16; a wider budget falls back to cheapest-first.
         */
        const val MAX_BUDGET_SPENDS = 40

        /**
         * An option list longer than this is open-ended — every creature type, every card name —
         * and is shortlisted from the cards in the game rather than simulated entry by entry. Well
         * above any closed list the engine offers (five colours, five land types, a card's modes).
         */
        const val OPEN_LIST_THRESHOLD = 16

        /** An option that adds exactly the mana it shows. */
        val ADDS_MANA_OPTION = Regex("Add (\\{[WUBRGC]})+")

        /** Names or creature types simulated per side of an open-ended list. */
        const val OPEN_LIST_CANDIDATES_PER_SIDE = 3

        /** A library this size or smaller after a mill is close enough to decking to aim for. */
        const val NEAR_DECKED_LIBRARY_SIZE = 8

        /** The smallest library a graveyard deck will mill itself down to. */
        const val SAFE_LIBRARY_SIZE = 15

        /** Per card: milling a graveyard deck's own library (outbids [OPPONENT_MILL]). */
        const val SELF_MILL_PAYOFF = 0.5

        /** Per card: milling your own library with no use for the graveyard. */
        const val SELF_MILL_COST = 0.5

        /** Per card: milling an opponent whose library is not yet in danger. */
        const val OPPONENT_MILL = 0.25

        /** Per card: milling an opponent close to decking. */
        const val OPPONENT_MILL_NEAR_DECKED = 2.0

        /** Per card leaving a graveyard: the owner uses its graveyard / does not. */
        const val GRAVEYARD_LOSS_SYNERGY = 1.0
        const val GRAVEYARD_LOSS_PLAIN = 0.25

        /** Relative score difference treated as a tie: identical boards, up to summation order. */
        const val TIE_EPSILON = 1e-9

        /** Library cards averaged to price one draw. */
        const val DRAW_VALUE_SAMPLES = 5

        /**
         * [CardSelectionValue] below which a scried / surveiled card is not worth drawing. A spell
         * castable within a turn or two scores well above it; a land with six or more already
         * coming (1.5 or less) and a spell several land draws away fall below it.
         */
        const val LOOK_KEEP_THRESHOLD = 2.0

        /** Where a card that leaves a hand is lost to its owner ([selectionFate]). */
        private val LOSS_ZONES = setOf(Zone.GRAVEYARD, Zone.EXILE, Zone.LIBRARY)

        val CREATURE_TYPES_LOWER: Set<String> = Subtype.ALL_CREATURE_TYPES.mapTo(HashSet()) { it.lowercase() }
    }
}
