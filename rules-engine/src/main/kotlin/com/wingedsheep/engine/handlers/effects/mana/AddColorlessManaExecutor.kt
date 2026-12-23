package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.mechanics.mana.ChosenTypeManaRestriction
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.ManaPoolChangedEvent
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import kotlin.reflect.KClass

/**
 * Executor for AddColorlessManaEffect.
 * "Add {C}{C}" or "Add an amount of {C} equal to..."
 */
class AddColorlessManaExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<AddColorlessManaEffect> {

    override val effectType: KClass<AddColorlessManaEffect> = AddColorlessManaEffect::class

    override fun execute(
        state: GameState,
        effect: AddColorlessManaEffect,
        context: EffectContext
    ): EffectResult {
        val recipient = context.resolvePlayerTarget(effect.recipient, state) ?: return EffectResult.success(state)
        val amount = amountEvaluator.evaluate(state, effect.amount, context)
        if (amount <= 0) {
            return EffectResult.success(state)
        }

        var newState = state.updateEntity(recipient) { container ->
            val manaPool = container.get<ManaPoolComponent>() ?: ManaPoolComponent()
            // Duration and riders travel on individual entries. AnySpend keeps tagged mana
            // spendable on any cost without retaining unrelated mana (mirrors AddManaExecutor).
            val updatedPool = when {
                effect.restriction != null ->
                    manaPool.addRestricted(null, amount, ChosenTypeManaRestriction.bind(effect.restriction, state, context.sourceId)!!, effect.riders, expiry = effect.expiry)
                effect.riders.isNotEmpty() || effect.expiry != ManaExpiry.END_OF_TURN ->
                    manaPool.addRestricted(null, amount, ManaRestriction.AnySpend, effect.riders, expiry = effect.expiry)
                else -> manaPool.addColorless(amount)
            }
            container.with(updatedPool)
        }

        newState = if (effect.restriction == null && effect.riders.isEmpty() && effect.expiry == ManaExpiry.END_OF_TURN) {
            ManaProvenanceTracker.tagAddedMana(newState, recipient, context.sourceId, amount, null, context)
        } else {
            ManaProvenanceTracker.tagAddedRestrictedMana(newState, recipient, context.sourceId, amount, context)
        }

        return EffectResult.success(newState, listOf(ManaPoolChangedEvent(recipient)))
    }
}
