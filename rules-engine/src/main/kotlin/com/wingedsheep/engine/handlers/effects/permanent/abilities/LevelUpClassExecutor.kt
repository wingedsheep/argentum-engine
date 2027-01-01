package com.wingedsheep.engine.handlers.effects.permanent.abilities

import com.wingedsheep.engine.core.ClassLevelChangedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.layers.StaticAbilityHandler
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.sdk.scripting.effects.LevelUpClassEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlin.reflect.KClass

/**
 * Executor for the LevelUpClassEffect.
 * Advances a Class enchantment to the specified target level.
 */
class LevelUpClassExecutor(
    private val staticAbilityHandler: StaticAbilityHandler? = null
) : EffectExecutor<LevelUpClassEffect> {
    override val effectType: KClass<LevelUpClassEffect> = LevelUpClassEffect::class

    override fun execute(
        state: GameState,
        effect: LevelUpClassEffect,
        context: EffectContext
    ): EffectResult {
        val sourceId = context.sourceId ?: return EffectResult.success(state)
        // A Class that left and came back is another one, still at level 1 (CR 400.7).
        if (context.isUnavailableBattlefieldSource(EffectTarget.Self, state)) return EffectResult.success(state)
        val container = state.getEntity(sourceId) ?: return EffectResult.success(state)
        val classComponent = container.get<ClassLevelComponent>() ?: return EffectResult.success(state)

        // Only level up if the target level is exactly one above current
        if (effect.targetLevel != classComponent.currentLevel + 1) {
            return EffectResult.success(state)
        }

        var newState = state.updateEntity(sourceId) { c ->
            c.with(classComponent.withLevelUp())
        }

        // Re-add continuous effects and replacement effects to include any from the new class level
        if (staticAbilityHandler != null) {
            newState = newState.updateEntity(sourceId) { c ->
                var updated = staticAbilityHandler.addContinuousEffectComponent(c)
                updated = staticAbilityHandler.addReplacementEffectComponent(updated)
                updated
            }
        }

        val controllerId = state.controllerOf(sourceId) ?: return EffectResult.success(newState)

        return EffectResult.success(
            newState,
            listOf(ClassLevelChangedEvent(sourceId, effect.targetLevel, controllerId))
        )
    }
}
