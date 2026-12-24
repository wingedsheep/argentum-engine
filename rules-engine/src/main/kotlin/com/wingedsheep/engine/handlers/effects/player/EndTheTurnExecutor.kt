package com.wingedsheep.engine.handlers.effects.player

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.EndTheTurnRequestedComponent
import com.wingedsheep.engine.state.components.player.SkipNextTurnComponent
import com.wingedsheep.sdk.scripting.effects.EndTheTurnEffect
import kotlin.reflect.KClass

/**
 * Executor for [EndTheTurnEffect] (CR 724.1, "end the turn").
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
class EndTheTurnExecutor : EffectExecutor<EndTheTurnEffect> {

    override val effectType: KClass<EndTheTurnEffect> = EndTheTurnEffect::class

    override fun execute(
        state: GameState,
        effect: EndTheTurnEffect,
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
            reverseExtraTurnBypasses(state).copy(turnOrder = order, turnOrderReversed = !state.turnOrderReversed),
            listOf(com.wingedsheep.engine.core.TurnOrderReversedEvent(order)),
        )
    }

    /**
     * [TakeExtraTurnExecutor] inserts an extra turn by bypassing the other seats once.
     * When B takes an extra turn after A in A-B-C, C and A still have a bypass. Reversing
     * during B's turn must now bypass A alone, so C gets the next ordinary turn. Keep the
     * bypass on A and swap which seats between A and B are bypassed, preserving real skips.
     */
    private fun reverseExtraTurnBypasses(state: GameState): GameState {
        val last = state.lastRegularTurnPlayerId ?: return state
        val active = state.activePlayerId ?: return state
        if (active == last || state.format.sharesTeamTurns) return state
        val index = state.turnOrder.indexOf(active)
        if (index < 0 || last !in state.turnOrder) return state
        val others = state.turnOrder.drop(index + 1) + state.turnOrder.take(index)
        val anchor = others.indexOf(last)
        var result = state
        for ((i, player) in others.withIndex()) {
            if (i == anchor || player !in state.activePlayers) continue
            val delta = if (i < anchor) -1 else 1
            result = result.updateEntity(player) { seat ->
                val skip = seat.get<SkipNextTurnComponent>() ?: SkipNextTurnComponent(0)
                val bypasses = skip.extraTurnBypasses + delta
                when {
                    bypasses < 0 -> seat
                    skip.turns + delta == 0 -> seat.without<SkipNextTurnComponent>()
                    else -> seat.with(skip.copy(turns = skip.turns + delta, extraTurnBypasses = bypasses))
                }
            }
        }
        return result
    }
}
