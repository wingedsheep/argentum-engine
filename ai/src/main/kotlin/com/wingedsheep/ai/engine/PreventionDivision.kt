package com.wingedsheep.ai.engine

import com.wingedsheep.ai.engine.knowledge.StackDamage
import com.wingedsheep.engine.core.DistributeDecision
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId

/**
 * Splitting "prevent the next N damage … divided as you choose" ([DistributeDecision.preventsDamage]:
 * Angel of Salvation) — the mirror of dividing damage, where the most goes to what should live.
 *
 * The damage it reads is what the combat on the board would deal plus the burn waiting on the stack.
 * The pool is spent on what that would kill, in order: our own life when it is lethal, then our
 * creatures, the most valuable first, each only when what is left is enough to save it. What remains
 * soaks up damage we would otherwise take, and any surplus (the whole pool must be assigned) sits on
 * us, or on our best target. A teammate and their permanents are ours (CR 810).
 */
internal object PreventionDivision {

    /**
     * Whom to shield with a pool of [pool] (each target needs at least 1): everyone of ours that
     * would die and the pool can still save. What is left goes to us when we would take damage
     * anyway, or when nothing needs saving. Empty when no legal target is ours. A simulated shield
     * leaves the board looking the same, so searching can't see this.
     */
    fun targets(
        state: GameState,
        legal: List<EntityId>,
        playerId: EntityId,
        pool: Int,
        maxTargets: Int,
        value: (EntityId) -> Double,
    ): List<EntityId> {
        val ours = ours(state, legal, playerId, value)
        val needs = needs(state, ours, pool, floor = 0)
        val chosen = needs.keys.take(maxTargets).toMutableList()
        if (chosen.size < maxTargets && needs.values.sum() < pool) {
            val spare = if (chosen.isEmpty()) ours.firstOrNull()
                else ours.firstOrNull { it !in chosen && it in state.turnOrder && incoming(state, it) > 0 }
            if (spare != null) chosen += spare
        }
        return chosen
    }

    fun shares(
        state: GameState,
        decision: DistributeDecision,
        playerId: EntityId,
        value: (EntityId) -> Double,
    ): Map<EntityId, Int> {
        val shares = decision.targets.associateWithTo(mutableMapOf()) { decision.minPerTarget }
        var remaining = decision.totalAmount - shares.values.sum()
        fun give(target: EntityId, amount: Int) {
            val room = (decision.maxPerTarget[target] ?: Int.MAX_VALUE) - shares.getValue(target)
            val given = amount.coerceAtMost(remaining).coerceAtMost(room).coerceAtLeast(0)
            shares[target] = shares.getValue(target) + given
            remaining -= given
        }

        val ours = ours(state, decision.targets, playerId, value)
        for ((target, needed) in needs(state, ours, remaining, floor = decision.minPerTarget)) {
            give(target, needed - shares.getValue(target))
        }
        for (target in ours) give(target, incoming(state, target) - shares.getValue(target))
        // The whole pool must be assigned: the surplus sits on ours, and only with nothing of ours
        // among the targets on somebody else's.
        for (target in ours + (decision.targets - ours.toSet())) give(target, remaining)
        return shares
    }

    /** Ourselves, then a teammate, then our side's permanents from the most valuable down. */
    private fun ours(
        state: GameState, among: List<EntityId>, playerId: EntityId, value: (EntityId) -> Double,
    ): List<EntityId> = among
        .filter { TargetSelection.isOurs(state, it, playerId) }
        .sortedByDescending {
            when (it) {
                playerId -> Double.MAX_VALUE
                in state.turnOrder -> Double.MAX_VALUE / 2
                else -> value(it)
            }
        }

