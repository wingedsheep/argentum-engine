package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.RestrictActionsEffect

class RestrictActionsExecutor : EffectExecutor<RestrictActionsEffect> {
    override val effectType = RestrictActionsEffect::class

    override fun execute(state: GameState, effect: RestrictActionsEffect, context: EffectContext): EffectResult {
        val end = state.turnNumber + effect.turns - 1
        val restrictions = state.restrictedThroughTurn.toMutableMap()
        for (rule in effect.restrictions) restrictions[rule] = maxOf(restrictions[rule] ?: end, end)
        return EffectResult.success(state.copy(restrictedThroughTurn = restrictions))
    }
}
