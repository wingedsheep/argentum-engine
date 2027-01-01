package com.wingedsheep.engine.handlers.effects.life

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.LifeTotalComponent
import com.wingedsheep.sdk.scripting.effects.SetLifeTotalEffect
import kotlin.reflect.KClass

/**
 * Executor for SetLifeTotalEffect.
 * Sets a player's life total to a specific amount.
 *
 * The player gains or loses the necessary amount of life (CR 119.5), so whatever stops or changes
 * a gain or loss applies.
 */
class SetLifeTotalExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<SetLifeTotalEffect> {

    override val effectType: KClass<SetLifeTotalEffect> = SetLifeTotalEffect::class

    override fun execute(
        state: GameState,
        effect: SetLifeTotalEffect,
        context: EffectContext
    ): EffectResult {
        val playerIds = context.resolvePlayerTargets(effect.target, state)
        if (playerIds.isEmpty()) {
            return EffectResult.error(state, "Could not resolve target for SetLifeTotal")
        }

        var newState = state
        val events = mutableListOf<EngineGameEvent>()

        // Determined once, before anyone's total moves (CR 608.2h).
        val newLife = amountEvaluator.evaluate(state, effect.amount, context)
        for (playerId in playerIds) {
            if (newState.getEntity(playerId)?.get<LifeTotalComponent>() == null) continue
            val (moved, event) = DamageUtils.moveLifeTotalTo(newState, playerId, newLife,
                context.causeControllerId, amountEvaluator.predicates)
            newState = moved
            if (event != null) events.add(event)
        }

        return EffectResult.success(newState, events.lifeLossCausedBy(context))
    }
}
