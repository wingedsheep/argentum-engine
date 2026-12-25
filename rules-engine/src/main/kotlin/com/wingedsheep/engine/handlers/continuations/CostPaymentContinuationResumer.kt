package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.OrderedResponse
import com.wingedsheep.engine.mechanics.cost.PutOnLibraryCost
import com.wingedsheep.engine.mechanics.cost.SharedCreatureTypeTapCost
import com.wingedsheep.engine.core.suspendForDecision
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.CostPaymentContinuation
import com.wingedsheep.engine.core.CostPaymentManaSelectionContinuation
import com.wingedsheep.engine.core.CostPaymentMillOrderContinuation
import com.wingedsheep.engine.core.ChooseOptionDecision
import com.wingedsheep.engine.handlers.effects.library.KeywordActionAmountModifier
import com.wingedsheep.engine.core.DecisionContext
import com.wingedsheep.engine.core.DecisionPhase
import com.wingedsheep.engine.core.ManaSourcesSelectedResponse
import com.wingedsheep.engine.mechanics.mana.ManaPaymentWindow
import com.wingedsheep.engine.core.DecisionResponse
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.OptionChosenResponse
import com.wingedsheep.engine.core.YesNoResponse
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.engine.mechanics.cost.CostPaymentContext
import com.wingedsheep.engine.mechanics.cost.CostPaymentService
import com.wingedsheep.engine.mechanics.cost.PaymentResult
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.core.Outcome

/**
 * Resumer for [CostPaymentContinuation] — the single resume path for every [PayCost] variant paid
 * through [CostPaymentService].
 *
 * It reads the player's response (yes/no, card selection, or option pick depending on the cost
 * shape), decides paid vs. declined, delegates the actual mutation to
 * [CostPaymentService.performPayment], then runs the continuation's `onPaid` / `onDeclined` follow-up
 * and chains via `checkForMore` so any caller-pushed frame beneath resumes too.
 */
