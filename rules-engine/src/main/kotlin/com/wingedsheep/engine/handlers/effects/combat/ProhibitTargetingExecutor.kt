package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.ProhibitTargetingEffect

/** Records the last turn each kind of targeting is ruled out; [GameState.untargetableThroughTurn]. */
class ProhibitTargetingExecutor : EffectExecutor<ProhibitTargetingEffect> {
    override val effectType = ProhibitTargetingEffect::class

    override fun execute(state: GameState, effect: ProhibitTargetingEffect, context: EffectContext): EffectResult {
        val end = state.turnNumber + if (effect.duration == Duration.EndOfNextTurn) 1 else 0
        val current = state.untargetableThroughTurn
        return EffectResult.success(state.copy(
            untargetableThroughTurn = current + effect.kinds.associateWith { maxOf(current[it] ?: end, end) }
        ))
    }
}
