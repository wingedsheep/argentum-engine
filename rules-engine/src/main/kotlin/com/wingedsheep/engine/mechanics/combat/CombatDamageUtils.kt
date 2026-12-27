package com.wingedsheep.engine.mechanics.combat

import com.wingedsheep.engine.mechanics.matchesStaticGroup
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.AssignDamageEqualToToughness

/**
 * Helpers for calculating the amount of combat damage a creature assigns.
 *
 * Most creatures assign damage equal to their power, but some cards
 * (Doran the Siege Tower, Bark of Doran) substitute toughness — either
 * always or only when toughness exceeds power.
 */
internal object CombatDamageUtils {

    /** Which side of combat a damage source is on, for [combatDamageChooser]. */
    enum class CombatSide { ATTACKER, BLOCKER }

    /**
     * Who divides a source's combat damage.
     *
     * @property playerId The player who chooses this source's damage division.
     * @property orderConstrained False only when banding (CR 702.22j/k) handed the division to
     *   the other player. Surfaced on [com.wingedsheep.engine.core.DamageEdge.orderConstrained]
     *   so clients can recognise a banding-inverted source; it gates nothing, since CR 510.1c/d
     *   no longer have a damage-assignment order.
     */
    data class DamageChooser(val playerId: EntityId, val orderConstrained: Boolean)

    /**
     * Resolve who assigns [sourceId]'s combat damage, applying the banding inversions
     * (CR 702.22j/k) on top of the normal CR 510.1c/d defaults. This single entry point replaces the older split of
     * `damageAssignmentChooser` / `blockerDamageAssignmentChooser` / `attackerBandHasBanding`.
     *
     * - [ATTACKER][CombatSide.ATTACKER]: default is the attacking player. If any creature
     *   blocking [sourceId] has banding (or two of them form a "bands with other" pair —
     *   [BandsWithOtherRules.invertsDamageAssignment]), CR 702.22j hands the division to the
     *   defending player.
     * - [BLOCKER][CombatSide.BLOCKER]: default is the blocker's controller ([defaultChooser]).
     *   If any attacker [sourceId] is blocking has banding, CR 702.22k hands the division to the
     *   active player.
     */
    fun combatDamageChooser(
        state: GameState,
        projected: ProjectedState,
        sourceId: EntityId,
        side: CombatSide,
        defaultChooser: EntityId,
        activePlayerId: EntityId,
    ): DamageChooser = when (side) {
        CombatSide.ATTACKER -> attackerDamageChooser(state, projected, sourceId, defaultChooser)
        CombatSide.BLOCKER -> blockerDamageChooser(state, projected, sourceId, defaultChooser, activePlayerId)
    }

    private fun attackerDamageChooser(
        state: GameState,
        projected: ProjectedState,
        attackerId: EntityId,
        defaultChooser: EntityId,
    ): DamageChooser {
        val container = state.getEntity(attackerId) ?: return DamageChooser(defaultChooser, orderConstrained = true)
        val blockedBy = container.get<BlockedComponent>()
        val battlefield = state.getBattlefield()
        val liveBlockers = blockedBy?.blockerIds?.filter { it in battlefield }.orEmpty()
        // Defensive Formation applies only to attacks on the player, not their planeswalkers or battles.
        val attacked = container.get<AttackingComponent>()?.defenderId
        if (attacked != null && attacked in state.turnOrder && liveBlockers.isNotEmpty() && battlefield.any {
                projected.getController(it) == attacked && projected.hasKeyword(it, AbilityFlag.DEFENDER_ASSIGNS_ATTACKER_DAMAGE)
            }) {
            return DamageChooser(attacked, orderConstrained = false)
        }
        if (!BandsWithOtherRules.invertsDamageAssignment(state, projected, liveBlockers)) {
            return DamageChooser(defaultChooser, orderConstrained = true)
        }

        // CR 702.22j: the defending player divides this attacker's damage "as they choose".
        val defenderId = container.get<AttackingComponent>()?.defenderId
        // A battle's defending player is its protector (CR 310.9d), not its controller.
        val chooser = defenderId?.let { CombatDefenders.defendingPlayerOf(state, it) } ?: defaultChooser
        return DamageChooser(chooser, orderConstrained = false)
    }

    private fun blockerDamageChooser(
        state: GameState,
        projected: ProjectedState,
        blockerId: EntityId,
        defaultChooser: EntityId,
        activePlayerId: EntityId,
    ): DamageChooser {
        val blocking = state.getEntity(blockerId)?.get<BlockingComponent>()
            ?: return DamageChooser(defaultChooser, orderConstrained = true)
        // CR 702.22k: if any blocked attacker has banding — or the blocked attackers include a
        // [quality] creature with "bands with other [quality]" and another [quality] creature —
        // the active player divides this blocker's damage "as they choose".
        val liveAttackers = blocking.blockedAttackerIds.filter { it in state.getBattlefield() }
        return if (BandsWithOtherRules.invertsDamageAssignment(state, projected, liveAttackers)) {
            DamageChooser(activePlayerId, orderConstrained = false)
        } else {
            DamageChooser(defaultChooser, orderConstrained = true)
        }
    }

