package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.PayManaCostEffect
import kotlin.reflect.KClass

/**
 * Executor for PayManaCostEffect.
 * Non-optional mana payment from the ability's controller: auto-taps lands and deducts the cost.
 * Shares the auto-tap/deduct core with [PayDynamicManaCostExecutor] via [payManaCostFromPool].
 */
class PayManaCostExecutor(
    private val cardRegistry: CardRegistry,
    private val effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    private val predicateEvaluator: PredicateEvaluator
) : EffectExecutor<PayManaCostEffect> {

    override val effectType: KClass<PayManaCostEffect> = PayManaCostEffect::class

    override fun execute(
        state: GameState,
        effect: PayManaCostEffect,
        context: EffectContext
    ): EffectResult {
        // Only the MayPay gate resolves a referenced cost; anywhere else it would silently cost nothing.
        if (effect.manaCostOf != null) {
            return EffectResult.error(state, "PayManaCostEffect.manaCostOf is supported only as a Gate.MayPay cost")
        }
        return payManaCostFromPool(state, context.controllerId, effect.cost, cardRegistry, predicateEvaluator = predicateEvaluator, effectExecutor = effectExecutor)
    }
}
