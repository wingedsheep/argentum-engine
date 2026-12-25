package com.wingedsheep.engine.handlers.effects.composite

import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.TargetResolutionUtils
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.mechanics.mana.SpellPaymentContext
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for [PayDynamicManaCostEffect] — the dynamic, payer-parametric twin of
 * [PayManaCostExecutor]. It evaluates the effect's [PayDynamicManaCostEffect.amount] at resolution
 * and multiplies [PayDynamicManaCostEffect.costPerUnit] by it, resolves [PayDynamicManaCostEffect.payer] to an actual player
 * (defaulting to the ability controller), then auto-taps that player's mana sources and deducts the
 * cost from their pool via the shared [payManaCostFromPool] core.
 *
 * A computed amount of `<= 0` pays nothing and succeeds (the "you chose zero creatures" tail of a
 * "pay {N} for each X" composition). Insufficient mana is a recoverable error — paired with a
 * [com.wingedsheep.sdk.scripting.effects.Gate.MayPay] gate (whose `canAfford` pre-pass already
 * skips an unaffordable selection), this branch is only hit on genuinely degenerate input.
 */
class PayDynamicManaCostExecutor(
    private val cardRegistry: CardRegistry,
    private val effectExecutor: (GameState, Effect, EffectContext) -> EffectResult,
    private val dynamicAmountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<PayDynamicManaCostEffect> {

    override val effectType: KClass<PayDynamicManaCostEffect> = PayDynamicManaCostEffect::class

    override fun execute(
        state: GameState,
        effect: PayDynamicManaCostEffect,
        context: EffectContext
    ): EffectResult {
        val amount = dynamicAmountEvaluator.evaluate(state, effect.amount, context)
        if (amount <= 0) {
            return EffectResult.success(state)
        }

        val playerId = TargetResolutionUtils
            .resolvePlayerTarget(EffectTarget.PlayerRef(effect.payer), context, state)
            ?: context.controllerId

        val cost = dynamicManaCost(amount, effect)
        return payManaCostFromPool(
            state, playerId, cost, cardRegistry,
            predicateEvaluator = dynamicAmountEvaluator.predicates,
            effectExecutor = effectExecutor,
            paymentContext = SpellPaymentContext.forResolutionCost(cost, effect.cumulativeUpkeep),
            rewardedColors = effect.rewardedColors
        )
    }

    companion object {
        fun dynamicManaCost(amount: Int, effect: PayDynamicManaCostEffect): ManaCost =
            effect.costPerUnit * amount
    }
}
