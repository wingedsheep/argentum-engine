package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.core.SpellXChangedEvent
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.scripting.effects.DoubleSpellXEffect

class DoubleSpellXExecutor : EffectExecutor<DoubleSpellXEffect> {
    override val effectType = DoubleSpellXEffect::class

    override fun execute(state: GameState, effect: DoubleSpellXEffect, context: EffectContext): EffectResult {
        val id = context.resolveTarget(effect.target, state) ?: return EffectResult.success(state)
        val entity = state.getEntity(id) ?: return EffectResult.success(state)
        val spell = entity.get<SpellOnStackComponent>()
        val activation = entity.get<ActivatedAbilityOnStackComponent>()
        val x = spell?.xValue ?: activation?.xValue ?: return EffectResult.success(state)
        val newX = effect.setTo ?: (x * 2)
        if (x == newX) return EffectResult.success(state)
        val updated = state.updateEntity(id) {
            if (spell != null) it.with(spell.copy(xValue = newX))
            else it.with(requireNotNull(activation).copy(xValue = newX))
        }
        return EffectResult.success(updated, listOf(SpellXChangedEvent(id, newX)))
    }
}
