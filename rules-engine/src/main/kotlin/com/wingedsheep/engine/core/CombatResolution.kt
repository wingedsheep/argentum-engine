package com.wingedsheep.engine.core

import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The combat-damage resolution board (CR 510 / 702.22). A single bipartite graph that
 * replaces the old chain of per-attacker damage modals and the standalone blocker/attacker
 * ordering pre-step: attackers and blockers are nodes, defenders/planeswalkers/battles are
 * drain nodes, and each [DamageEdge] carries an engine-computed default amount the player can
 * adjust before confirming.
 *
 * There is no damage-assignment *order*: CR 510.1c/d let a creature blocked by (or blocking) two
 * or more creatures divide its combat damage among them as its controller chooses, so the
 * validator accepts any split within the source's power. The only lethal-first gate left is
 * CR 702.19b trample (every blocker assigned lethal damage, by whichever sources, before anything
 * reaches the drain: [LethalDamageTally]).
 * Banding (CR 702.22j/k) flips [DamageEdge.editableBy] to the other player; it does NOT lift the
 * trample gate.
 */

/** Which way a [DamageEdge] points. */
@Serializable
enum class DamageEdgeDirection {
    /** Attacker assigns to one of its blockers (CR 510.1c). */
    ATTACKER_TO_BLOCKER,

    /** Blocker assigns to one of the attackers it blocks (CR 510.1d). */
    BLOCKER_TO_ATTACKER,

    /** Trample / free-assignment overflow to the defending player (CR 702.19b drain). */
    ATTACKER_TO_PLAYER,

    /** Trample overflow to the attacked planeswalker. */
    ATTACKER_TO_PLANESWALKER,

    /** Trample overflow to the attacked battle. */
    ATTACKER_TO_BATTLE,
}

/** What kind of object a [ResolutionDefender] node represents. */
@Serializable
enum class ResolutionTargetKind { PLAYER, PLANESWALKER, BATTLE }

/**
 * One directed damage assignment from [sourceId] to [targetId], pre-filled with the
 * engine-computed default [amount].
 *
 * @property id Stable wire id (`"$sourceId->$targetId"`). Clients echo it back in the response;
 *   the engine never parses it — it reads [sourceId] / [targetId] off the cached edge instead.
 * @property amount Engine-computed default; the editor may change it within `[0, maximum]`.
 * @property maximum Cap for this edge — the source's available combat damage (its power, or
 *   toughness for Doran-style sources).
 * @property lethal What [targetId] needs from this source alone: 1 for a deathtouch source, otherwise
 *   the target's `lethalDamage`; 0 if lethal damage is already marked on it. A hint for clients: what
 *   the step's sources assign together is judged by [LethalDamageTally].
 * @property orderConstrained Historical name, kept for wire compatibility: false marks an edge
 *   whose division banding handed to the other player (CR 702.22j/k) and free-assignment edges.
 *   It no longer gates anything — CR 510.1c/d have no damage-assignment order — but clients use it
 *   to recognise banding-inverted sources.
 * @property isTrampleDrain True for a trample overflow edge to a player/planeswalker/battle;
 *   gated by CR 702.19b (every blocker at lethal first).
 * @property editableBy The player allowed to modify this edge. Banding flips this to the
 *   opposing player for the affected edges (CR 702.22j/k).
 */
@Serializable
data class DamageEdge(
    val id: String,
    val sourceId: EntityId,
    val targetId: EntityId,
    val direction: DamageEdgeDirection,
    val amount: Int,
    val maximum: Int,
    val lethal: Int,
    val orderConstrained: Boolean,
    val isTrampleDrain: Boolean,
    val editableBy: EntityId,
)

/** An attacker node on the board. */
@Serializable
data class ResolutionAttacker(
    val id: EntityId,
    val name: String,
    val power: Int,
    val toughness: Int,
    val hasTrample: Boolean,
    val hasDeathtouch: Boolean,
    val hasFirstStrike: Boolean,
    val hasDoubleStrike: Boolean,
    /** False for non-first-strike sources on the first-strike board (rendered greyed). */
    val dealsDamageThisStep: Boolean,
    /** Non-null when this attacker is part of a band (CR 702.22). */
    val bandId: String?,
    val attackedDefenderId: EntityId,
    val blockedByIds: List<EntityId>,
    /** Damage already marked (e.g. surviving first strike into the regular step). */
    val markedDamage: Int,
    /** Damage without deathtouch that would still be lethal to it, given what is marked (CR 120.6). */
    val lethalDamage: Int = (toughness - markedDamage).coerceAtLeast(0),
)

/** A blocker node on the board. */
@Serializable
data class ResolutionBlocker(
    val id: EntityId,
    val name: String,
    val power: Int,
    val toughness: Int,
    val hasDeathtouch: Boolean,
    val hasFirstStrike: Boolean,
    val hasDoubleStrike: Boolean,
    val dealsDamageThisStep: Boolean,
    val blockedAttackerIds: List<EntityId>,
    /** Display / default-fill order for the attackers this blocker blocks. */
    val orderedAttackers: List<EntityId>,
    val markedDamage: Int,
    /** Damage without deathtouch that would still be lethal to it, given what is marked (CR 120.6). */
    val lethalDamage: Int = (toughness - markedDamage).coerceAtLeast(0),
)

