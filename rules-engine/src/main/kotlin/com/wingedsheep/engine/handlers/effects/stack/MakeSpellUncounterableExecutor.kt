package com.wingedsheep.engine.handlers.effects.stack

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.scripting.effects.MakeSpellUncounterableEffect
import kotlin.reflect.KClass

/**
 * Executor for [MakeSpellUncounterableEffect]: sets
 * [SpellOnStackComponent.grantedCantBeCountered] on the targeted spell, which `SpellCounterer`
 * reads on every counter attempt. The flag lives on the stack object, so it is gone with it — no
 * cleanup needed. A target that is no longer a spell on the stack (it resolved or was countered
 * in response) is a no-op.
 */
class MakeSpellUncounterableExecutor : EffectExecutor<MakeSpellUncounterableEffect> {

    override val effectType: KClass<MakeSpellUncounterableEffect> = MakeSpellUncounterableEffect::class

    override fun execute(
        state: GameState,
        effect: MakeSpellUncounterableEffect,
        context: EffectContext
    ): EffectResult {
        val targetId = context.resolveTarget(effect.target, state) ?: return EffectResult.success(state)
        if (targetId !in state.stack) return EffectResult.success(state)
        val onStack = state.getEntity(targetId)?.get<SpellOnStackComponent>() ?: return EffectResult.success(state)
        if (onStack.grantedCantBeCountered) return EffectResult.success(state)
        return EffectResult.success(
            state.updateEntity(targetId) { c -> c.with(onStack.copy(grantedCantBeCountered = true)) }
        )
    }
}
