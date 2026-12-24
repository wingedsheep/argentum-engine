package com.wingedsheep.engine.handlers.effects.library

import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.scripting.effects.GatherSubtypesEffect
import kotlin.reflect.KClass

/**
 * Executor for [GatherSubtypesEffect].
 *
 * Reads an entity collection from `storedCollections[from]`, extracts each
 * entity's projected subtypes, and stores the result as a `List<Set<String>>`
 * in `updatedSubtypeGroups[storeAs]`.
 *
 * Uses projected state for battlefield permanents so continuous effects
 * (e.g., Mistform Ultimus gaining all creature types) are reflected.
 */
class GatherSubtypesExecutor : EffectExecutor<GatherSubtypesEffect> {

    override val effectType: KClass<GatherSubtypesEffect> = GatherSubtypesEffect::class

    override fun execute(
        state: GameState,
        effect: GatherSubtypesEffect,
        context: EffectContext
    ): EffectResult {
        val entities = context.pipeline.storedCollections[effect.from]
            ?: return EffectResult.error(state, "No collection named '${effect.from}' in storedCollections")

        return EffectResult.success(state).copy(
            // A creature that convoked the spell and has since left is read as it last existed (CR 608.2h).
            updatedSubtypeGroups = mapOf(effect.storeAs to entities.map { id ->
                val departed = context.sourceId?.let { state.getEntity(it) }
                    ?.get<com.wingedsheep.engine.state.components.stack.SpellOnStackComponent>()?.convokedLastKnown?.get(id)
                // "Shares a creature type": a land or artifact type in common doesn't count.
                (departed?.subtypes ?: state.projectedState.subtypesOf(state, id)).filterTo(linkedSetOf()) { it in creatureTypes }
            })
        )
    }
}

private val creatureTypes: Set<String> = com.wingedsheep.sdk.core.Subtype.ALL_CREATURE_TYPES.toSet()
