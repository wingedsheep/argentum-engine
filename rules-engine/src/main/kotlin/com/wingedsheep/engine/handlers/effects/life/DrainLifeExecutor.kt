package com.wingedsheep.engine.handlers.effects.life

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.GameEvent as EngineGameEvent
import com.wingedsheep.engine.core.LifeChangeReason
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.DrainLifeEffect
import kotlin.reflect.KClass

/**
 * Executor for DrainLifeEffect.
 * "Each opponent loses X life. You gain life equal to the life lost this way."
 * With [DrainLifeEffect.amountPerLoser], X is measured separately for each losing player.
 *
 * Each loss goes through [DamageUtils.loseLife] with life-loss modification applied, and the
 * gain is the sum of the amounts *actually* lost (read back from the emitted events), so a
 * `ModifyLifeLoss` replacement on one player is reflected in the total. The gain lands as a
 * single life-gain event after all losses (CR: "the life lost this way" is one amount).
 */
class DrainLifeExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<DrainLifeEffect> {

    override val effectType: KClass<DrainLifeEffect> = DrainLifeEffect::class

    override fun execute(
        state: GameState,
        effect: DrainLifeEffect,
        context: EffectContext
    ): EffectResult {
        val fromPlayers = context.resolvePlayerTargets(effect.from, state)
        if (fromPlayers.isEmpty()) {
            return EffectResult.error(state, "No valid players for life drain")
        }

        // Every amount is measured before anyone loses life. A per-loser amount reads `You` as
        // the losing player — the same rebinding ForEachPlayer gives its body.
        val amounts: List<Int> = if (effect.amountPerLoser) {
            fromPlayers.map { playerId ->
                amountEvaluator.evaluate(
                    state, effect.amount,
                    context.copy(
                        controllerId = playerId,
                        effectControllerId = context.effectControllerId ?: context.controllerId
                    )
                )
            }
        } else {
            val amount = amountEvaluator.evaluate(state, effect.amount, context)
            fromPlayers.map { amount }
        }
        if (amounts.all { it <= 0 }) return EffectResult.success(state)

        var newState = state
        val events = mutableListOf<EngineGameEvent>()
        var totalLost = 0

        for ((playerId, amount) in fromPlayers.zip(amounts)) {
            if (amount <= 0) continue
            val (updatedState, event) = DamageUtils.loseLife(
                newState, playerId, amount,
                reason = LifeChangeReason.LIFE_LOSS,
                applyLifeLossModification = true,
                predicateEvaluator = amountEvaluator.predicates
            )
            newState = updatedState
            if (event != null) {
                // A GainLifeInsteadOfLosingLife turns the loss into a gain: nothing was lost.
                totalLost += (event.oldLife - event.newLife).coerceAtLeast(0)
                events.add(event)
            }
        }

        val gainerId = context.resolvePlayerTarget(effect.to, newState)
        if (gainerId != null && totalLost > 0) {
            val (updatedState, gainEvent) = DamageUtils.gainLife(
                newState, gainerId, totalLost,
                effectController = context.effectControllerId ?: context.controllerId,
                predicateEvaluator = amountEvaluator.predicates
            )
            newState = updatedState
            if (gainEvent != null) events.add(gainEvent)
        }

        return EffectResult.success(newState, events.lifeLossCausedBy(context))
    }
}
