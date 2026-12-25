package com.wingedsheep.engine.handlers.effects.permanent.counters

import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.EffectResult
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.handlers.effects.EffectExecutor
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersEffect
import kotlin.reflect.KClass

/**
 * Executor for [RemoveAllCountersEffect].
 *
 * Mandatory removal of every counter kind currently on the target — a permanent, or a player
 * (poison, energy, experience counters live on the player's own [CountersComponent]). Emits one
 * [CountersRemovedEvent] per counter kind cleared.
 */
class RemoveAllCountersExecutor : EffectExecutor<RemoveAllCountersEffect> {

    override val effectType: KClass<RemoveAllCountersEffect> = RemoveAllCountersEffect::class

    override fun execute(
        state: GameState,
        effect: RemoveAllCountersEffect,
        context: EffectContext
    ): EffectResult {
        // Use the state-aware overload so relational targets (EnchantedCreature / EquippedCreature /
        // EnchantedPermanent, resolved via the source's AttachedToComponent) work — e.g. an Aura's
        // ETB "remove all counters from enchanted creature" (Honest Work). The stateless overload
        // can't resolve attachment references and would silently no-op.
        val targetId = context.resolveTarget(effect.target, state)
            ?: return EffectResult.success(state, emptyList())

        val targetEntity = state.getEntity(targetId)
            ?: return EffectResult.success(state, emptyList())

        val counters = targetEntity.get<CountersComponent>() ?: return EffectResult.success(state, emptyList())
        val present = counters.counters.entries.filter {
            it.value > 0 && state.projectedState.canRemoveCounters(targetId, it.key)
        }
        if (present.isEmpty()) return EffectResult.success(state, emptyList())

        val newState = state.updateEntity(targetId) { container ->
            container.with(present.fold(counters) { acc, (kind, count) -> acc.withRemoved(kind, count) })
        }

        // A player can lose all counters too ("Target opponent loses all counters" — Suncleanser).
        val entityName = targetEntity.get<CardComponent>()?.name
            ?: targetEntity.get<PlayerComponent>()?.name.orEmpty()
        val events = present.map { (type, amount) ->
            CountersRemovedEvent(targetId, type, amount, entityName, removedBy = context.controllerId)
        }

        return EffectResult.success(newState, events)
    }
}
