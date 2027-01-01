package com.wingedsheep.engine.handlers.effects.permanent.control

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.GainControlByActivePlayerEffect
import kotlin.reflect.KClass

/**
 * Executor for GainControlByActivePlayerEffect.
 *
 * Gives control of target permanent to the active player (whose turn it is),
 * rather than to the ability's controller.
 *
 * Used by Risky Move: "At the beginning of each player's upkeep, that player
 * gains control of Risky Move."
 */
class GainControlByActivePlayerExecutor : EffectExecutor<GainControlByActivePlayerEffect> {

    override val effectType: KClass<GainControlByActivePlayerEffect> = GainControlByActivePlayerEffect::class

    override fun execute(
        state: GameState,
        effect: GainControlByActivePlayerEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target)
            ?: return EffectResult.error(state, "No valid target for control change")

        val newControllerId = state.activePlayerId
            ?: return EffectResult.error(state, "No active player")

        return gainControlOfPermanent(state, targetId, newControllerId, Duration.Permanent, context.copy(controllerId = newControllerId))
    }
}
