package com.wingedsheep.ai.engine

import com.wingedsheep.engine.mechanics.AbsorbInstances
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId

/**
 * Whom to aim "N damage divided as you choose" at when the ability is still going on the stack
 * (Magmatic Core, Bogardan Hellkite). Simulating the choice changes nothing yet, so one target and
 * several look the same; the split that kills the most has to be worked out instead.
 */
internal object DamageDivision {

    /**
     * The opposing creatures worth the most together that [pool] damage kills, or empty unless that
     * is at least two: a single target is what the ordinary target choice settles on, and an opponent
     * the whole pool finishes off is a better one.
     */
    fun targets(
        state: GameState,
        legal: List<EntityId>,
        playerId: EntityId,
        sourceId: EntityId?,
        pool: Int,
        maxTargets: Int,
        value: (EntityId) -> Double,
    ): List<EntityId> {
        if (legal.any { it in state.turnOrder && state.isOpponentTo(it, playerId) && state.lifeTotal(it) <= pool }) return emptyList()
        val projected = state.projectedState
        val needs = legal
            .filter { projected.isCreature(it) && !TargetSelection.isOurs(state, it, playerId) }
            .mapNotNull { id -> toKill(state, id, sourceId)?.takeIf { it <= pool }?.let { id to it } }
        if (needs.size < 2) return emptyList()
        val budget = pool.coerceAtMost(needs.sumOf { it.second })
        val slots = maxTargets.coerceAtMost(needs.size)
        // The most valuable set of kills for each number of targets and amount of damage spent.
        val best = Array(slots + 1) { Array(budget + 1) { Kills(emptyList(), 0.0) } }
        for ((id, need) in needs) {
            for (used in slots downTo 1) for (spent in budget downTo need) {
                val without = best[used - 1][spent - need]
                val worth = without.worth + value(id)
                if (worth > best[used][spent].worth) best[used][spent] = Kills(without.targets + id, worth)
            }
        }
        return best[slots][budget].targets.takeIf { it.size > 1 }.orEmpty()
    }

    /**
     * [pool] damage dealt out among [targets] for an ability that divides it as it is activated
     * (CR 601.2d): each creature gets just enough to die while that lasts, and the first target what
     * is left. Null when there isn't [minPerTarget] for each.
     */
    fun split(state: GameState, targets: List<EntityId>, sourceId: EntityId?, pool: Int, minPerTarget: Int): Map<EntityId, Int>? {
        var left = pool - targets.size * minPerTarget
        if (targets.isEmpty() || left < 0) return null
        val shares = targets.associateWithTo(LinkedHashMap()) { minPerTarget }
        for (target in targets) {
            if (!state.projectedState.isCreature(target)) continue
            val more = ((toKill(state, target, sourceId) ?: continue) - minPerTarget).coerceAtLeast(0)
            if (more > left) continue
            shares[target] = minPerTarget + more
            left -= more
        }
        shares[targets.first()] = shares.getValue(targets.first()) + left
        return shares
    }

    /** The damage from [sourceId] that kills the creature [target], at least 1; null when none does. */
    fun toKill(state: GameState, target: EntityId, sourceId: EntityId?): Int? {
        val projected = state.projectedState
        if (projected.hasKeyword(target, Keyword.INDESTRUCTIBLE)) return null
        val marked = state.getEntity(target)?.get<DamageComponent>()?.amount ?: 0
        val lethal = if (sourceId != null && projected.hasKeyword(sourceId, Keyword.DEATHTOUCH)) 1
            else (projected.lethalDamageThreshold(target) - marked).coerceAtLeast(1)
        // Absorb comes off the one hit this source deals, so killing it takes that much more.
        return lethal + AbsorbInstances.total(state, projected, target)
    }

    private class Kills(val targets: List<EntityId>, val worth: Double)
}
