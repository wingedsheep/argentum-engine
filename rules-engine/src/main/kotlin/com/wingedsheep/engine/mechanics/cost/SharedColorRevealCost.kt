package com.wingedsheep.engine.mechanics.cost

import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom

/**
 * The group rule behind [CostAtom.RevealFromHand.sharedColor] — "reveal two cards from your hand
 * that share a color" (Illuminated Folio). One rule, read by every path an activated-ability reveal
 * cost travels (affordability, offered candidates, the choice's selection groups, payment
 * validation), so they can't disagree. The color twin of [SharedCreatureTypeTapCost].
 *
 * Colors are read through `projectedState.colorsOf`, the any-zone color read, so an effect that
 * colors cards in hand counts. A colorless card shares a color with nothing.
 */
internal object SharedColorRevealCost {

    /**
     * Narrow [candidates] to the cards that can be part of a legal payment: those holding a color
     * at least [CostAtom.RevealFromHand.count] candidates share. A `pool.size >= count`
     * affordability check stays correct on the narrowed pool. The largest color group leads the
     * list, so a payer that takes the first `count` candidates picks a legal set. A no-op unless
     * the axis is set.
     */
    fun eligible(state: GameState, atom: CostAtom.RevealFromHand, candidates: List<EntityId>): List<EntityId> {
        if (!atom.sharedColor) return candidates
        val groups = groups(state, atom, candidates) ?: return candidates
        val pool = candidates.filter { id -> groups.any { id in it } }
        val largest = groups.firstOrNull() ?: return pool
        return pool.sortedByDescending { it in largest }
    }

    /**
     * The color groups a payment must stay inside — one per color held by at least `count`
     * [candidates], largest first — or `null` when the axis isn't set. Sent to the chooser as the
     * decision's selection groups, so the client keeps a pick to one color.
     */
    fun groups(state: GameState, atom: CostAtom.RevealFromHand, candidates: List<EntityId>): List<List<EntityId>>? {
        if (!atom.sharedColor) return null
        val colorsById = candidates.associateWith { state.projectedState.colorsOf(it) }
        return colorsById.values.flatten().distinct()
            .map { color -> candidates.filter { color in colorsById.getValue(it) } }
            .filter { it.size >= atom.count }
            .sortedByDescending { it.size }
    }

    /** Whether the chosen cards satisfy the axis: all of them have a color in common. */
    fun satisfiedBy(state: GameState, atom: CostAtom.RevealFromHand, chosen: Collection<EntityId>): Boolean {
        if (!atom.sharedColor || chosen.isEmpty()) return true
        return chosen.map { state.projectedState.colorsOf(it) }
            .reduce { acc, next -> acc intersect next }.isNotEmpty()
    }
}
