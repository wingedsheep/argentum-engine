package com.wingedsheep.ai.engine

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.AttackPermanentCosts
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.mechanics.combat.CombatTaxes
import com.wingedsheep.engine.mechanics.combat.JointAttackRequirements
import com.wingedsheep.engine.mechanics.combat.OpponentsMustAttackYouRequirement
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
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
            val defenders = CombatDefenders.attackTargets(state, state.projectedState, playerId)
            for (attacker in candidateOrder(state, validAttackers)) {
                val defender = defenders.firstOrNull { canAttack(attacker, it) } ?: continue
                return withJoiningAttackers(state, cardRegistry, playerId, mapOf(attacker to defender), validAttackers, canAttack)
            }
        }
        val required = requiredPlayers(state, cardRegistry, playerId)
        if (required.isEmpty()) return withJoiningAttackers(state, cardRegistry, playerId, plan, validAttackers, canAttack)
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
        return withJoiningAttackers(state, cardRegistry, playerId, repaired, validAttackers, canAttack)
    }

    /**
     * Completes a nonempty [plan] with every creature another attacker obliges to join it
     * ([JointAttackRequirements]: Ekundu Cyclops, Magnetic Web, War's Toll, Viashino Bey). The requirement
     * depends on the plan, so the engine can't list it as mandatory up front. A creature that joins
     * can bring in others, so this repeats until nothing more is bound.
     *
     * Only an attack that costs nothing is required (CR 508.1d). Adding a taxed creature here would
     * undo [CombatTaxBudget]'s trim: the player declines what they can't pay and proposes it again.
     */
    fun withJoiningAttackers(
        state: GameState,
        cardRegistry: CardRegistry?,
        playerId: EntityId,
        plan: Map<EntityId, EntityId>,
        validAttackers: List<EntityId>,
        canAttack: (EntityId, EntityId) -> Boolean,
    ): Map<EntityId, EntityId> {
        if (plan.isEmpty() || cardRegistry == null) return plan
        val predicates = PredicateEvaluator(cardRegistry)
        val joint = JointAttackRequirements(state, cardRegistry, predicates)
        val waiting = validAttackers.filterTo(mutableListOf()) { it !in plan && joint.mayBind(it) }
        if (waiting.isEmpty()) return plan
        // Planeswalkers and battles too, as the engine asks: a tax on attacking the player often leaves them free.
        val defenders = (plan.values + CombatDefenders.attackTargets(state, state.projectedState, playerId)).distinct()
        fun attacksFreely(attacker: EntityId, defender: EntityId) = canAttack(attacker, defender) &&
            CombatTaxes.attackCosts(state, cardRegistry, mapOf(attacker to defender), state.projectedState, predicates).isEmpty() &&
            AttackPermanentCosts.requirementFor(state, attacker, cardRegistry, predicates) == null
        val joined = plan.toMutableMap()
        do {
            val bound = waiting.filter { joint.binds(it, joined.keys) }
            waiting.removeAll(bound)
            for (attacker in bound) defenders.firstOrNull { attacksFreely(attacker, it) }?.let { joined[attacker] = it }
        } while (bound.isNotEmpty())
        return joined
    }
}
