package com.wingedsheep.engine.handlers.continuations

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.DecisionHandler
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.player.OpenLifeBidLogic
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.Effect

class CardSpecificContinuationResumer(
    private val services: com.wingedsheep.engine.core.EngineServices
) : ContinuationResumerModule {

    override fun resumers(): List<ContinuationResumer<*>> = listOf(
        resumer(SecretChoiceContinuation::class, ::resumeSecretChoice),
        resumer(OpenLifeBidContinuation::class, ::resumeOpenLifeBid),
        resumer(ContestedRetargetContinuation::class, ::resumeContestedRetarget)
    )

    /**
     * Resume a chosen player's retargeting of a contested spell/ability (Psychic Battle's reveal
     * winner). Applies the chosen target for the current slot, then continues with the remaining slots.
     */
    fun resumeContestedRetarget(
        state: GameState,
        continuation: ContestedRetargetContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        if (response !is CardsSelectedResponse) {
            return ExecutionResult.error(state, "Expected card selection response for contested retarget")
        }
        val current = continuation.originalTargets.getOrNull(continuation.currentSlot)
            ?: return checkForMore(state, emptyList())
        val selectedId = response.selectedCards.firstOrNull()
        if (selectedId == null && continuation.allOrNone) return checkForMore(state, emptyList())
        val chosenTarget = if (selectedId == null) {
            current
        } else {
            com.wingedsheep.engine.handlers.effects.stack.ContestedRetargetLogic
                .rebuildTarget(state, selectedId, current.takeUnless { continuation.allOrNone })
        }

        val result = com.wingedsheep.engine.handlers.effects.stack.ContestedRetargetLogic.advance(
            state = state,
            stackObjectId = continuation.stackObjectId,
            chooserId = continuation.chooserId,
            ownerControllerId = continuation.ownerControllerId,
            perSlotRequirements = continuation.perSlotRequirements,
            originalTargets = continuation.originalTargets,
            newTargets = continuation.newTargets + chosenTarget,
            startSlot = continuation.currentSlot + 1,
            allOrNone = continuation.allOrNone,
            sourceId = continuation.sourceId,
            targetFinder = services.targetFinder
        )
        return if (result.pendingDecision != null) {
            result.toExecutionResult()
        } else {
            checkForMore(result.state, result.events)
        }
    }

    fun resumeOpenLifeBid(
        state: GameState,
        continuation: OpenLifeBidContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val executeEffect = { s: GameState, e: Effect, c: EffectContext ->
            services.effectExecutorRegistry.execute(s, e, c)
        }

        val context = (continuation.effectContext ?: EffectContext(
            sourceId = continuation.sourceId, controllerId = continuation.casterId, targets = continuation.targets
        )).copy(objectReferences = continuation.objectReferences)

        val updated = when (continuation.stage) {
            OpenLifeBidStage.AWAITING_TOP_DECISION -> {
                if (response !is YesNoResponse) {
                    return ExecutionResult.error(state, "Expected yes/no response for life bid")
                }
                if (response.choice) return OpenLifeBidLogic.askAmount(state, continuation)
                continuation
            }
            OpenLifeBidStage.AWAITING_BID_AMOUNT -> {
                val opening = continuation.bidderToAsk == continuation.highBidder
                val minimum = if (opening) 0 else continuation.highBid + 1
                if (response !is NumberChosenResponse || response.number < minimum) {
                    return ExecutionResult.error(state, "Expected a bid higher than the previous bid")
                }
                continuation.copy(highBidder = continuation.bidderToAsk, highBid = response.number)
            }
        }
        val result = OpenLifeBidLogic.advance(state, updated, executeEffect, context)
        return if (result.error != null || result.pendingDecision != null) result
        else checkForMore(result.state, result.events)
    }

    fun resumeSecretChoice(
        state: GameState,
        continuation: SecretChoiceContinuation,
        response: DecisionResponse,
        checkForMore: CheckForMore
    ): ExecutionResult {
        val result = com.wingedsheep.engine.handlers.effects.player.SecretChoiceLogic.resume(
            state, continuation, response, services.predicateEvaluator.amounts
        )
        return if (result.error != null || result.pendingDecision != null) result
        else checkForMore(result.state, result.events)
    }
}
