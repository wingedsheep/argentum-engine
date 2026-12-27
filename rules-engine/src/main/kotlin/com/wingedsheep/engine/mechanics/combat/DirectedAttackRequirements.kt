package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.combat.MustAttackDefendersThisTurnComponent
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustAttackDefender

/**
 * The players a [MustAttack] naming a specific defender tells each creature to attack — "All
 * creatures attack enchanted creature's controller each combat if able" (Public Enemy,
 * [MustAttackDefender.EnchantedCreatureController]). The named player is read live: the projected
 * controller of whatever the ability's holder is attached to. A holder attached to nothing names
 * nobody.
 *
 * It also reads the per-creature mark a resolved effect leaves naming the defender to attack —
 * encore's "a token … that attacks that opponent this turn if able" (CR 702.141a) or Gideon,
 * Battle-Forged's "attacks Gideon during its controller's next turn if able"
 * ([MustAttackDefendersThisTurnComponent]), and the projected requirement a resolved group effect
 * leaves naming its source — Gideon Jura's "creatures that player controls attack Gideon Jura if
 * able" ([MustAttackDefender.Source], `ProjectedState.mustAttackDefenders`). All are the same kind
 * of requirement: attack this defender if able. Marks and the group effect name planeswalkers;
 * the statics name players.
 *
 * This only says whom the requirements *name*; [AttackPhaseManager] decides which of them can
 * bind the creature this combat (a defender it could attack at no cost — CR 508.1d).
 * Build once per declaration, ask per creature, like [GoadRules].
 */
class DirectedAttackRequirements(
    private val state: GameState,
    registry: CardRegistry,
    private val predicates: PredicateEvaluator,
) {
    private val entries = CombatStaticScan.collect(state, registry, predicates) { ability ->
        (ability as? MustAttack)?.takeIf {
            it.defender == MustAttackDefender.EnchantedCreatureController ||
                it.defender == MustAttackDefender.OpponentWithMostLife ||
                it.defender == MustAttackDefender.NotedPlayer
        }
    }

    private val hasMarks: Boolean = state.getBattlefield().any {
        state.getEntity(it)?.has<MustAttackDefendersThisTurnComponent>() == true
    }

    private val projected = state.projectedState

    // A player has no zone-change identity. Retain the named seat for the duration of the mark.
    private val playerMarks = state.floatingEffects.mapNotNull { floating ->
        val mark = floating.effect.modification as? com.wingedsheep.engine.mechanics.layers.SerializableModification.SetMustAttack
            ?: return@mapNotNull null
        val player = mark.namedPlayer ?: return@mapNotNull null
        if (player !in state.turnOrder) return@mapNotNull null
        val ids = floating.effect.dynamicGroupFilter?.let { group ->
            // Rules that govern combat keep applying to later arrivals (CR 611.2c).
            // The named player and the group's controller were fixed at resolution.
            state.getBattlefield().filterTo(mutableSetOf()) { id ->
                CombatStaticScan.covers(
                    state, predicates, floating.sourceId ?: floating.controllerId,
                    floating.controllerId, group, id
                )
            }
        } ?: floating.effect.affectedEntities
        ids to player
    }

    private val hasProjected: Boolean = state.getBattlefield().any { projected.mustAttackDefenders(it).isNotEmpty() }

    /** No such requirement is in play — the overwhelmingly common case. */
    val isEmpty: Boolean get() = entries.isEmpty() && !hasMarks && !hasProjected && playerMarks.isEmpty()

    /**
     * Defenders — players, or planeswalkers a mark or group effect names — [creatureId] is told
     * to attack. A named object that has left the battlefield, or became a new object, names nobody.
     */
    fun namedDefendersOf(creatureId: EntityId): Set<EntityId> {
        val named = mutableSetOf<EntityId>()
        if (hasMarks) {
            state.getEntity(creatureId)?.get<MustAttackDefendersThisTurnComponent>()?.let { marks ->
                named.addAll(marks.defenders.current(state))
                named.addAll(marks.thisCombat.current(state))
            }
        }
        if (hasProjected) {
            projected.mustAttackDefenders(creatureId).filter(state::isCurrentObject).mapTo(named) { it.entityId }
        }
        for ((ids, defender) in playerMarks) if (creatureId in ids) named.add(defender)
        return entries.mapNotNullTo(named) { entry ->
            if (!CombatStaticScan.covers(state, predicates, entry.holder, entry.controller, entry.ability.filter, creatureId)) {
                return@mapNotNullTo null
            }
            if (entry.ability.defender == MustAttackDefender.NotedPlayer) {
                state.getEntity(entry.controller)?.get<com.wingedsheep.engine.state.components.player.DraftNotesComponent>()
                    ?.trackers?.filterTo(named) { it in state.getOpponents(entry.controller) }
                return@mapNotNullTo null
            }
            if (entry.ability.defender == MustAttackDefender.OpponentWithMostLife) {
                val opponents = state.getOpponents(entry.controller)
                val highest = opponents.maxOfOrNull(state::lifeTotal)
                opponents.filterTo(named) { state.lifeTotal(it) == highest }
                return@mapNotNullTo null
            }
            val attached = state.getEntity(entry.holder)?.get<AttachedToComponent>()?.targetId
                ?: return@mapNotNullTo null
            projected.getController(attached)
        }
    }
}
