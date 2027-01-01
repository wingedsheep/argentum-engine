package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.AdditionalCostPayment

class DiscardAndDrawContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices
) : ContinuationResumerModule {

    private val cycleCardHandler:
        com.wingedsheep.engine.handlers.actions.ability.CycleCardHandler by lazy {
            com.wingedsheep.engine.handlers.actions.ability.CycleCardHandler.create(services)
        }

    private val typecycleCardHandler:
        com.wingedsheep.engine.handlers.actions.ability.TypecycleCardHandler by lazy {
            com.wingedsheep.engine.handlers.actions.ability.TypecycleCardHandler.create(services)
        }

    private val suspendHandler:
        com.wingedsheep.engine.handlers.actions.ability.SuspendCardFromHandHandler by lazy {
            com.wingedsheep.engine.handlers.actions.ability.SuspendCardFromHandHandler.create(services)
        }

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(HandSizeDiscardContinuation::class, ::resumeHandSizeDiscard),
        resumer(CycleCardChooseXContinuation::class, ::resumeCycleCardChooseX),
        resumer(SuspendCardChooseXContinuation::class, ::resumeSuspendCardChooseX),
        resumer(CycleCardSacrificeContinuation::class, ::resumeCycleCardSacrifice)
    )

    /**
     * Resume a cycling action once the player has announced X for an `{X}` cycling cost
     * (CR 107.3a) — Webstrike Elite's "Cycling {X}{G}{G}". Re-enter the handler with X bound; the
     * cost is then paid for that amount and the cycle proceeds normally. No follow-up decision —
     * paying the mana is automatic.
     */
    fun resumeCycleCardChooseX(
        state: GameState,
        continuation: CycleCardChooseXContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for cycling X choice")
        }
        val chosenX = response.number.coerceAtLeast(0)
        val result = cycleCardHandler.execute(state, continuation.action.copy(xValue = chosenX))
        return if (result.outcome is Outcome.Paused || result.error != null) result
        else checkForMore(result.newState, result.events)
    }

    /**
     * Resume a "Suspend X—{X}…" special action once the player has announced X (CR 107.3d): re-enter
     * the handler with X bound, which pays the cost and exiles the card with X time counters.
     */
    fun resumeSuspendCardChooseX(
        state: GameState,
        continuation: SuspendCardChooseXContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is NumberChosenResponse) {
            return ExecutionResult.error(state, "Expected number response for suspend X choice")
        }
        val result = suspendHandler.execute(state, continuation.action.copy(xValue = response.number))
        return if (result.outcome is Outcome.Paused || result.error != null) result
        else checkForMore(result.newState, result.events)
    }

    /** Re-enter a cycling action with the permanents picked for its sacrifice cost (Edge of Autumn). */
    fun resumeCycleCardSacrifice(
        state: GameState,
        continuation: CycleCardSacrificeContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for cycling sacrifice cost")
        }
        val chosen = response.selectedCards.distinct()
        if (chosen.size != continuation.count || chosen.any { it !in continuation.candidates }) {
            return ExecutionResult.error(state, "Invalid sacrifice selection for cycling")
        }
        fun paid(payment: AdditionalCostPayment?) = (payment ?: AdditionalCostPayment()).copy(sacrificedPermanents = chosen)
        val result = when (val action = continuation.action) {
            is CycleCard -> cycleCardHandler.execute(state, action.copy(costPayment = paid(action.costPayment)))
            is TypecycleCard -> typecycleCardHandler.execute(state, action.copy(costPayment = paid(action.costPayment)))
            else -> return ExecutionResult.error(state, "A cycling sacrifice can only pay for a cycling action")
        }
        return if (result.outcome is Outcome.Paused || result.error != null) result
        else checkForMore(result.newState, result.events)
    }

    fun resumeHandSizeDiscard(
        state: GameState,
        continuation: HandSizeDiscardContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for hand size discard")
        }

        val result = services.zones.discardCards(state, continuation.playerId, response.selectedCards)
        // The hand-size discard (CR 514.1) interrupted the cleanup step: performCleanupStep
        // early-returned to ask for this discard before performing the CR 514.2 turn-based
        // actions. Finish them now — otherwise marked damage (notably deathtouch damage that an
        // expiring "until end of turn" indestructible had suppressed) persists into the next turn
        // and kills the creature on the following turn's state-based-action check.
        // The settle after this answer finishes the step (CR 514.3a): if the discard triggered
        // anything, the active player receives priority in this cleanup step; otherwise the turn ends.
        val cleanedState = CleanupPhaseManager.applyCleanupTurnBasedActions(result.state, services.cardRegistry)
        val finished = services.turnManager.finishCleanupStepActions(cleanedState)
        if (finished.error != null) return finished
        return checkForMore(finished.newState, result.events + finished.events)
    }

}
