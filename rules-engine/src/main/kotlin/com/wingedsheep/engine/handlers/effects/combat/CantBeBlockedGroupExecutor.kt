package com.wingedsheep.engine.handlers.effects.combat

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.DynamicAmountEvaluator
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.handlers.effects.ResolutionFilterBaker
import com.wingedsheep.engine.mechanics.layers.Layer
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.layers.addFloatingEffect
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.CantBeBlockedGroupEffect
import kotlin.reflect.KClass

/**
 * Executor for CantBeBlockedGroupEffect.
 * "[Filter] creatures can't be blocked this turn." (Jace, Arcane Strategist's −7)
 *
 * Creates one floating [SerializableModification.SetCantBeBlocked] rules effect over every creature
 * matching the filter, re-evaluated on each projection — not an ability, so "loses all abilities"
 * doesn't end it. Per Rule 611.2c a rule-modifying effect applies to matching
 * objects that arrive after it resolves, unlike a keyword grant, which locks its set in.
 */
class CantBeBlockedGroupExecutor(
    private val amountEvaluator: DynamicAmountEvaluator
) : EffectExecutor<CantBeBlockedGroupEffect> {

    override val effectType: KClass<CantBeBlockedGroupEffect> = CantBeBlockedGroupEffect::class

    override fun execute(
        state: GameState,
        effect: CantBeBlockedGroupEffect,
        context: EffectContext
    ): EffectResult {
        val newState = state.addFloatingEffect(
            layer = Layer.ABILITY,
            modification = SerializableModification.SetCantBeBlocked,
            affectedEntities = emptySet(),
            duration = effect.duration,
            context = context,
            dynamicGroupFilter = ResolutionFilterBaker.bake(effect.filter, context, state, amountEvaluator)
        )

        return EffectResult.success(newState)
    }
}
