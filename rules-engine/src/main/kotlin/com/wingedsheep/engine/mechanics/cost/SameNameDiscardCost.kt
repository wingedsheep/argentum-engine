package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.legalactions.AdditionalCostData
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom

/**
 * The group rules behind [CostAtom.Discard.sameName] and [CostAtom.Discard.distinctNames] — "discard two nonland cards with the same
 * name" (Sphinx of the Chimes). One rule, read by every path an activated-ability discard cost
 * travels (affordability, offered candidates, payment validation), so they can't disagree. The
 * name twin of [SharedCreatureTypeTapCost].
 */
internal object SameNameDiscardCost {

    /**
     * Narrow [candidates] to the cards that can be part of a legal payment: those whose name is held
     * by at least [CostAtom.Discard.count] candidates. A `pool.size >= count` affordability check
     * stays correct on the narrowed pool. Cards of one name sit together, largest group first, so a
     * payer that takes the first `count` candidates (the AI) picks a legal set. A no-op unless the
     * axis is set.
     */
    fun eligible(state: GameState, atom: CostAtom.Discard, candidates: List<EntityId>): List<EntityId> {
        if (atom.distinctNames) {
            val groups = candidates.filter { name(state, it) != null }.groupBy { name(state, it) }.values
            if (groups.size < atom.count) return emptyList()
            // Keep alternate copies selectable, but offer a legal payment in the first count slots.
            return groups.map { it.first() } + groups.flatMap { it.drop(1) }
        }
        if (!atom.sameName) return candidates
        val byName = candidates.groupBy { name(state, it) }
        return byName.filter { (name, ids) -> name != null && ids.size >= atom.count }
            .values.sortedByDescending { it.size }.flatten()
    }

    /** Recheck submitted cards independently of the offer. */
    fun satisfiedBy(state: GameState, atom: CostAtom.Discard, chosen: Collection<EntityId>): Boolean {
        if (!atom.sameName && !atom.distinctNames) return true
        val names = chosen.map { name(state, it) }.toSet()
        return null !in names && if (atom.distinctNames) names.size == chosen.size else names.size <= 1
    }

    /** The client uses the same partition for both "one name" and "one per name". */
    fun withNameGroups(state: GameState, info: AdditionalCostData): AdditionalCostData =
        if (!info.discardSameName && !info.discardDistinctNames) info
        else info.copy(discardSelectionGroups = info.validDiscardTargets.groupBy { name(state, it) }.values.toList())

    private fun name(state: GameState, id: EntityId): String? = state.getEntity(id)?.get<CardComponent>()?.name
}
