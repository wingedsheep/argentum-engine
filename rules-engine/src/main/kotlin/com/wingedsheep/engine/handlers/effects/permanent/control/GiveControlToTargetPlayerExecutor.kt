package com.wingedsheep.engine.handlers.effects.permanent.control

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import kotlin.reflect.KClass

/**
 * Executor for GiveControlToTargetPlayerEffect.
 *
 * Gives control of a permanent to a targeted player (not the ability's controller).
 * Used by Custody Battle to give control of enchanted creature to a target opponent.
 */
class GiveControlToTargetPlayerExecutor : EffectExecutor<GiveControlToTargetPlayerEffect> {

    override val effectType: KClass<GiveControlToTargetPlayerEffect> = GiveControlToTargetPlayerEffect::class

    override fun execute(
        state: GameState,
        effect: GiveControlToTargetPlayerEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.permanent, state)
            ?: return EffectResult.success(state)

        // State-aware overload: the new controller may be a relational / stored player reference
        // (Player.ChosenOpponent for Wishclaw Talisman's "an opponent gains control of this
        // artifact", Player.ControllerOf, …), none of which the stateless resolver can see.
        val newControllerId = context.resolvePlayerTarget(effect.newController, state)
            ?: return EffectResult.error(state, "No valid player target for control change")

        return gainControlOfPermanent(state, targetId, newControllerId, effect.duration, context.copy(controllerId = newControllerId))
    }
}
