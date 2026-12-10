package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.mechanics.GraveyardOrdering
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.ReorderGraveyardEffect
import kotlin.reflect.KClass

/**
 * Executor for [ReorderGraveyardEffect] — "reorder your graveyard as you choose" (Fossil Find).
 * Asks the player through the same top-first ordering prompt simultaneous graveyard arrivals use;
 * the cards never leave the graveyard.
 */
class ReorderGraveyardExecutor : EffectExecutor<ReorderGraveyardEffect> {

    override val effectType: KClass<ReorderGraveyardEffect> = ReorderGraveyardEffect::class

    override fun execute(
        state: GameState,
        effect: ReorderGraveyardEffect,
        context: EffectContext
    ): EffectResult {
        val playerId = context.resolvePlayerTarget(effect.target, state)
            ?: return EffectResult.error(state, "No valid player to reorder a graveyard")
        return EffectResult.from(GraveyardOrdering.reorderWhole(state, playerId, context.sourceId))
    }
}