    /**
     * What each of [ours] must have prevented to live, for those [pool] can save, in order. Every
     * target already has [floor], so only what a need adds to that is paid from the pool.
     */
    private fun needs(state: GameState, ours: List<EntityId>, pool: Int, floor: Int): Map<EntityId, Int> {
        val needs = linkedMapOf<EntityId, Int>()
        var left = pool
        val (players, permanents) = ours.partition { it in state.turnOrder }
        for (heads in players.groupBy(state::teamLifeOwnerOf).values) {
            // A shared life total dies to what every head takes together, while a shield stops only
            // what is dealt to the head it sits on.
            val seats = if (state.format.sharesTeamLife) state.teamOf(heads.first()) else heads
            var missing = seats.sumOf { incoming(state, it) } - state.lifeTotal(heads.first()) + 1 -
                heads.sumOf { incoming(state, it).coerceAtMost(floor) }
            val raised = linkedMapOf<EntityId, Int>()
            for (head in heads.sortedByDescending { incoming(state, it) }) {
                val extra = (incoming(state, head) - floor).coerceAtMost(missing)
                if (extra > 0) {
                    raised[head] = extra
                    missing -= extra
                }
            }
            if (missing <= 0 && raised.values.sum() <= left) {
                for ((head, extra) in raised) needs[head] = floor + extra
                left -= raised.values.sum()
            }
        }
        for (permanent in permanents) {
            val extra = creatureNeeds(state, permanent) - floor
            if (extra in 1..left) {
                needs[permanent] = floor + extra
                left -= extra
            }
        }
        return needs
    }

    /** How much must be prevented for the creature [target] to survive; 0 when it survives anyway. */
    private fun creatureNeeds(state: GameState, target: EntityId): Int {
        val incoming = incoming(state, target)
        val projected = state.projectedState
        if (incoming <= 0 || !projected.isCreature(target) || projected.hasKeyword(target, Keyword.INDESTRUCTIBLE)) return 0
        if (opposing(state, target).any { projected.hasKeyword(it, Keyword.DEATHTOUCH) }) return incoming
        val damage = state.getEntity(target)?.get<DamageComponent>()?.amount ?: 0
        return (incoming - ((projected.getToughness(target) ?: 0) - damage) + 1).coerceAtLeast(0)
    }

    /** The damage the combat on the board and the burn on the stack would deal to [target]. */
    private fun incoming(state: GameState, target: EntityId): Int =
        combatDamage(state, target) + StackDamage.aimedAt(state, target)

    private fun combatDamage(state: GameState, target: EntityId): Int {
        val projected = state.projectedState
        if (target in state.turnOrder) {
            return state.getBattlefield().filter { state.getEntity(it)?.get<AttackingComponent>()?.defenderId == target }
                .sumOf { attacker ->
                    val blocked = state.getEntity(attacker)?.get<BlockedComponent>()
                    when {
                        blocked == null -> CombatMath.damageOverCombat(projected, attacker)
                        projected.hasKeyword(attacker, Keyword.TRAMPLE) -> CombatMath.trampleSpill(
                            projected, attacker, blocked.blockerIds.filter(state.getBattlefield()::contains),
                            CombatMath.combatHits(projected, attacker),
                        )
                        else -> 0
                    }
                }
        }
        return opposing(state, target).sumOf { source ->
            val damage = CombatMath.damageOverCombat(projected, source)
            // A blocked trampler only needs to spend lethal damage on the creature in its way.
            val spills = projected.hasKeyword(source, Keyword.TRAMPLE) && state.getEntity(source)?.has<BlockedComponent>() == true
            if (spills) damage.coerceAtMost(CombatMath.lethalShare(projected, source, target)) else damage
        }
    }

    /** The creatures fighting the creature [target]: its blockers, or what it blocks. */
    private fun opposing(state: GameState, target: EntityId): List<EntityId> {
        val fighter = state.getEntity(target)
        val fighting = fighter?.get<BlockingComponent>()?.blockedAttackerIds ?: fighter?.get<BlockedComponent>()?.blockerIds
        return fighting.orEmpty().filter(state.getBattlefield()::contains)
    }
}
