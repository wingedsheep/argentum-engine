package com.wingedsheep.engine.handlers.effects.damage

import com.wingedsheep.engine.core.CountersRemovedEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.GameEvent
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.model.EntityId

/**
 * What a combat damage step (CR 510.2) and a noncombat damage instruction share: each is one
 * simultaneous damage event that the engine applies one recipient at a time. These put the pieces
 * back together once the last of the damage is applied.
 */
internal object SimultaneousDamage {

    /** Every life total before the event, by the entity that holds it (the team in Two-Headed Giant). */
    fun lifeTotals(state: GameState): Map<EntityId, Int> =
        state.turnOrder.associate { state.teamLifeOwnerOf(it) to state.lifeTotal(it) }

    /**
     * When a life-reduction replacement ([com.wingedsheep.sdk.scripting.ReplaceLifeReductionToZero])
     * applied to a player during the event, the *whole* reduction was replaced — including the
     * non-lethal hits applied before the lethal one. Restore that player's life total to its value
     * in [lifeBefore] and drop the event's life changes for them (from [fromIndex] on), which they
     * then didn't lose this turn either; the damage itself stays dealt. [ridersBefore] is how many replacement riders were pending before it.
     */
    fun undoReplacedLifeReductions(
        state: GameState,
        lifeBefore: Map<EntityId, Int>,
        ridersBefore: Int,
        events: MutableList<GameEvent>,
        fromIndex: Int
    ): GameState {
        val replaced = state.pendingReplacementRiders.drop(ridersBefore)
            .filter { it.replacesLifeReduction }.map { it.subjectId }.toSet()
        if (replaced.isEmpty()) return state
        var newState = state
        for (owner in replaced) {
            lifeBefore[owner]?.let { newState = newState.withLifeTotal(owner, it) }
        }
        val changes = events.subList(fromIndex, events.size)
        val undone = changes.filterIsInstance<LifeChangedEvent>().filter { newState.teamLifeOwnerOf(it.playerId) in replaced }
        changes.removeAll(undone)
        for ((playerId, losses) in undone.groupBy { it.playerId }) {
            val lost = losses.sumOf { (it.oldLife - it.newLife).coerceAtLeast(0) }
            if (lost > 0) newState = DamageUtils.forgetLifeLost(newState, playerId, lost)
        }
        return newState
    }

    /**
     * The counters the event's damage removes from one planeswalker or battle come off in one
     * simultaneous removal — "if multiple creatures deal combat damage to Chandra at the same time,
     * those counters are all removed at once, and her first ability triggers only once" (Chandra,
     * Fire Artisan ruling). Merges the [CountersRemovedEvent]s emitted per hit into one per
     * recipient and removal kind, kept at the position of the last one, summing the amount and
     * keeping the final remaining count (so a "last counter removed" trigger still sees zero
     * exactly once).
     */
    fun coalesceCounterRemovals(events: MutableList<GameEvent>) {
        data class Key(val entity: EntityId, val type: CounterType, val byPrevention: Boolean, val by: EntityId?)
        fun keyOf(event: CountersRemovedEvent) = Key(event.entityId, event.counterType, event.byDamagePrevention, event.removedBy)
        val removals = events.filterIsInstance<CountersRemovedEvent>().groupBy(::keyOf).filterValues { it.size > 1 }
        if (removals.isEmpty()) return
        val merged = events.mapNotNull { event ->
            val group = (event as? CountersRemovedEvent)?.let { removals[keyOf(it)] } ?: return@mapNotNull event
            if (event !== group.last()) null else event.copy(amount = group.sumOf { it.amount })
        }
        events.clear()
        events.addAll(merged)
    }

    /**
     * Mark every damage event from [fromIndex] on as one instruction
     * ([DamageDealtEvent.continuesInstruction]): the first opens it, the rest continue it.
     */
    fun markOneInstruction(events: MutableList<GameEvent>, fromIndex: Int) {
        var first = true
        for (i in fromIndex until events.size) {
            val event = events[i] as? DamageDealtEvent ?: continue
            events[i] = event.copy(continuesInstruction = !first)
            first = false
        }
    }
}
