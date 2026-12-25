package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom

/**
 * Which objects may give up counters to a [CostAtom.RemoveCounters], and how many they hold.
 *
 * The one rule behind affordability, the legal-action payload, the X ceiling and payment validation,
 * so an offer and its payment can't disagree about the pool: the source alone when the cost is
 * [CostAtom.RemoveCounters.self], otherwise permanents the payer controls matching
 * [CostAtom.RemoveCounters.filter], then cards the payer owns in exile matching
 * [CostAtom.RemoveCounters.exileFilter] when the cost has one.
 */
internal object CounterRemovalPool {

    /**
     * Every object in the pool, whether or not it holds a counter. [sourceId] is the ability's
     * source, which lets a "from among other ..." filter (`notSourceItself()`) leave it out.
     */
    fun members(
        state: GameState,
        payerId: EntityId,
        atom: CostAtom.RemoveCounters,
        sourceId: EntityId?,
        predicateEvaluator: PredicateEvaluator,
    ): List<EntityId> {
        if (atom.self) return listOfNotNull(sourceId)
        val projected = state.projectedState
        val context = PredicateContext(controllerId = payerId, sourceId = sourceId)
        val permanents = projected.getBattlefieldControlledBy(payerId)
            .filter { predicateEvaluator.matches(state, projected, it, atom.filter, context) }
        val exileFilter = atom.exileFilter ?: return permanents
        // Exile is keyed by owner, so this player's pile is exactly the cards they own there.
        return permanents + state.getZone(ZoneKey(payerId, Zone.EXILE))
            .filter { predicateEvaluator.matches(state, projected, it, exileFilter, context) }
    }

    /** The counters [entityId] could give up, by kind; those that can't be removed can't pay. */
    fun removable(state: GameState, entityId: EntityId): Map<CounterType, Int> =
        state.getEntity(entityId)?.get<CountersComponent>()?.counters.orEmpty()
            .filter { (kind, count) -> count > 0 && state.projectedState.canRemoveCounters(entityId, kind) }

    /** Removable counters of [counterType] on [entityId], or of every kind when null. */
    fun countersOn(state: GameState, entityId: EntityId, counterType: CounterType?): Int {
        val counters = removable(state, entityId)
        return if (counterType != null) counters[counterType] ?: 0 else counters.values.sum()
    }

    /** How many counters the whole pool could give up. */
    fun available(
        state: GameState,
        payerId: EntityId,
        atom: CostAtom.RemoveCounters,
        sourceId: EntityId?,
        predicateEvaluator: PredicateEvaluator,
    ): Int {
        val pool = members(state, payerId, atom, sourceId, predicateEvaluator)
        fun count(id: EntityId): Int =
            if (atom.allowedTypes.isEmpty()) countersOn(state, id, atom.counterType)
            else atom.allowedTypes.sumOf { countersOn(state, id, it) }

        return if (atom.singleObject) pool.maxOfOrNull(::count) ?: 0 else pool.sumOf(::count)
    }
}
