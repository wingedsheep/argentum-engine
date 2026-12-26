package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.mechanics.mana.ChosenTypeManaRestriction
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import kotlin.reflect.KClass

/**
 * Executor for AddManaEffect.
 * "Add {G}" or "Add {R}{R}" or "Add {R} for each Goblin on the battlefield."
 */
class AddManaExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<AddManaEffect> {

    override val effectType: KClass<AddManaEffect> = AddManaEffect::class

    override fun execute(
        state: GameState,
        effect: AddManaEffect,
        context: EffectContext
    ): EffectResult {
        val amount = amountEvaluator.evaluate(state, effect.amount, context)
        if (amount <= 0) {
            return EffectResult.success(state)
        }

        val color = state.projectedState.coloredManaReplacement(context.effectControllerId ?: context.controllerId)
            ?: effect.color
        var newState = state.updateEntity(context.controllerId) { container ->
            val manaPool = container.get<ManaPoolComponent>() ?: ManaPoolComponent()
            val updatedPool = when {
                effect.restriction != null ->
                    manaPool.addRestricted(color, amount, ChosenTypeManaRestriction.bind(effect.restriction, state, context.sourceId)!!, effect.riders, expiry = effect.expiry)
                effect.riders.isNotEmpty() ->
                    // Rider-carrying mana (Pyromancer's Goggles): stored as an AnySpend restricted
                    // entry so the rider set survives in the pool while the mana itself stays
                    // spendable on anything. Mirrors AddManaOfChoiceExecutor.
                    manaPool.addRestricted(color, amount, ManaRestriction.AnySpend, effect.riders, expiry = effect.expiry)
                effect.expiry != ManaExpiry.END_OF_TURN ->
                    // Combat-duration (firebending) mana: spendable anywhere, but tagged so the
                    // pool discards it when combat ends. Stored as an AnySpend restricted entry
                    // so it flows through the normal spend logic (canPay / pay / solver).
                    manaPool.addRestricted(color, amount, ManaRestriction.AnySpend, expiry = effect.expiry)
                else ->
                    manaPool.add(color, amount)
            }
            container.with(updatedPool)
        }

        newState = if (effect.restriction == null && effect.riders.isEmpty() && effect.expiry == ManaExpiry.END_OF_TURN) {
            ManaProvenanceTracker.tagAddedMana(newState, context.controllerId, context.sourceId, amount, color, context)
        } else {
            ManaProvenanceTracker.tagAddedRestrictedMana(newState, context.controllerId, context.sourceId, amount, context)
        }

        return EffectResult.success(newState)
    }
}