/** A drain target (player / planeswalker / battle) attacked by one or more attackers. */
@Serializable
data class ResolutionDefender(
    val id: EntityId,
    val kind: ResolutionTargetKind,
    val name: String,
    /** Life (player), loyalty (planeswalker), or defense (battle); null when not applicable. */
    val lifeOrLoyaltyOrDefense: Int?,
)

/**
 * The decision the engine pauses on for a combat damage step.
 *
 * @property coChooserId For the two-actor banding case (CR 702.22j + 702.22k together), the
 *   other player who owns the inverted edges. The resumer hands off to each chooser in turn via
 *   [CombatResolutionContinuation.pendingChoosers].
 * @property undecidedSourceIds Sources a later chooser has yet to divide. Their edges show the
 *   defaults, but nothing on them is assigned yet, so [playerId]'s tramplers can't count it as
 *   lethal damage (CR 702.19b).
 */
@Serializable
@SerialName("CombatResolutionDecision")
data class CombatResolutionDecision(
    override val id: String,
    override val playerId: EntityId,
    override val prompt: String,
    override val context: DecisionContext,
    val firstStrike: Boolean,
    val attackers: List<ResolutionAttacker>,
    val blockers: List<ResolutionBlocker>,
    val defenders: List<ResolutionDefender>,
    val edges: List<DamageEdge>,
    val coChooserId: EntityId? = null,
    val undecidedSourceIds: Set<EntityId> = emptySet(),
) : PendingDecision {

    /** An empty tally over this board's creatures. */
    fun lethalTally(): LethalDamageTally {
        val lethal = attackers.associate { it.id to it.lethalDamage } + blockers.associate { it.id to it.lethalDamage }
        val deathtouch = attackers.filter { it.hasDeathtouch }.map { it.id } + blockers.filter { it.hasDeathtouch }.map { it.id }
        return LethalDamageTally(lethalDamage = { lethal[it] ?: 1 }, hasDeathtouch = deathtouch.toSet()::contains)
    }
}

/**
 * What one combat damage step's sources have assigned to each creature so far, and whether it is
 * lethal. They are counted together (CR 702.19b), and any nonzero amount from a source with
 * deathtouch is lethal damage whoever else assigns to the creature (CR 702.2c). The converse holds
 * too: damage from a source without deathtouch is measured in full, even beside a deathtouch one.
 *
 * @param lethalDamage damage without deathtouch still lethal to a creature, given what is marked on it.
 */
class LethalDamageTally(
    private val lethalDamage: (EntityId) -> Int,
    private val hasDeathtouch: (EntityId) -> Boolean,
) {
    private val assigned = mutableMapOf<EntityId, Int>()
    private val touched = mutableSetOf<EntityId>()

    fun assign(sourceId: EntityId, targetId: EntityId, amount: Int) {
        if (amount <= 0) return
        assigned.merge(targetId, amount, Int::plus)
        if (hasDeathtouch(sourceId)) touched += targetId
    }

    fun isLethal(targetId: EntityId): Boolean =
        targetId in touched || (assigned[targetId] ?: 0) >= lethalDamage(targetId)

    /** What [sourceId] has to assign to [targetId] on top of the rest for the total to be lethal. */
    fun needed(sourceId: EntityId, targetId: EntityId): Int = when {
        isLethal(targetId) -> 0
        hasDeathtouch(sourceId) -> 1
        else -> lethalDamage(targetId) - (assigned[targetId] ?: 0)
    }

    /** [needed], where [prevented] of what is assigned to [targetId] is expected to be prevented. */
    fun neededThrough(prevented: Int, sourceId: EntityId, targetId: EntityId): Int = when {
        targetId in touched || lethalDamage(targetId) <= 0 -> 0
        hasDeathtouch(sourceId) -> if (isLethal(targetId)) 0 else 1 + prevented
        else -> (lethalDamage(targetId) + prevented - (assigned[targetId] ?: 0)).coerceAtLeast(0)
    }
}

/** A single (edge id -> chosen amount) entry in a [CombatResolutionResponse]. */
@Serializable
data class DamageEdgeAmount(val edgeId: String, val amount: Int)

/**
 * Response to a [CombatResolutionDecision].
 *
 * @property edges The chosen amounts. A chooser submits only the edges they own ([DamageEdge.editableBy]);
 *   the resumer filters out any others.
 * @property orderedBlockers Optional row-order overrides: attacker -> its blockers, in display order.
 * @property orderedAttackers Optional row-order overrides: blocker -> the attackers it blocks, in order.
 */
@Serializable
@SerialName("CombatResolutionResponse")
data class CombatResolutionResponse(
    override val decisionId: String,
    val edges: List<DamageEdgeAmount>,
    val orderedBlockers: Map<EntityId, List<EntityId>> = emptyMap(),
    val orderedAttackers: Map<EntityId, List<EntityId>> = emptyMap(),
) : DecisionResponse
