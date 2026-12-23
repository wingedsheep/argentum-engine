package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.core.PendingAttackPermanentCost
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.cost.SacrificeCostLegality
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AttackPermanentCostAction
import com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost

/**
 * The permanent cost of declaring an attacker — [CantAttackUnlessPermanentCost], Leviathan's "this
 * creature can't attack unless you sacrifice two Islands" and Floodtide Serpent's "can't attack
 * unless you return an enchantment you control to its owner's hand". A restriction checked at CR 508.1c whose
 * cost is determined and paid at CR 508.1h–j, not an optional attack cost (CR 508.1g).
 *
 * One place for both halves of the rule so they cannot drift: the *affordability* check that makes
 * an unpayable declaration illegal ([com.wingedsheep.engine.mechanics.combat.rules.CantAttackUnlessPermanentCostRule])
 * and the *payment* pause in [AttackPhaseManager]. When they disagree, a player is either offered a
 * choice they can't complete or blocked from an attack they could have paid for.
 */
object AttackPermanentCosts {

    /**
     * The first permanent-cost requirement [attackerId] owes, or null when it has none. A creature can
     * owe both a printed cost and one or more battlefield-wide ones; [requirementsFor] lists them all.
     */
    fun requirementFor(
        state: GameState,
        attackerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): CantAttackUnlessPermanentCost? =
        requirementsFor(state, listOf(attackerId), cardRegistry, predicateEvaluator).firstOrNull()?.second

    /**
     * Permanents [attackingPlayer] controls (projected control, so a stolen permanent can pay and
     * one an opponent took can't) that could pay [requirement]. The attacking creature itself is
     * excluded for costs it carries itself. A battlefield-wide one allows sacrificing an attacking land,
     * including the attacker itself. It then simply doesn't attack (CR 508.1k makes
     * only chosen creatures still under the player's control attacking creatures).
     */
    fun eligiblePermanents(
        state: GameState,
        attackingPlayer: EntityId,
        attackerId: EntityId,
        requirement: CantAttackUnlessPermanentCost,
        predicateEvaluator: PredicateEvaluator
    ): List<EntityId> {
        val projected = state.projectedState
        val context = PredicateContext(controllerId = attackingPlayer, sourceId = attackerId)
        return state.controlledBattlefield(attackingPlayer).filter { candidate ->
            (candidate != attackerId || requirement.attackers != null) &&
                // Attack costs are neither casting nor activation costs (Angel of Jubilation).
                (requirement.action != AttackPermanentCostAction.SACRIFICE ||
                    SacrificeCostLegality.canBeSacrificed(state, candidate)) &&
                predicateEvaluator.matches(
                    state, projected, candidate, requirement.filter, context
                )
        }
    }

    /**
     * Every declared attacker that owes a permanent cost, paired with its requirement, in declaration
     * order. A battlefield-wide cost matches attackers after continuous effects, and several of them stack.
     * The statics are gathered once per projection: attack legality asks this for every candidate attacker,
     * and almost no board has one.
     */
    fun requirementsFor(
        state: GameState,
        attackers: Collection<EntityId>,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): List<Pair<EntityId, CantAttackUnlessPermanentCost>> {
        val projected = state.projectedState
        val costs = projected.attackPermanentCosts
            ?: CombatStaticScan.collect(state, cardRegistry, predicateEvaluator) { it as? CantAttackUnlessPermanentCost }
                .also { projected.attackPermanentCosts = it }
        if (costs.isEmpty()) return emptyList()
        return attackers.flatMap { attacker ->
            costs.filter { (holder, controller, ability) ->
                ability.attackers?.let {
                    predicateEvaluator.matches(
                        state, projected, attacker, it, PredicateContext(controllerId = controller, sourceId = holder)
                    )
                } ?: (attacker == holder)
            }.map { attacker to it.ability }
        }
    }

    /**
     * The first declared attacker whose cost can't be paid alongside the others', or null when
     * every cost can be paid at once. Each attacker's own check ([eligiblePermanents]) only asks
     * whether *its* cost is payable; two Floodtide Serpents beside one enchantment each pass it
     * but can't both be paid.
     */
    fun unaffordableAttacker(
        state: GameState,
        attackingPlayer: EntityId,
        attackers: Collection<EntityId>,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): EntityId? {
        val costs = requirementsFor(state, attackers, cardRegistry, predicateEvaluator)
        if (costs.isEmpty()) return null
        return firstUnmatched(
            state, attackingPlayer, costs.map { (id, req) -> Owed(id, req, req.count) }, emptySet(), predicateEvaluator
        )
    }

