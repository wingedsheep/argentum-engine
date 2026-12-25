package com.wingedsheep.ai.engine

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.OpponentsMustAttackYouRequirement
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.model.EntityId

/**
 * Makes a planned attack obey "each opponent must attack you … with at least one creature"
 * ([com.wingedsheep.sdk.scripting.OpponentsMustAttackYou], Trove of Temptation).
 *
 * That requirement names no creature, so it never arrives as `mandatoryAttackers`; a plan built
 * from the combat heuristics (or the empty "don't attack" plan) is rejected by the engine. For each
 * required player the plan doesn't already attack, this sends the cheapest spare attacker at them —
 * or, with no spare, redirects the cheapest planned one — keeping the rest of the plan.
 */
object AttackRequirementRepair {

    /** [candidates] in the order to try them for one required player: lowest power first. */
    fun candidateOrder(state: GameState, candidates: Collection<EntityId>): List<EntityId> {
        val projected = state.projectedState
        return candidates.sortedBy { projected.getPower(it) ?: 0 }
    }

    /** The players [playerId] must attack this combat, empty in the overwhelmingly common case. */
    fun requiredPlayers(state: GameState, cardRegistry: CardRegistry?, playerId: EntityId): List<EntityId> {
        if (cardRegistry == null) return emptyList()
        return OpponentsMustAttackYouRequirement.requiringPlayers(
            state, cardRegistry, PredicateEvaluator(cardRegistry), playerId
        )
    }

    fun repair(
        state: GameState,
        cardRegistry: CardRegistry?,
        playerId: EntityId,
        plan: Map<EntityId, EntityId>,
        validAttackers: List<EntityId>,
        mandatory: Set<EntityId> = emptySet(),
        /** Whether the engine lets this attacker attack this player (per-defender restrictions). */
        canAttack: (EntityId, EntityId) -> Boolean = { _, _ -> true },
    ): Map<EntityId, EntityId> {
        if (plan.isEmpty() && cardRegistry != null && OpponentsMustAttackYouRequirement.requiringPlayers(
                state, cardRegistry, PredicateEvaluator(cardRegistry), playerId, anyDefender = true
            ).isNotEmpty() && requiredPlayers(state, cardRegistry, playerId).isEmpty()) {
            val defenders = com.wingedsheep.engine.mechanics.combat.CombatDefenders.attackTargets(
                state, state.projectedState, playerId
            )
            for (attacker in candidateOrder(state, validAttackers)) {
                val defender = defenders.firstOrNull { canAttack(attacker, it) } ?: continue
                return withJoiningAttackers(state, mapOf(attacker to defender), validAttackers, canAttack)
            }
        }
        val required = requiredPlayers(state, cardRegistry, playerId)
        if (required.isEmpty()) return withJoiningAttackers(state, plan, validAttackers, canAttack)
        val projected = state.projectedState
        val repaired = plan.toMutableMap()
        for (player in required) {
            if (repaired.values.any { OpponentsMustAttackYouRequirement.isAttackOn(state, projected, it, player) }) {
                continue
            }
            val spare = candidateOrder(state, validAttackers.filter { it !in repaired && canAttack(it, player) })
            // Never redirect an attacker that is already what satisfies another required player.
            val redirectable = candidateOrder(state, repaired.filter { (attacker, defender) ->
                attacker !in mandatory && canAttack(attacker, player) &&
                    required.none { OpponentsMustAttackYouRequirement.isAttackOn(state, projected, defender, it) }
            }.keys)
            val pick = spare.firstOrNull() ?: redirectable.firstOrNull() ?: continue
            repaired[pick] = player
        }
        return withJoiningAttackers(state, repaired, validAttackers, canAttack)
    }

    /**
     * Adds every creature that must attack whenever another of its controller's creatures does
     * ([AbilityFlag.MUST_ATTACK_WITH_OTHERS], Ekundu Cyclops) to a nonempty [plan]. The requirement
     * depends on the plan, so the engine can't list it as mandatory up front.
     */
    fun withJoiningAttackers(
        state: GameState,
        plan: Map<EntityId, EntityId>,
        validAttackers: List<EntityId>,
        canAttack: (EntityId, EntityId) -> Boolean,
    ): Map<EntityId, EntityId> {
        if (plan.isEmpty()) return plan
        val projected = state.projectedState
        val joining = validAttackers.filter {
            it !in plan && projected.hasKeyword(it, AbilityFlag.MUST_ATTACK_WITH_OTHERS)
        }
        if (joining.isEmpty()) return plan
        val defenders = (plan.values + state.turnOrder).distinct()
        return plan + joining.mapNotNull { attacker ->
            defenders.firstOrNull { canAttack(attacker, it) }?.let { attacker to it }
        }
    }
}
