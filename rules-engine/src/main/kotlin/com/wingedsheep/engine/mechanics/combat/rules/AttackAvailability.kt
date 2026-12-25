package com.wingedsheep.engine.mechanics.combat.rules

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.combat.CombatDefenders
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.sdk.model.EntityId

/**
 * Whether a creature can attack at least one player, planeswalker or battle under the individual
 * attack restrictions (CR 508.1). Both summoning sickness and defender can be waived against
 * specific defenders, so the same defender must pass every rule. Restrictions involving the full
 * group of attackers are decided when attackers are declared.
 *
 * The caller is a cost enumerator: tapping a creature to pay Crew N / Saddle N / Teamwork N takes it
 * out of combat, because an attacker must be untapped. Surfacing this on each candidate lets the
 * client spend the creatures that weren't going to attack anyway.
 */
object AttackAvailability {

    /**
     * Whether [entityId] has a legal attack for [playerId] in [state].
     * [projected] must be the projection the caller is already working with — attack legality reads
     * projected types, keywords and controller, so base state would miss animated lands, granted
     * haste, and control changes.
     */
    fun canAttack(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
        playerId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): Boolean {
        val ctx = AttackCheckContext(
            state = state,
            projected = projected,
            attackerId = entityId,
            attackingPlayer = playerId,
            cardRegistry = cardRegistry
        )
        if (defaultAttackRestrictionRules(predicateEvaluator).any { it.check(ctx) != null }) return false
        val defenderRules = defaultAttackDefenderRules(predicateEvaluator)
        return CombatDefenders.attackTargets(state, projected, playerId).any { defenderId ->
            defenderRules.all { it.check(ctx, defenderId) == null }
        }
    }
}