    /**
     * The permanents that may pay one unit of [payingAttacker]'s cost now without stranding a
     * later payment: every eligible permanent after whose removal the rest of this cost
     * ([count] − 1) and every [remaining] cost can still be paid together. Costs are paid one
     * attacker at a time, so without this a first choice could take the only permanent a later
     * attacker's cost could use.
     */
    fun payableOptions(
        state: GameState,
        attackingPlayer: EntityId,
        payingAttacker: EntityId,
        requirement: CantAttackUnlessPermanentCost,
        count: Int,
        remaining: List<PendingAttackPermanentCost>,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): List<EntityId> {
        val eligible = eligiblePermanents(state, attackingPlayer, payingAttacker, requirement, predicateEvaluator)
        val later = owedFor(state, remaining, cardRegistry, predicateEvaluator)
        if (later.isEmpty() && count <= eligible.size) return eligible
        val rest = listOf(Owed(payingAttacker, requirement, count - 1)) + later
        return eligible.filter { candidate ->
            firstUnmatched(state, attackingPlayer, rest, setOf(candidate), predicateEvaluator) == null
        }
    }

    /** Whether every [remaining] cost can still be paid together in [state]. */
    fun remainingAffordable(
        state: GameState,
        attackingPlayer: EntityId,
        remaining: List<PendingAttackPermanentCost>,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): Boolean = firstUnmatched(
        state, attackingPlayer, owedFor(state, remaining, cardRegistry, predicateEvaluator), emptySet(), predicateEvaluator
    ) == null

    private data class Owed(val attackerId: EntityId, val requirement: CantAttackUnlessPermanentCost, val count: Int)

    private fun owedFor(
        state: GameState,
        remaining: List<PendingAttackPermanentCost>,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator,
    ): List<Owed> = remaining.mapNotNull { pending ->
        (pending.requirement ?: requirementFor(state, pending.attackerId, cardRegistry, predicateEvaluator))
            ?.let { Owed(pending.attackerId, it, pending.count) }
    }

    /**
     * Each owed permanent is a slot matched to a distinct eligible permanent not in [excluded]
     * (bipartite matching by Kuhn's augmenting paths) — exact even when the filters overlap only
     * partly. Returns the attacker of the first slot left unmatched, or null when all are. Tiny in
     * practice: a handful of slots over a handful of permanents.
     */
    private fun firstUnmatched(
        state: GameState,
        attackingPlayer: EntityId,
        owed: List<Owed>,
        excluded: Set<EntityId>,
        predicateEvaluator: PredicateEvaluator,
    ): EntityId? {
        val slots = owed.flatMap { (attackerId, requirement, count) ->
            if (count <= 0) return@flatMap emptyList()
            val eligible = eligiblePermanents(state, attackingPlayer, attackerId, requirement, predicateEvaluator)
                .filter { it !in excluded }
            List(count) { attackerId to eligible }
        }
        val holderOf = HashMap<EntityId, Int>()
        fun assign(slot: Int, seen: MutableSet<EntityId>): Boolean {
            for (candidate in slots[slot].second) {
                if (!seen.add(candidate)) continue
                val holder = holderOf[candidate]
                if (holder == null || assign(holder, seen)) {
                    holderOf[candidate] = slot
                    return true
                }
            }
            return false
        }
        for (slot in slots.indices) {
            if (!assign(slot, mutableSetOf())) return slots[slot].first
        }
        return null
    }

    /** The payment prompt: "Sacrifice 2 Islands to attack with Leviathan". */
    fun prompt(requirement: CantAttackUnlessPermanentCost, count: Int, attackerName: String): String {
        val what = "$count ${requirement.filter.description}"
        return when (requirement.action) {
            AttackPermanentCostAction.SACRIFICE -> "Sacrifice $what to attack with $attackerName"
            AttackPermanentCostAction.RETURN_TO_HAND ->
                "Return $what to its owner's hand to attack with $attackerName"
        }
    }
}
