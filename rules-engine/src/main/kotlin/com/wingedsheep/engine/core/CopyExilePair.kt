package com.wingedsheep.engine.core

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CopyEntryCounters
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.Serializable

/**
 * Choose the two cards by role, without moving anything until both have been chosen.
 * Declining the initial choice uses the ordinary declined-copy path. On acceptance the
 * next answer is mandatory and the original choice is no longer among its options.
 */
@Serializable
data class CopyExilePair(
    val rider: CopyEntryCounters,
    val controller: EntityId,
    val context: DecisionContext,
    val options: List<EntityId>,
    val copied: EntityId? = null,
) {
    fun advance(
        services: EngineServices,
        state: GameState,
        response: CardsSelectedResponse,
        askAgain: (CopyExilePair) -> AnswerContinuation,
        finish: (GameState, CardsSelectedResponse, CopyEntryCounters) -> ExecutionResult,
    ): ExecutionResult? {
        if (copied == null && response.selectedCards.isEmpty()) return null
        val chosen = response.selectedCards.singleOrNull()?.takeIf { it in options && it != copied }
            ?: return ExecutionResult.error(state, "Choose a different card from a graveyard")
        if (copied == null) {
            return state.suspendForDecision({ id ->
                SelectCardsDecision(
                    id = id, playerId = controller, context = context,
                    prompt = "Choose the other card to exile for counters",
                    options = options - chosen, minSelections = 1, maxSelections = 1,
                )
            }, askAgain(copy(copied = chosen)))
        }

        // A characteristic-defining ability on the other card sees both cards in exile.
        // Freeze only the count. Counter placement still uses normal entry replacements.
        val first = services.zones.moveToZone(state, copied, Zone.EXILE)
        val second = services.zones.moveToZone(first.state, chosen, Zone.EXILE)
        val amount = services.dynamicAmountEvaluator.evaluate(
            second.state, rider.count, EffectContext(sourceId = chosen, controllerId = controller)
        )
        val result = finish(
            second.state, response.copy(selectedCards = listOf(copied)),
            rider.copy(count = DynamicAmount.Fixed(amount.coerceAtLeast(0)))
        )
        return result.copy(events = first.events + second.events + result.events)
    }

    companion object {
        fun start(effect: EntersAsCopy, decision: SelectCardsDecision): CopyExilePair? =
            effect.additionalExileCounters?.let {
                CopyExilePair(it, decision.playerId, decision.context, decision.options)
            }

        fun prompt(effect: EntersAsCopy): String =
            (if (effect.optional) "You may exile" else "Exile") +
                " two ${effect.copyFilter.description} cards from graveyards. Choose the card to copy"
    }
}
