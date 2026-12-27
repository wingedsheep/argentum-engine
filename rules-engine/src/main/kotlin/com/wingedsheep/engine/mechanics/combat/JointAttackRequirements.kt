package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.JoinAttackOf
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Attack requirements that bind only once the declaration names some other attacker: "if a creature
 * you control attacks, this creature also attacks if able" ([AbilityFlag.MUST_ATTACK_WITH_OTHERS],
 * Ekundu Cyclops) and a [MustAttack] group that [joins][MustAttack.joins] one of its members
 * (Magnetic Web), one its own controller controls (War's Toll) or its source (Viashino Bey).
 *
 * This only says whom the requirements bind. Whether the creature is able to attack is the caller's
 * question. Build once per declaration, ask per creature, like [GoadRules].
 */
class JointAttackRequirements(
    private val state: GameState,
    registry: CardRegistry,
    private val predicates: PredicateEvaluator,
) {
    private val projected = state.projectedState

    private val groups = CombatStaticScan.collect(state, registry, predicates) { ability ->
        (ability as? MustAttack)?.takeIf { it.joins != null }
    }

    /** Whether any declaration could bind [candidate] — cheap enough to filter with. */
    fun mayBind(candidate: EntityId): Boolean =
        groups.isNotEmpty() || projected.hasKeyword(candidate, AbilityFlag.MUST_ATTACK_WITH_OTHERS)

    /** Whether the attackers in [declared] other than [candidate] itself require it to join them. */
    fun binds(candidate: EntityId, declared: Collection<EntityId>): Boolean {
        val others = declared.filter { it != candidate }
        if (others.isEmpty()) return false
        if (projected.hasKeyword(candidate, AbilityFlag.MUST_ATTACK_WITH_OTHERS) &&
            others.any { sameController(it, candidate) }
        ) return true
        return groups.any { group ->
            fun member(id: EntityId) = CombatStaticScan.covers(
                state, predicates, group.holder, group.controller, group.ability.filter, id
            )
            member(candidate) && when (group.ability.joins) {
                JoinAttackOf.AnyMember -> others.any(::member)
                JoinAttackOf.MemberWithSameController -> others.any { sameController(it, candidate) && member(it) }
                JoinAttackOf.Source -> group.holder in others
                null -> false
            }
        }
    }

    private fun sameController(one: EntityId, other: EntityId): Boolean =
        projected.getController(one) == projected.getController(other)
}
