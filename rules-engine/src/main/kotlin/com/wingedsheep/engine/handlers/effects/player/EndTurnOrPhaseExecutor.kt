package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.EndTheTurnRequestedComponent
import com.wingedsheep.sdk.scripting.effects.EndTurnOrPhaseEffect
import kotlin.reflect.KClass

/**
 * Executor for [EndTurnOrPhaseEffect] (CR 724.1, "end the turn").
 *
 * The end-the-turn sequence — exiling the rest of the stack, discarding the pending triggers,
 * skipping to the cleanup step and starting the next turn — cannot run here: this executor is
 * invoked mid-resolution, so other objects may still be on the stack, and it has no access to the
 * turn/stack machinery. Instead it records the request on the active player via
 * [EndTheTurnRequestedComponent], and the settle boundary ([com.wingedsheep.engine.core.Settler])
 * performs the sequence through [com.wingedsheep.engine.core.TurnManager.performEndTheTurn] once
 * the current resolution finishes.
 *
 * The marker is keyed to the active player because "end the turn" always ends the current turn,
 * regardless of who controls the effect. [context.sourceId] is stored so the source can be exiled
 * with the rest of the stack (CR 724.1b).
 */
class EndTurnOrPhaseExecutor : EffectExecutor<EndTurnOrPhaseEffect> {

    override val effectType: KClass<EndTurnOrPhaseEffect> = EndTurnOrPhaseEffect::class

    override fun execute(
        state: GameState,
        effect: EndTurnOrPhaseEffect,
        context: EffectContext
    ): EffectResult {
        val activePlayer = state.activePlayerId
            ?: return EffectResult.success(state)

        val newState = state.updateEntity(activePlayer) { container ->
            container.with(EndTheTurnRequestedComponent(sourceId = context.sourceId, scope = effect.scope))
        }
        return EffectResult.success(newState)
    }
}

/** Keep seat zero stable and invert the cyclic order. */
class ReverseTurnOrderExecutor : EffectExecutor<com.wingedsheep.sdk.scripting.effects.ReverseTurnOrderEffect> {
    override val effectType = com.wingedsheep.sdk.scripting.effects.ReverseTurnOrderEffect::class

    override fun execute(
        state: GameState,
        effect: com.wingedsheep.sdk.scripting.effects.ReverseTurnOrderEffect,
        context: EffectContext,
    ): EffectResult {
        val order = state.turnOrder.take(1) + state.turnOrder.drop(1).asReversed()
        return EffectResult.success(
            state.copy(turnOrder = order, turnOrderReversed = !state.turnOrderReversed),
            listOf(com.wingedsheep.engine.core.TurnOrderReversedEvent(order)),
        )
    }
}
