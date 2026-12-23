package com.wingedsheep.engine.handlers.effects.mana

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.mana.LandManaReplacement
import com.wingedsheep.engine.mechanics.mana.SpentMana
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.NotedManaComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddNotedManaEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.NoteManaSpentEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount

class NoteManaSpentExecutor : EffectExecutor<NoteManaSpentEffect> {
    override val effectType = NoteManaSpentEffect::class

    override fun execute(state: GameState, effect: NoteManaSpentEffect, context: EffectContext): EffectResult {
        val source = context.sourceId?.let(state::objectRef) ?: return EffectResult.success(state)
        if (context.isUnavailableBattlefieldSource(EffectTarget.Self, state)) return EffectResult.success(state)
        val card = effect.linkedCard?.let { context.pipeline.storedCollections[it]?.firstOrNull() }?.let(state::objectRef)
            // "The last card exiled with this artifact" stays the earlier one when none was exiled this time.
            ?: state.getEntity(source.entityId)?.get<NotedManaComponent>()?.takeIf { it.source == source }?.linkedCard
        val note = NotedManaComponent(source, context.manaSpent ?: SpentMana(), card)
        return EffectResult.success(state.updateEntity(source.entityId) { it.with(note) })
    }
}

class AddNotedManaExecutor(
    amountEvaluator: DynamicAmountEvaluator,
    private val executeEffect: (GameState, Effect, EffectContext) -> EffectResult,
) : EffectExecutor<AddNotedManaEffect> {
    override val effectType = AddNotedManaEffect::class
    private val colored = AddManaExecutor(amountEvaluator)
    private val colorless = AddColorlessManaExecutor(amountEvaluator)

    override fun execute(state: GameState, effect: AddNotedManaEffect, context: EffectContext): EffectResult {
        val source = context.sourceId ?: return EffectResult.success(state)
        val note = state.getEntity(source)?.get<NotedManaComponent>() ?: return EffectResult.success(state)
        if (state.objectRef(source) != note.source) return EffectResult.success(state)
        val restriction = if (effect.onlyToCastLinkedCard) {
            ManaRestriction.SpecificCard(note.linkedCard?.entityId, note.linkedCard?.generation)
        } else null

        if (effect.justOne) {
            // One mana of a type that was spent; a taxed activation can have noted several.
            val amount = DynamicAmount.Fixed(context.manaUnitMultiplier)
            val choices: List<Effect> = note.payment.types().map { type ->
                if (type == null) AddColorlessManaEffect(amount, restriction) else AddManaEffect(type, amount, restriction)
            }
            if (choices.isEmpty()) return EffectResult.success(state)
            return executeEffect(state, LandManaReplacement.oneOf(choices), context)
        }

        // Produce fresh mana of the same types. Its source and spending restrictions are new.
        var result = state
        fun add(color: Color, amount: Int) {
            if (amount == 0) return
            val mana = AddManaEffect(color, DynamicAmount.Fixed(amount * context.manaUnitMultiplier), restriction)
            result = colored.execute(result, mana, context).state
        }
        val payment = note.payment
        add(Color.WHITE, payment.white)
        add(Color.BLUE, payment.blue)
        add(Color.BLACK, payment.black)
        add(Color.RED, payment.red)
        add(Color.GREEN, payment.green)
        if (payment.colorless == 0) return EffectResult.success(result)
        val mana = AddColorlessManaEffect(DynamicAmount.Fixed(payment.colorless * context.manaUnitMultiplier), restriction)
        return colorless.execute(result, mana, context)
    }
}
