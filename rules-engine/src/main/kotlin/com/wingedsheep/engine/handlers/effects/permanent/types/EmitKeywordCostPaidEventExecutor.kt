package com.wingedsheep.engine.handlers.effects.permanent.types

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.KeywordCostPaidEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.EmitKeywordCostPaidEventEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [EmitKeywordCostPaidEventEffect]. Event-only, no state change: it runs as the paid
 * branch of a keyword's own payment, so reaching it *is* the payment having been made. Silent when the
 * source is no longer the permanent whose cost it was (it left, or was blinked).
 */
class EmitKeywordCostPaidEventExecutor : EffectExecutor<EmitKeywordCostPaidEventEffect> {

    override val effectType: KClass<EmitKeywordCostPaidEventEffect> = EmitKeywordCostPaidEventEffect::class

    override fun execute(
        state: GameState,
        effect: EmitKeywordCostPaidEventEffect,
        context: EffectContext
    ): EffectResult {
        val permanentId = context.resolveTarget(EffectTarget.Self, state) ?: return EffectResult.success(state)
        return EffectResult.success(
            state, listOf(KeywordCostPaidEvent(permanentId, effect.keyword, context.controllerId, context.pipeline.manaPaid))
        )
    }
}
