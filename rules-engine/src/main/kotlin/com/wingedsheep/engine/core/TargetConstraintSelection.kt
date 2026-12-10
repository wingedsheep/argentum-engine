package com.wingedsheep.engine.core

import com.wingedsheep.engine.mechanics.targeting.OnePerCardType
import com.wingedsheep.sdk.model.EntityId

/**
 * Choose inside one compatible pool, with at most one candidate per exclusive group (groups may overlap) and — when
 * [distinctCategories] is set ("up to one target … of each color") — only picks that can each claim
 * a different category. A candidate missing from [distinctCategories] can claim none and is skipped.
 */
fun constrainedTargetSelection(
    pool: List<EntityId>,
    minimum: Int,
    maximum: Int,
    compatibleGroups: List<List<EntityId>>?,
    exclusiveGroups: List<List<EntityId>>?,
    rank: (EntityId) -> Double = { 0.0 },
    distinctCategories: Map<EntityId, List<String>>? = null,
): List<EntityId> {
    val candidates = compatibleGroups ?: listOf(pool)
    return candidates.mapNotNull { group ->
        val allowed = group.filterTo(mutableSetOf()) { it in pool }
        val ordered = allowed.sortedByDescending(rank)
            .let { if (minimum == 0) it.filter { id -> rank(id) > 0.0 } else it }
        // Best first, skipping a candidate that shares an exclusive pool with an earlier pick. Pools
        // may overlap ("… that share no creature types": a changeling sits in every one), so the
        // check is per pick rather than "the best of each pool"; when the best-first pass falls
        // short of [minimum], each candidate is tried as the first pick instead — exhaustive for a
        // minimum of two (Rivals' Duel), a heuristic beyond that.
        fun spread(order: List<EntityId>): List<EntityId> {
            if (exclusiveGroups == null) return order
            val taken = mutableListOf<EntityId>()
            order.forEach { id -> if (exclusiveGroups.none { g -> id in g && taken.any { it in g } }) taken += id }
            return taken
        }
        fun capped(ranked: List<EntityId>): List<EntityId> = if (distinctCategories == null) ranked.take(maximum) else {
            val claimed = mutableListOf<Set<String>>()
            ranked.filter { id ->
                val categories = distinctCategories[id]?.toSet()
                claimed.size < maximum && categories != null &&
                    OnePerCardType.canAssignDistinct(claimed + listOf(categories)).also { if (it) claimed += categories }
            }
        }
        val picks = capped(spread(ordered)).takeIf { it.size >= minimum || exclusiveGroups == null }
            ?: ordered.asSequence().map { first -> capped(spread(listOf(first) + (ordered - first))) }
                .firstOrNull { it.size >= minimum }.orEmpty()
        picks.takeIf { it.size >= minimum }
    }.maxByOrNull { picks -> picks.sumOf(rank) }.orEmpty()
}
