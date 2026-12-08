package com.wingedsheep.engine.legalactions.enumerators

import com.wingedsheep.engine.core.StopDelayedTrigger
import com.wingedsheep.engine.event.canTakePlayerActionAtPriority
import com.wingedsheep.engine.event.stopPayerFor
import com.wingedsheep.engine.legalactions.ActionEnumerator
import com.wingedsheep.engine.legalactions.EnumerationContext
import com.wingedsheep.engine.legalactions.LegalAction

/**
 * Enumerates the CR 116.2c special action: pay a waiting delayed trigger's stop cost to remove it
 * before it triggers (Quenchable Fire's {U}).
 *
 * One offer per waiting delayed trigger whose payer is this player
 * ([com.wingedsheep.engine.event.stopPayerFor]), any time they have priority. Like the CR 116.2d
 * opt-out, it is listed even when the cost can't be paid, marked unaffordable.
 */
class StopDelayedTriggerEnumerator : ActionEnumerator {

    override fun enumerate(context: EnumerationContext): List<LegalAction> {
        val state = context.state
        if (state.delayedTriggers.none { it.stopCost != null }) return emptyList()
        val playerId = context.playerId
        if (state.pendingDecision != null || !canTakePlayerActionAtPriority(state, playerId)) return emptyList()
        return state.delayedTriggers.mapNotNull { trigger ->
            val cost = trigger.stopCost ?: return@mapNotNull null
            if (trigger.stopPayerFor(state) != playerId) return@mapNotNull null
            val affordable = context.manaSolver.canPay(
                state, playerId, cost, precomputedSources = context.availableManaSources
            )
            val autoTapPreview = if (context.skipAutoTapPreview || !affordable) null else {
                context.manaSolver.solve(
                    state, playerId, cost, precomputedSources = context.availableManaSources
                )?.sources?.map { it.entityId }
            }
            LegalAction(
                actionType = "StopDelayedTrigger",
                description = "Pay $cost: stop ${trigger.sourceName}'s delayed trigger",
                action = StopDelayedTrigger(playerId, trigger.id),
                affordable = affordable,
                manaCostString = cost.toString(),
                autoTapPreview = autoTapPreview
            )
        }
    }
}