    /**
     * Returns the combat damage amount that [creatureId] assigns this step.
     *
     * Defaults to the creature's projected power. If the creature (or any
     * permanent attached to it) has [AssignDamageEqualToToughness] and that
     * ability's condition holds, returns projected toughness instead.
     */
    fun getAssignedCombatDamage(
        state: GameState,
        projected: ProjectedState,
        creatureId: EntityId,
        cardRegistry: CardRegistry?,
        predicateEvaluator: PredicateEvaluator
    ): Int {
        // "It assigns no combat damage this turn" (Farrel's Zealot and its Fallen Empires kin).
        // Checked before anything else and ahead of the cardRegistry short-circuit: the creature
        // assigns nothing at all, which is not the same as its damage being prevented — no damage
        // event happens, so no damage trigger fires and nothing is left for trample to spill.
        if (projected.hasKeyword(creatureId, AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE)) return 0

        val power = projected.getPower(creatureId) ?: 0
        if (cardRegistry == null) return powerForAssignment(projected, creatureId, power)

        // The toughness > power gate compares the creature's real (possibly negative) power.
        val toughness = projected.getToughness(creatureId) ?: 0
        return if (toughnessDamageSource(state, projected, creatureId, cardRegistry, power, toughness, predicateEvaluator = predicateEvaluator) != null) {
            toughness.coerceAtLeast(0)
        } else {
            powerForAssignment(projected, creatureId, power)
        }
    }

    /**
     * "If its power is negative, it assigns combat damage as though its power were positive"
     * (Loot, the Anomaly — [AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_ABSOLUTE_POWER]). CR 510.1a has a
     * creature whose power is 0 or less assign no combat damage at all; the flag reads a negative
     * power as its absolute value for the assignment only, leaving the characteristic untouched.
     */
    fun powerForAssignment(projected: ProjectedState, creatureId: EntityId, power: Int): Int =
        if (power < 0 && projected.hasKeyword(creatureId, AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_ABSOLUTE_POWER)) {
            -power
        } else {
            power
        }

    /**
     * What makes a creature assign combat damage equal to its toughness rather than its power.
     * [sourceId] is the permanent whose static ability does it (Tapestry Warden, Doran, Bark of
     * Doran — the creature itself for a Self-scoped one), or `null` for the granted
     * [AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS] flag (Bill the Pony), which names no permanent.
     */
    data class ToughnessDamageSource(val sourceId: EntityId?)

    /**
     * Whether [creatureId] assigns combat damage equal to its toughness right now, and what makes
     * it — the read the client view uses to show the substitution ahead of combat. Reads the same
     * rules as [getAssignedCombatDamage], so the readout can't drift from what combat deals; `null`
     * when it assigns by power, or assigns no combat damage at all.
     */
    fun toughnessDamageSource(
        state: GameState,
        projected: ProjectedState,
        creatureId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): ToughnessDamageSource? {
        if (projected.hasKeyword(creatureId, AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE)) return null
        val power = projected.getPower(creatureId) ?: return null
        val toughness = projected.getToughness(creatureId) ?: return null
        return toughnessDamageSource(state, projected, creatureId, cardRegistry, power, toughness, predicateEvaluator)
    }

    private fun toughnessDamageSource(
        state: GameState,
        projected: ProjectedState,
        creatureId: EntityId,
        cardRegistry: CardRegistry,
        power: Int,
        toughness: Int,
        predicateEvaluator: PredicateEvaluator
    ): ToughnessDamageSource? {
        // Floating / granted flag (e.g., Bill the Pony's "Until end of turn, target creature you
        // control assigns combat damage equal to its toughness rather than its power"). Granted via
        // Effects.GrantKeyword(AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS); unconditional, so no
        // toughness > power gate. Stored as a projected keyword string.
        if (projected.hasKeyword(creatureId, AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS)) return ToughnessDamageSource(null)

        val grants = CombatStaticScan.collect(state, cardRegistry, predicateEvaluator) {
            it as? AssignDamageEqualToToughness
        }
        for ((holder, controller, ability) in grants) {
            if (ability.onlyWhenToughnessGreaterThanPower && toughness <= power) continue
            if (predicateEvaluator.matchesStaticGroup(state, projected, holder, creatureId, ability.filter, controller)) {
                return ToughnessDamageSource(holder)
            }
        }
        return null
    }

    /** Whether a creature assigns its combat damage as though it weren't blocked. */
    enum class UnblockedAssignment {
        /** It assigns to its blockers, as usual. */
        NONE,

        /** Whoever assigns its combat damage chooses, in each combat damage step. */
        OPTIONAL,

        /** It does, and nobody is asked. */
        REQUIRED,
    }

    /**
     * Whether [creatureId] assigns its combat damage as though it weren't blocked, or may
     * ([AssignCombatDamageAsUnblocked]). One that leaves no choice beats any that do.
     *
     * Two shapes carry it: the creature's own ability (Thorn Elemental, `filter = source()`), and a
     * battlefield-scoped one on any permanent that covers the creature (Zilortha, Apex of Ikoria:
     * "for each non-Human creature you control, you may have that creature assign its combat
     * damage as though it weren't blocked"). Both read printed abilities and ones granted at
     * runtime ([ProjectedState.liveStaticGrants]). A face-down permanent has no abilities
     * (CR 708.2a), so it never *carries* the ability — but it can still be *covered* by a face-up
     * source's battlefield-scoped one.
     */
    fun assignsAsThoughUnblocked(
        state: GameState,
        projected: ProjectedState,
        creatureId: EntityId,
        cardRegistry: CardRegistry,
        predicateEvaluator: PredicateEvaluator
    ): UnblockedAssignment {
        val covering = CombatStaticScan.collect(state, cardRegistry, predicateEvaluator, includePlayerGrants = true) {
            it as? AssignCombatDamageAsUnblocked
        }.filter { (holder, controller, ability) ->
            predicateEvaluator.matchesStaticGroup(state, projected, holder, creatureId, ability.filter, controller)
        }
        return when {
            covering.isEmpty() -> UnblockedAssignment.NONE
            covering.any { (_, _, ability) -> !ability.optional } -> UnblockedAssignment.REQUIRED
            else -> UnblockedAssignment.OPTIONAL
        }
    }
}
