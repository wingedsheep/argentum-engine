package com.wingedsheep.engine.handlers.actions.ability

import com.wingedsheep.engine.core.DelayedTriggerStoppedEvent
import com.wingedsheep.engine.core.EngineServices
import com.wingedsheep.engine.core.ExecutionResult
import com.wingedsheep.engine.core.StopDelayedTrigger
import com.wingedsheep.engine.event.DelayedTriggeredAbility
import com.wingedsheep.engine.event.canTakePlayerActionAtPriority
import com.wingedsheep.engine.event.stopPayerFor
import com.wingedsheep.engine.handlers.actions.ActionHandler
import com.wingedsheep.engine.mechanics.mana.ManaAbilitySideEffectExecutor
import com.wingedsheep.engine.mechanics.mana.ManaSolver
import com.wingedsheep.engine.state.GameState
import kotlin.reflect.KClass

/**
 * Handler for the CR 116.2c special action: a player pays a waiting delayed trigger's stop cost to
 * remove it before it triggers — "unless that player or that planeswalker's controller pays {U}
 * before that step" (Quenchable Fire).
 *
 * - **Timing** (CR 116.2c): any time the payer has priority, for as long as the trigger waits. Once
 *   it has triggered it has left [GameState.delayedTriggers], so the offer is gone (ruling).
 * - **No stack** (CR 116.1): it can't be responded to, and the payer keeps priority (CR 116.3).
 * - **Once**: paying removes the trigger, so there is nothing left to pay for.
 */
class StopDelayedTriggerHandler(
    manaSolver: ManaSolver,
    manaAbilitySideEffectExecutor: ManaAbilitySideEffectExecutor,
) : ActionHandler<StopDelayedTrigger> {
    override val actionType: KClass<StopDelayedTrigger> = StopDelayedTrigger::class

    private val payment = SpecialActionManaPayment(manaSolver, manaAbilitySideEffectExecutor)

    override fun validate(state: GameState, action: StopDelayedTrigger): String? {
        if (state.pendingDecision != null) return "A decision must be completed first"
        if (!canTakePlayerActionAtPriority(state, action.playerId)) return "You don't have priority"
        val (_, cost) = stoppable(state, action) ?: return "There is no delayed trigger you can pay to stop"
        return payment.validate(state, action.playerId, cost, action.paymentStrategy)
    }

    override fun execute(state: GameState, action: StopDelayedTrigger): ExecutionResult {
        val (trigger, cost) = stoppable(state, action)
            ?: return ExecutionResult.error(state, "There is no delayed trigger you can pay to stop")
        val (paidState, paymentEvents) = payment.pay(
            state, action.playerId, cost, action.paymentStrategy, "Stop ${trigger.sourceName}"
        ) ?: return ExecutionResult.error(state, "Not enough mana to pay $cost")

        val stopped = paidState.removeDelayedTriggers(setOf(trigger.id))
        val events = paymentEvents +
            DelayedTriggerStoppedEvent(action.playerId, trigger.sourceId, trigger.sourceName, cost.toString())
        // A special action: no stack, and priority stays with the player (CR 116.1, 116.3).
        return ExecutionResult.success(stopped.tick(), events)
    }

    private fun stoppable(state: GameState, action: StopDelayedTrigger): Pair<DelayedTriggeredAbility, com.wingedsheep.sdk.core.ManaCost>? {
        val trigger = state.delayedTriggers.firstOrNull { it.id == action.delayedTriggerId } ?: return null
        val cost = trigger.stopCost ?: return null
        return if (trigger.stopPayerFor(state) == action.playerId) trigger to cost else null
    }

    companion object {
        fun create(services: EngineServices): StopDelayedTriggerHandler =
            StopDelayedTriggerHandler(services.manaSolver, services.manaAbilitySideEffectExecutor)
    }
}