class CostPaymentContinuationResumer(
    private val services: EngineServices
) : ContinuationResumerModule {

    private val paymentService get() = services.costPaymentService

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(CostPaymentContinuation::class, ::resume),
        resumer(CostPaymentManaSelectionContinuation::class, ::resumeManaSelection),
        resumer(CostPaymentMillOrderContinuation::class, ::resumeMillOrder)
    )

    fun resume(
        state: GameState,
        continuation: CostPaymentContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult = when (val cost = continuation.cost) {
        is PayCost.Choice -> resumeChoice(state, continuation, cost, response, checkForMore)
        // Resolved away before the frame is built; should never reach the resumer.
        is PayCost.OwnManaCost ->
            ExecutionResult.error(state, "OwnManaCost should have been resolved before payment")
        // Lowered to a concrete PayLife before the frame is built; should never reach the resumer.
        is PayCost.DynamicLife ->
            ExecutionResult.error(state, "DynamicLife should have been resolved before payment")
        is PayCost.Atom -> when (val atom = cost.atom) {
            // Yes/no costs: mana, life, mill (the milled cards are the top of the library, so
            // there is nothing to select), and random discard.
            is CostAtom.PayPlayerCounters, is CostAtom.Mana, is CostAtom.PayLife, is CostAtom.Mill,
            // Exiling the top N takes no selection either, for the same reason Mill doesn't.
            is CostAtom.ExileTopOfLibrary,
            // Discarding the whole hand takes no selection — every card goes.
            is CostAtom.DiscardHand ->
                resumeYesNo(state, continuation, cost, response, checkForMore)
            is CostAtom.Discard ->
                if (atom.random) resumeYesNo(state, continuation, cost, response, checkForMore)
                else resumeSelection(state, continuation, cost, response, checkForMore)
            // Selection costs.
            is CostAtom.ExileFrom, is CostAtom.RevealFromHand, is CostAtom.Sacrifice,
            is CostAtom.PutOnLibrary,
            is CostAtom.ReturnToHand, is CostAtom.TapPermanents,
            // Collect evidence is a selection cost too — the sum gate rides on the decision's
            // `minTotalManaValue`, so resuming it is the ordinary selection path.
            is CostAtom.CollectEvidence,
            // Never reaches a PayCost prompt (canPayCost reports it unpayable), but it is the same
            // sum-gated selection shape if one is ever built.
            is CostAtom.ExileFromGraveyardForTotal ->
                resumeSelection(state, continuation, cost, response, checkForMore)
            is CostAtom.RemoveCounters ->
                if (atom.self || atom.counterType == null) {
                    resumeYesNo(state, continuation, cost, response, checkForMore)
                } else {
                    resumeSelection(state, continuation, cost, response, checkForMore)
                }
            // Ability-scoped only; never reaches a PayCost prompt, but it is a yes/no shape
            // (nothing to select) if one is ever built.
            is CostAtom.PutCountersOnSelf ->
                resumeYesNo(state, continuation, cost, response, checkForMore)
            // Selected-permanent counter placement — one permanent chosen on the battlefield.
            is CostAtom.PutCountersOnPermanent ->
                resumeSelection(state, continuation, cost, response, checkForMore)
            // Ability-scoped only (it reads a note on the source permanent), and it takes no
            // selection — never reaches a PayCost prompt.
            is CostAtom.RevealChosenOpponent, is CostAtom.RevealNotedCreatureType ->
                resumeYesNo(state, continuation, cost, response, checkForMore)
            // Ability-scoped only (it reads the source's own attachment), and it takes no
            // selection — never reaches a PayCost prompt.
            is CostAtom.Unattach ->
                resumeYesNo(state, continuation, cost, response, checkForMore)
            // PayOrSuffer reports it unpayable, so it never reaches a PayCost prompt — but it takes
            // no selection, so the yes/no path is the right one if it ever does.
            is CostAtom.SacrificeAll ->
                resumeYesNo(state, continuation, cost, response, checkForMore)
            // VariablePermanents is an activated-ability-only cost, never a PayCost — unreachable here.
            is CostAtom.VariablePermanents ->
                ExecutionResult.error(state, "VariablePermanents is not a payable cost in this context")
        }
    }

    private fun resumeYesNo(
        state: GameState,
        continuation: CostPaymentContinuation,
        cost: PayCost,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is YesNoResponse) {
            return ExecutionResult.error(state, "Expected yes/no response for cost payment")
        }
        if (!response.choice) return declined(state, continuation, checkForMore)

        // A mana cost gets a second step: which sources to tap. Ward and "counter unless you pay"
        // have always worked this way; going straight to the solver here meant the payer couldn't
        // choose, and couldn't activate a mana ability to cover a cost the solver can't auto-tap
        // (CR 605.3a — see [ManaPaymentWindow]).
        manaSourceWindow(state, continuation, cost)?.let { return it }
        // A mill whose replacements' order changes the count gets a second step too: the payer
        // picks the order (CR 616.1).
        millOrderStep(state, continuation, cost)?.let { return it }

        val execution = paymentService.performPayment(state, continuation.payerId, cost, continuation.sourceId, emptyMap())
        // A defensive payment failure (e.g. mana solve came up short) falls through to declined.
        return if (execution.success) paid(execution.state, execution.events, continuation, checkForMore)
        else declined(state, continuation, checkForMore)
    }

    /**
     * Raises the mana-source window for a [cost] the payer just agreed to, or returns null when the
     * cost isn't mana or their floating mana already covers it (nothing to choose).
     */
    private fun manaSourceWindow(
        state: GameState,
        continuation: CostPaymentContinuation,
        cost: PayCost
    ): ExecutionResult? {
        val manaCost = ((cost as? PayCost.Atom)?.atom as? CostAtom.Mana)?.cost ?: return null
        if (ManaPaymentWindow.floatingManaCovers(state, continuation.payerId, manaCost)) return null

        return state.suspendForDecision(
            question = { decisionId -> ManaPaymentWindow.buildDecision(
                state = state,
                playerId = continuation.payerId,
                cost = manaCost,
                decisionId = decisionId,
                prompt = "Pay $manaCost",
                context = DecisionContext(
                    sourceId = continuation.sourceId,
                    sourceName = continuation.sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                canDecline = true,
                manaSolver = services.manaSolver
            ) },
            answer = { decision -> CostPaymentManaSelectionContinuation(
                inner = continuation,
                manaCost = manaCost,
                availableSources = decision.availableSources
        ) },
        )
    }

    /**
     * Asks the payer which order their mill replacements apply in when it changes how many cards a
     * mill [cost] they just agreed to pay mills, or null when the cost isn't a mill or no order
     * matters.
     */
    private fun millOrderStep(state: GameState, continuation: CostPaymentContinuation, cost: PayCost): ExecutionResult? {
        val outcomes = paymentService.millOrderOutcomes(state, continuation.payerId, cost) ?: return null
        val action = KeywordActionAmountModifier.Action.MILL
        return state.suspendForDecision(
            question = { decisionId -> ChooseOptionDecision(
                id = decisionId,
                playerId = continuation.payerId,
                prompt = KeywordActionAmountModifier.prompt(action),
                context = DecisionContext(
                    sourceId = continuation.sourceId,
                    sourceName = continuation.sourceName,
                    phase = DecisionPhase.RESOLUTION
                ),
                options = KeywordActionAmountModifier.optionLabels(action, outcomes),
            ) },
            answer = CostPaymentMillOrderContinuation(continuation, outcomes.map { it.count }),
        )
    }

    /** Pays the mill cost [millOrderStep] interrupted with the count the payer picked. */
    private fun resumeMillOrder(
        state: GameState,
        continuation: CostPaymentMillOrderContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse || response.optionIndex !in continuation.counts.indices) {
            return ExecutionResult.error(state, "Expected a mill replacement-order choice")
        }
        val inner = continuation.inner
        val execution = paymentService.performPayment(
            state, inner.payerId, inner.cost, inner.sourceId, emptyMap(),
            millCount = continuation.counts[response.optionIndex]
        )
        return if (execution.success) paid(execution.state, execution.events, inner, checkForMore)
        else declined(state, inner, checkForMore)
    }

    /**
     * Applies the payer's source picks, then finishes the payment [manaSourceWindow] interrupted.
     * Declining here is the same outcome as answering "no" to the original prompt.
     */
    private fun resumeManaSelection(
        state: GameState,
        continuation: CostPaymentManaSelectionContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is ManaSourcesSelectedResponse) {
            return ExecutionResult.error(state, "Expected mana sources selected response for cost payment")
        }
        val inner = continuation.inner
        val floated = ManaPaymentWindow.floatSelectedMana(
            services.zones,
            state, inner.payerId, continuation.manaCost, response, continuation.availableSources, services
        )
        if (!floated.paid && ManaPaymentWindow.isHandPicked(response)) {
            return ExecutionResult.error(state, "Selected sources cannot pay the cost")
        }
        if (!floated.paid) return declined(floated.state, inner, checkForMore)

        val execution = paymentService.performPayment(
            floated.state, inner.payerId, inner.cost, inner.sourceId, emptyMap()
        )
        return if (execution.success) {
            paid(execution.state, floated.events + execution.events, inner, checkForMore)
        } else if (ManaPaymentWindow.isHandPicked(response)) {
            ExecutionResult.error(state, "Selected sources cannot pay the cost")
        } else {
            declined(floated.state, inner, checkForMore)
        }
    }

    private fun resumeSelection(
        state: GameState,
        continuation: CostPaymentContinuation,
        cost: PayCost,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val atom = (cost as? PayCost.Atom)?.atom
        if (atom is CostAtom.PutOnLibrary && response is OrderedResponse) {
            val ordered = PutOnLibraryCost.placementOrder(response.orderedObjects, atom.placement)
            val result = paymentService.performPayment(
                state, continuation.payerId, cost, continuation.sourceId, ordered.associateWith { 1 }
            )
            return if (result.success) paid(result.state, result.events, continuation, checkForMore)
            else declined(state, continuation, checkForMore)
        }
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card-selection response for cost payment")
        }
        val selected = response.selectedCards.groupingBy { it }.eachCount()
        val selectedCount = if (atom is CostAtom.RemoveCounters && atom.counterType != null) {
            selected.values.sum()
        } else {
            response.selectedCards.size
        }
        if (selectedCount < paymentService.requiredCount(cost)) {
            return declined(state, continuation, checkForMore)
        }
        if (atom is CostAtom.PutOnLibrary && atom.count > 1) {
            return PutOnLibraryCost.order(
                state, continuation.payerId, DecisionContext(continuation.sourceId, continuation.sourceName),
                response.selectedCards, atom.placement, continuation
            )
        }
        // No domain re-check here: `DecisionValidators.validateSelectCards` already rejects anything
        // outside the decision's `options`, and those options come from
        // `CostPaymentService.selectionCandidates` — the same source-relative rule affordability
        // counted. So a pick outside the domain (the source itself under an `excludeSelf` cost)
        // never reaches this payment.
        // "Sacrifice N ... with different names" — reject selections that repeat a name (CR 601.2g costs
        // must be paid in full and legally). The chosen permanents must be pairwise distinctly named.
        val distinctNames = (atom as? CostAtom.Sacrifice)?.distinctNames == true ||
            (atom as? CostAtom.ExileFrom)?.distinctNames == true
        if (distinctNames && !CostPaymentService.allDistinctNames(state, response.selectedCards)
        ) {
            return declined(state, continuation, checkForMore)
        }
        // "Tap two untapped creatures you control that share a creature type" — same shape.
        if (atom is CostAtom.TapPermanents &&
            !SharedCreatureTypeTapCost.satisfiedBy(state, atom, response.selectedCards)
        ) {
            return declined(state, continuation, checkForMore)
        }
        val execution = paymentService.performPayment(state, continuation.payerId, cost, continuation.sourceId, selected)
        return if (execution.success) paid(execution.state, execution.events, continuation, checkForMore)
        else declined(state, continuation, checkForMore)
    }

    private fun resumeChoice(
        state: GameState,
        continuation: CostPaymentContinuation,
        cost: PayCost.Choice,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is OptionChosenResponse) {
            return ExecutionResult.error(state, "Expected option-choice response for cost payment")
        }
        // The trailing option (index == options.size) declines.
        if (response.optionIndex >= cost.options.size) {
            return declined(state, continuation, checkForMore)
        }
        // Re-enter the service with the chosen sub-cost, carrying the same follow-up. It pushes a
        // fresh CostPaymentContinuation and pauses again — handling a sub-cost that itself needs input.
        val chosen = cost.options[response.optionIndex]
        // A {0} leg (a FreeKeywordCosts waiver: "Pay {0}") has nothing to pay and nothing left to
        // confirm — picking it is paying it.
        if (com.wingedsheep.engine.mechanics.cost.isFreeManaPayment(chosen)) return paid(state, emptyList(), continuation, checkForMore)
        val result = paymentService.pay(state, continuation.payerId, chosen, continuation.sourceId, contextOf(continuation))
        return when (result) {
            is PaymentResult.Pending -> ExecutionResult.propagatePause(result.state, result.events)
            // canAfford was checked when building the option list, so a sub-cost should be payable;
            // treat any unexpected non-pending result as a decline so the punisher branch still runs.
            else -> declined(result.state, continuation, checkForMore)
        }
    }

    private fun paid(
        state: GameState,
        priorEvents: List<GameEvent>,
        continuation: CostPaymentContinuation,
        checkForMore: CheckForMore
    ): ExecutionResult = runFollowup(state, priorEvents, continuation.onPaid, continuation, checkForMore)

    private fun declined(
        state: GameState,
        continuation: CostPaymentContinuation,
        checkForMore: CheckForMore
    ): ExecutionResult = runFollowup(state, emptyList(), continuation.onDeclined, continuation, checkForMore)

    private fun runFollowup(
        state: GameState,
        priorEvents: List<GameEvent>,
        followup: Effect?,
        continuation: CostPaymentContinuation,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (followup == null) return checkForMore(state, priorEvents)
        val result = services.effectExecutorRegistry
            .execute(state, followup, effectContext(state, continuation).authorizeObjectMoves(priorEvents))
            .toExecutionResult()
        val allEvents = priorEvents + result.events
        return if (result.outcome is Outcome.Paused) {
            ExecutionResult.propagatePause(result.state, allEvents)
        } else {
            checkForMore(result.state, allEvents)
        }
    }

    private fun effectContext(state: GameState, continuation: CostPaymentContinuation): EffectContext =
        continuation.effectContext ?: EffectContext(
            sourceId = continuation.sourceId,
            objectReferences = continuation.objectReferences,
            controllerId = continuation.payerId,
            targets = continuation.targets,
            pipeline = PipelineState(
                namedTargets = continuation.namedTargets,
                storedCollections = continuation.storedCollections
            )
        )

    private fun contextOf(continuation: CostPaymentContinuation): CostPaymentContext =
        CostPaymentContext(
            objectReferences = continuation.objectReferences,
            onPaid = continuation.onPaid,
            onDeclined = continuation.onDeclined,
            targets = continuation.targets,
            namedTargets = continuation.namedTargets,
            storedCollections = continuation.storedCollections,
            effectContext = continuation.effectContext,
            consequence = continuation.consequence,
        )
}
