package com.wingedsheep.engine.state.components.combat

import com.wingedsheep.engine.state.Component
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/**
 * Marks a creature as attacking.
 *
 * @property bandId If non-null, this attacker is part of a band (CR 702.22). Every attacker
 *   in the same band shares this id, attacks the same defender, and is blocked as a group.
 */
@Serializable
data class AttackingComponent(
    val defenderId: EntityId,  // Player, planeswalker, or battle being attacked
    val bandId: String? = null,
    /**
     * The planeswalker or battle this creature was attacking has been removed from combat
     * (CR 506.4). The creature is still attacking and may be blocked, but it is attacking nothing
     * and deals no combat damage if unblocked (CR 506.4c, 510.1b). [defenderId] is kept: "the
     * defending player" still means the one it was attacking before (CR 508.5).
     */
    val attackTargetRemoved: Boolean = false,
    /** Defending seat when this attack began; survives the attacked permanent leaving combat. */
    val defendingPlayerId: EntityId? = null,
    /** Set only on declaration. Creatures put onto the battlefield attacking were never required to attack. */
    val hadToAttack: Boolean = false,
    /** CR 702.19e must distinguish an absent planeswalker from an absent battle. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attackedPlaneswalker: Boolean = false,
) : Component

/**
 * On a planeswalker or battle that is being attacked: its controller and protector at the moment
 * it was first attacked. CR 506.4 removes an attacked permanent from combat when either changes, so
 * [com.wingedsheep.engine.mechanics.sba.permanent.AttackedPermanentRemovedFromCombatCheck] compares
 * the live values against this snapshot. Cleared with the rest of combat.
 */
@Serializable
data class BeingAttackedComponent(
    val controllerId: EntityId,
    val protectorId: EntityId?,
) : Component

/**
 * Marks a creature as blocking.
 */
@Serializable
data class BlockingComponent(
    val blockedAttackerIds: List<EntityId>
) : Component

/**
 * Marks a creature as blocked (one or more blockers declared).
 */
@Serializable
data class BlockedComponent(
    val blockerIds: List<EntityId>
) : Component

/**
 * The creatures this creature blocked ([blockedIds]) and was blocked by ([blockedByIds]) at any
 * point during the current turn. Stamped on **both** creatures of each blocking pair at
 * block-declaration time — the blocker records the attacker in [blockedIds], the attacker records
 * the blocker in [blockedByIds] — and cleared at end-of-turn cleanup, so the history survives the
 * pairing ending (a partner dying, removal from combat, the combat phase ending) and a second
 * combat in the same turn adds to it. Backs
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockPairedWithEntity] over the whole turn
 * (Gaze of the Gorgon, Glyph of Doom); [CombatPartnersThisCombatComponent] is its combat-scoped twin.
 *
 * [controllerWhenBlockedBy] maps each blocker in [blockedByIds] to the player who controlled this
 * creature the last time that blocker blocked it — overwritten on every new block, so it answers
 * "the player who controlled that creature the last time it became blocked by that Wall" (Glyph of
 * Reincarnation, via `CaptureControllersEffect.asLastBlockedBy`) even after control has changed.
 *
 * [partnerSnapshots] freezes each partner's characteristics at the moment of each pairing, so
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockPairedWithMatchingThisTurn] asks
 * "blocked or was blocked by a legendary creature / a Zombie" of the partner as it was then —
 * after it has left the battlefield (an embalmed token included) or stopped matching
 * (You Cannot Pass!, Time to Reflect).
 *
 * [becameBlocked] is true once this attacker became blocked, including by an effect with no blocking
 * creature (Dazzling Beauty), which leaves [blockedByIds] empty.
 */
@Serializable
data class CombatPartnersThisTurnComponent(
    val blockedIds: Set<EntityId> = emptySet(),
    val blockedByIds: Set<EntityId> = emptySet(),
    val controllerWhenBlockedBy: Map<EntityId, EntityId> = emptyMap(),
    val partnerSnapshots: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
    val becameBlocked: Boolean = false,
) : Component {
    /** Every creature this one was paired with in a block this turn, either way round. */
    val partnerIds: Set<EntityId> get() = blockedIds + blockedByIds
}

/**
 * The combat-scoped twin of [CombatPartnersThisTurnComponent]: the creatures this creature blocked
 * ([blockedIds]) and was blocked by ([blockedByIds]) during the combat phase in progress. Stamped
 * on both creatures of each blocking pair at the same moment, and cleared when the combat phase
 * ends ([com.wingedsheep.engine.mechanics.combat.CombatManager.endCombat]) rather than at
 * cleanup, so a block from an earlier combat phase of the turn doesn't count. Survives the pairing
 * ending mid-combat (a partner dying, removal from combat), but not this creature leaving the
 * battlefield (CR 400.7). [blockedByIds] mirrors the attacker's [BlockersThisCombatComponent]
 * by id; it is kept here so both directions read from one record. Backs
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockPairedWithEntity] with
 * [com.wingedsheep.sdk.scripting.predicates.BlockHistoryWindow.THIS_COMBAT] (Cathedral Membrane).
 */
@Serializable
data class CombatPartnersThisCombatComponent(
    val blockedIds: Set<EntityId> = emptySet(),
    val blockedByIds: Set<EntityId> = emptySet()
) : Component

/**
 * Marks a creature that was declared as an attacker at least once during the current combat
 * (CR 508.1). Stamped at attacker-declaration time and cleared when the combat phase ends
 * ([com.wingedsheep.engine.mechanics.combat.CombatManager.endCombat]). Unlike the turn-scoped,
 * player-level `PlayerAttackersThisTurnComponent`, this is per-creature and resets between
 * multiple combats in one turn; unlike the live `AttackingComponent`, it survives removal from
 * combat. Backs [com.wingedsheep.sdk.scripting.predicates.StatePredicate.AttackedThisCombat].
 */
@Serializable
data object AttackedThisCombatComponent : Component

/**
 * How many combat phases this turn this creature has been declared as an attacker in (CR 508.1) —
 * incremented once per declaration, so a creature that attacks in the natural combat and again in
 * an added one reads 2. Unlike [AttackedThisCombatComponent] it survives the end of combat, and
 * unlike the player-level `PlayerAttackersThisTurnComponent` set it is a count kept on the object
 * itself, scoped like `DamageDealtThisTurnComponent` to a [turnNumber] and an object incarnation
 * ([attackerObject]): a creature that changed zones is a new object that hasn't attacked
 * (CR 400.7), and a stale tally from an earlier turn reads 0. It is also stripped when the creature
 * leaves the battlefield and cleared at end-of-turn cleanup. A creature put onto the battlefield
 * attacking was never declared and is never stamped. Backs
 * [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.TimesAttackedThisTurn]
 * (Moraug, Fury of Akoum).
 *
 * [attackedPlayerIds] are the players this creature was declared attacking directly this turn,
 * unioned across combats — a planeswalker or battle defender adds nobody. Backs
 * [com.wingedsheep.sdk.scripting.conditions.SourceAttackedPlayer] (Angel of Destiny).
 * When the creature leaves the battlefield the component is re-attached to the card as last known
 * information (CR 608.2h) for abilities that outlive it, and dropped on its next zone change.
 */
@Serializable
data class TimesAttackedThisTurnComponent(
    val turnNumber: Int,
    val count: Int,
    val attackerObject: com.wingedsheep.engine.state.ObjectRef?,
    val attackedPlayerIds: Set<EntityId> = emptySet()
) : Component {
    private fun describes(turn: Int, current: com.wingedsheep.engine.state.ObjectRef?): Boolean =
        turnNumber == turn && attackerObject == current

    /** This tally's count if it still describes [current] on [turn], else 0. */
    fun countFor(turn: Int, current: com.wingedsheep.engine.state.ObjectRef?): Int =
        if (describes(turn, current)) count else 0

    /** The players attacked directly if this tally still describes [current] on [turn], else none. */
    fun attackedPlayersFor(turn: Int, current: com.wingedsheep.engine.state.ObjectRef?): Set<EntityId> =
        if (describes(turn, current)) attackedPlayerIds else emptySet()
}

/**
 * Marks a creature that was declared as a blocker at least once during the current combat
 * (CR 509.1). Stamped at blocker-declaration time and cleared when the combat phase ends. Survives
 * the blocked attacker dying (which clears the live `BlockingComponent`), so an end-of-combat
 * trigger still sees it. Backs [com.wingedsheep.sdk.scripting.predicates.StatePredicate.BlockedThisCombat]
 * — Clockwork Avian's "if this creature attacked or blocked this combat" end-of-combat shed.
 */
@Serializable
data object BlockedThisCombatComponent : Component

/**
 * Marker: this creature was declared as a blocker at least once **this turn** (CR 509.1).
 *
 * Stamped alongside [BlockedThisCombatComponent] at blocker declaration, but cleared at end of turn
 * rather than at end of combat — so, unlike its per-combat sibling, it survives into the postcombat
 * main phase and across a second combat in the same turn.
 *
 * The blocking half of "unless it attacked or blocked this turn" (Lurker). The attacking half needs
 * no equivalent: it is already answered by every player's `PlayerAttackersThisTurnComponent`,
 * which is turn-scoped for the same reason.
 */
@Serializable
data object BlockedThisTurnComponent : Component

/** Set when the creature fights, independent of damage dealt or prevented. */
@Serializable
data object FoughtThisTurnComponent : Component

/**
 * Combat damage assignment for a creature.
 */
@Serializable
data class DamageAssignmentComponent(
    val assignments: Map<EntityId, Int>  // target -> damage amount
) : Component

/**
 * Stores the order in which blockers receive damage from an attacker.
 * Set during the Declare Blockers step when an attacker is blocked by multiple creatures.
 *
 * Per Rule 510.1c: an attacker blocked by 2+ creatures has its damage divided
 * among them as its controller chooses; the engine surfaces this as an explicit
 * ordering of blockers.
 *
 * @property orderedBlockers Index 0 is the first creature to receive damage
 */
@Serializable
data class DamageAssignmentOrderComponent(
    val orderedBlockers: List<EntityId>
) : Component

/**
 * Marks an attacking or blocking creature that had first strike or double strike as the first-strike
 * combat damage step began — the creatures that assign combat damage in that step (CR 510.4).
 *
 * The regular combat damage step reads it rather than the creature's keywords *now*: its assigners
 * are the creatures that had neither first strike nor double strike as the first step began, plus
 * the double strikers. So gaining first strike after the first step doesn't stop a creature from
 * assigning in the second, and losing it doesn't let a creature assign twice (CR 702.7c). Stamped by
 * `CombatDamageManager` as the first-strike step's damage is applied; cleared at end of combat.
 */
@Serializable
data object FirstStrikeStepAssignerComponent : Component

/**
 * Marks an attacker as needing manual damage assignment.
 * Used when the attacking player wants to over-assign damage or
 * has trample and needs to decide damage split.
 */
@Serializable
data class RequiresManualDamageAssignmentComponent(
    val reason: DamageAssignmentReason
) : Component

/**
 * Reason why manual damage assignment is required.
 */
@Serializable
enum class DamageAssignmentReason {
    /** Attacker has trample and excess damage can go to player */
    TRAMPLE,
    /** Multiple blockers and player wants to over-assign */
    MULTIPLE_BLOCKERS,
    /** User preference to always manually assign */
    USER_PREFERENCE
}

/**
 * Marker component added to the active player when attackers have been declared this combat.
 * This is used to prevent the DeclareAttackers action from being offered again,
 * even if no creatures were selected to attack.
 * Cleared at END_COMBAT.
 */
@Serializable
data object AttackersDeclaredThisCombatComponent : Component

/**
 * The turn-scoped sibling of [AttackersDeclaredThisCombatComponent]: this player reached a Declare
 * Attackers Step at some point this turn. Like that marker it is stamped even when no creature was
 * declared, because the question it answers is whether the *opportunity* existed, not whether it
 * was taken — [PlayerAttackedThisTurnComponent] already answers the latter.
 *
 * Backs the first clause of `StatePredicate.CouldNotHaveAttackedThisTurn` (Season of the Witch).
 * Its absence is what distinguishes "declared no attackers" from "never got to declare": an effect
 * that skips the combat phase (False Peace, Fatespinner) means no creature could have been declared
 * as an attacker, so none of them stayed home by choice.
 *
 * Persists past END_COMBAT — that is the whole point, since the end step is where it gets read —
 * and is removed at end of turn during cleanup.
 */
@Serializable
data object AttackersDeclaredThisTurnComponent : Component

/**
 * Marker component added to the defending player when blockers have been declared this combat.
 * This is used to prevent the DeclareBlockers action from being offered again,
 * even if no creatures were selected to block.
 * Cleared at END_COMBAT.
 */
@Serializable
data object BlockersDeclaredThisCombatComponent : Component

/**
 * Stores the order in which attackers receive damage from a blocker that blocks multiple attackers.
 * Set during the Declare Blockers step when a blocker blocks multiple attacking creatures.
 *
 * Per Rule 510.1d: a blocker blocking 2+ attackers has its damage divided
 * among them as its controller chooses; the engine surfaces this as an explicit
 * ordering of attackers.
 *
 * @property orderedAttackers Index 0 is the first creature to receive damage
 */
@Serializable
data class AttackerOrderComponent(
    val orderedAttackers: List<EntityId>
) : Component

/**
 * Marks a player whose creatures must attack a specific defender if able.
 * Used by Taunt and similar effects.
 *
 * This component is added to the player who was targeted by Taunt.
 * During their next turn, all creatures they control that can attack
 * must attack the specified defender (the Taunt caster).
 *
 * The component is removed after that player's combat phase ends.
 */
@Serializable
data class MustAttackPlayerComponent(
    /** The defender that must be attacked (the Taunt caster) */
    val defenderId: EntityId,
    /** Whether this is active for the current turn (set to true at start of affected player's turn) */
    val activeThisTurn: Boolean = false
) : Component

/**
 * Marks a creature that must attack this turn if able.
 * Used by Walking Desecration and similar effects that force specific creatures to attack.
 *
 * Unlike MustAttackPlayerComponent (which is on a player and forces all their creatures),
 * this is placed on individual creatures. The creature can attack any legal defender.
 *
 * Removed at end of turn during cleanup.
 */
@Serializable
data object MustAttackThisTurnComponent : Component

/**
 * The defenders a directed must-attack mark names: players by entity, planeswalkers (or any other
 * permanent) as the rules object they were when named. A planeswalker that leaves the battlefield
 * and comes back is a new object (CR 400.7) the mark no longer names, though its entity is reused.
 */
@Serializable
data class NamedAttackDefenders(
    val playerIds: Set<EntityId> = emptySet(),
    val permanents: Set<com.wingedsheep.engine.state.ObjectRef> = emptySet()
) {
    fun isEmpty(): Boolean = playerIds.isEmpty() && permanents.isEmpty()

    operator fun plus(other: NamedAttackDefenders) =
        NamedAttackDefenders(playerIds + other.playerIds, permanents + other.permanents)

    /** The defenders still named: every player, and each permanent that is still the same object. */
    fun current(state: com.wingedsheep.engine.state.GameState): Set<EntityId> =
        if (permanents.isEmpty()) playerIds
        else playerIds + permanents.filter(state::isCurrentObject).map { it.entityId }
}

/**
 * Marks a creature that attacks a **named defender** this turn if able — a player (encore's token
 * copies, "attacks that opponent this turn if able", CR 702.141a) or a planeswalker (Gideon,
 * Battle-Forged, once its controller's next turn begins — see [MustAttackNextTurnComponent]), put
 * there by a [com.wingedsheep.sdk.scripting.effects.MarkMustAttackEffect] with a `defender`.
 *
 * Unlike [MustAttackThisTurnComponent] the requirement is directed: it binds the creature only
 * while it could attack one of [defenders] at no cost (CR 508.1d), and then only an attack on
 * that defender — not a named player's planeswalker or battle — obeys it. `DirectedAttackRequirements`
 * reads it alongside the Public Enemy static. Removed at end of turn during cleanup.
 */
@Serializable
data class MustAttackDefendersThisTurnComponent(
    val defenders: NamedAttackDefenders = NamedAttackDefenders(),
    /** Additional directed requirements lasting only through the current combat. */
    val thisCombat: NamedAttackDefenders = NamedAttackDefenders(),
) : Component

/**
 * Marks a creature that attacks during its controller's next turn if able —
 * [com.wingedsheep.sdk.scripting.effects.MustAttackWindow.ControllersNextTurn] (Gideon,
 * Battle-Forged). It waits, inert, until a turn begins whose active player controls the creature;
 * once that turn's untap step is done (phasing included), `TurnManager` turns it into this turn's
 * marks — [MustAttackThisTurnComponent] when [anyDefender], [MustAttackDefendersThisTurnComponent]
 * for [defenders] — which cleanup removes. Reading the controller only then is what makes the
 * requirement follow a change of control to the new controller's next turn, and what makes a mark
 * landing during the controller's own turn wait for the following one.
 *
 * @property anyDefender some mark requires the creature to attack, whichever defender.
 * @property defenders the players and planeswalkers directed marks name.
 */
@Serializable
data class MustAttackNextTurnComponent(
    val anyDefender: Boolean = false,
    val defenders: NamedAttackDefenders = NamedAttackDefenders()
) : Component

/**
 * Marks a creature that attacks during its controller's next combat phase if able (Sizzling
 * Soloist) — [com.wingedsheep.sdk.scripting.effects.MustAttackWindow.ControllersNextCombat].
 * Enforced like [MustAttackThisTurnComponent] while its controller declares attackers, and
 * removed as that player's combat phase ends (`CombatManager.endCombat`), whether or not the
 * creature could attack; it survives turn boundaries until then.
 *
 * @property waitsOutCurrentCombat set when the mark lands during a combat phase of the
 *   creature's controller whose attackers are already declared: that combat isn't "next", so
 *   its end only clears this flag.
 */
@Serializable
data class MustAttackNextCombatComponent(val waitsOutCurrentCombat: Boolean = false) : Component

/**
 * Marker component letting a creature attack this turn as though it didn't have defender.
 *
 * Added by [com.wingedsheep.sdk.scripting.effects.CanAttackDespiteDefenderThisTurnEffect] (e.g. Krotiq
 * Nestguard's "{2}{G}: This creature can attack this turn as though it didn't have defender").
 * The defender attack-restriction rule honors it, and it is removed at end of turn during cleanup.
 */
@Serializable
data object CanAttackDespiteDefenderThisTurnComponent : Component

/**
 * Marker component added to a player when they have declared at least one attacker this turn.
 * Used for Raid abilities and similar "if you attacked this turn" checks.
 * Persists past END_COMBAT; removed at end of turn during cleanup.
 */
@Serializable
data object PlayerAttackedThisTurnComponent : Component

/**
 * Records the entity IDs of every creature that the player has declared as an attacker
 * during the current turn. Used by abilities that count attackers matching a filter
 * (e.g., Deepway Navigator: "as long as you attacked with three or more Merfolk this turn").
 *
 * The set is the union across all combat phases this turn. Cleared at end of turn.
 *
 * [battleAttackerIds] is the subset declared as attacking a **battle** (CR 508.1) in any combat
 * this turn, and [battleAttackers] names the same creatures as the objects they were then. Read
 * them through [attackedABattle] — backs `StatePredicate.AttackedABattleThisTurn` (War Historian).
 *
 * [declaredAs] freezes each attacker's projected characteristics at the moment it was declared,
 * one snapshot per declaration (a creature that attacks in two combats has two). "You attacked
 * with a Rogue this turn" asks what the creature was when it attacked, not what it is now: the
 * answer holds after the Rogue dies, its token ceases to exist, or the effect that made it a
 * Rogue ends (Robber of the Rich, Deepway Navigator rulings). Backs
 * `PlayerAttackedWithCreaturesThisTurn`.
 */
@Serializable
data class PlayerAttackersThisTurnComponent(
    val attackerIds: Set<EntityId>,
    val battleAttackerIds: Set<EntityId> = emptySet(),
    val declaredAs: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
    val battleAttackers: Set<com.wingedsheep.engine.state.ObjectRef> = emptySet()
) : Component {
    /**
     * Whether [entityId] attacked this turn **as the object it is now**. A permanent that attacked,
     * left and came back is a new object that hasn't attacked (CR 400.7). One no longer on the
     * battlefield is answered from the record of its departed self (CR 608.2h), and so is a record
     * saved before declarations carried an identity.
     */
    fun includes(state: com.wingedsheep.engine.state.GameState, entityId: EntityId): Boolean =
        entityId in attackerIds &&
            isRecordedObject(state, entityId, declaredAs.mapNotNull { it.objectRef })

    /**
     * One entry per creature that attacked, however many combats it attacked in. A card that
     * attacked, left, came back and attacked again was two creatures (CR 400.7). The ref is null
     * for an attacker recorded without an identity (an older save).
     */
    fun distinctAttackers(): Set<Pair<EntityId, com.wingedsheep.engine.state.ObjectRef?>> {
        val declared = declaredAs.mapTo(mutableSetOf()) { it.entityId to it.objectRef }
        val declaredIds = declared.mapTo(mutableSetOf()) { it.first }
        return declared + (attackerIds - declaredIds).map { it to null }
    }

    /** [includes], asked only of the creatures declared as attacking a battle. */
    fun attackedABattle(state: com.wingedsheep.engine.state.GameState, entityId: EntityId): Boolean =
        entityId in battleAttackerIds && isRecordedObject(state, entityId, battleAttackers)
}

/**
 * Whether [entityId], already known to be in an attack record by id, is still the object that
 * record names in [declared]. See [PlayerAttackersThisTurnComponent.includes] for the two cases
 * answered by id alone.
 */
private fun isRecordedObject(
    state: com.wingedsheep.engine.state.GameState,
    entityId: EntityId,
    declared: Collection<com.wingedsheep.engine.state.ObjectRef>
): Boolean =
    entityId !in state.getBattlefield() ||
        declared.none { it.entityId == entityId } ||
        state.objectRef(entityId) in declared

/**
 * The creatures this player declared as attackers in the **current combat** (CR 508.1) — the
 * per-combat slice of [PlayerAttackersThisTurnComponent]. Kept on the player, not the creatures, so
 * an attacker that has since died, been exiled or been removed from combat still counts (unlike
 * the per-object [AttackedThisCombatComponent], which leaves with the object). Creatures put onto
 * the battlefield attacking were never declared and are never added. Stamped by
 * `AttackPhaseManager` alongside the this-turn record and cleared when the combat phase ends
 * (`CombatManager.endCombat`). Backs `TurnTracker.CREATURES_ATTACKED_THIS_COMBAT` (Kytheon, Hero of
 * Akros: "if Kytheon and at least two other creatures attacked this combat").
 */
@Serializable
data class PlayerAttackersThisCombatComponent(
    val attackerIds: Set<EntityId>,
    val defendingPlayerIds: Set<EntityId> = emptySet(),
    val directAttacks: List<Pair<com.wingedsheep.engine.state.ObjectRef, EntityId>> = emptyList(),
) : Component

/** Player defenders as declared in this player's last combat. Reselections do not change this record. */
@Serializable
data class LastCombatAttacksComponent(
    val directAttacks: List<Pair<com.wingedsheep.engine.state.ObjectRef, EntityId>>,
) : Component

/**
 * The [PlayerAttackersThisTurnComponent] set as it stood at the end of this player's **own most
 * recent turn** — "creatures that attacked during your last turn".
 *
 * Rolled over in the cleanup step of that player's turn, immediately before the this-turn set is
 * cleared, and *only* on their own turn: cleanup runs at the end of every turn, so rolling
 * unconditionally would let an intervening opponent's turn (during which this player declared no
 * attackers) blank the record and make "your last turn" mean "the previous turn in the game".
 *
 * Backs `StatePredicate.AttackedLastTurn` — Goblin Rock Sled and Tangle Kelp's "doesn't untap
 * during your untap step if it attacked during your last turn". Note the untap step it gates runs
 * *before* that turn's cleanup, so the record read there is genuinely the previous turn's.
 *
 * [attackers] names the same creatures as the objects they were when declared.
 */
@Serializable
data class PlayerAttackersLastTurnComponent(
    val attackerIds: Set<EntityId>,
    val attackersByDefender: Map<EntityId, List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>> = emptyMap(),
    val defendingPlayerIds: Set<EntityId> = emptySet(),
    val attackers: Set<com.wingedsheep.engine.state.ObjectRef> = emptySet()
) : Component {
    /** Whether [entityId] is in the record as the object it is now (CR 400.7). */
    fun includes(state: com.wingedsheep.engine.state.GameState, entityId: EntityId): Boolean =
        entityId in attackerIds && isRecordedObject(state, entityId, attackers)
}

/**
 * Players directly attacked by this player's declared creatures this turn. Attacking a
 * planeswalker or battle does not attack its controller or protector. Unioned across combats
 * at declaration and retained even if creatures or opponents leave; cleared during cleanup.
 * Read by `PlayerAttackedPlayer` and `TurnTracker.OPPONENTS_ATTACKED`.
 */
@Serializable
data class PlayerAttackedPlayersThisTurnComponent(
    val defendingPlayerIds: Set<EntityId>,
    val attackersByDefender: Map<EntityId, List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>> = emptyMap(),
    /** Who controlled the planeswalkers they attacked, for "attacked you or a planeswalker you control". */
    val attackedPlaneswalkerControllers: Set<EntityId> = emptySet(),
) : Component

/**
 * The creature carries the "goaded" designation (CR 701.15).
 *
 * Each entry in [goaderIds] is a player who has goaded this creature; the designation
 * lasts until that player's next turn (CR 701.15a) — entries are removed by
 * [com.wingedsheep.engine.core.CleanupPhaseManager.expireGoadedDesignationFor] after
 * the untap step of that goader's next turn (same hook as the floating-effect
 * `Duration.UntilYourNextTurn` path), and the whole component is removed when the set
 * becomes empty.
 *
 * A goaded creature attacks each combat if able (handled by `AttackPhaseManager`'s
 * mandatory-attacker validation) and must attack a player other than each goader if
 * able (handled by per-creature defender validation). Multiple goaders compound those
 * requirements (CR 701.15c); a player re-goading is a no-op via set semantics
 * (CR 701.15d). The designation is neither an ability nor part of the permanent's
 * copiable values (CR 701.15b), so it lives entirely as runtime state rather than as
 * a card-definition static ability.
 */
@Serializable
data class GoadedComponent(
    val goaderIds: Set<EntityId>,
    /** Goads that survive their controller's next turn, until the creature changes zones. */
    val permanentGoaders: Set<EntityId> = emptySet()
) : Component

/** Object identities that have blocked this attacker during the current combat, even after departure. */
@Serializable
data class BlockersThisCombatComponent(val blockers: Set<com.wingedsheep.engine.state.ObjectRef>) : Component

/** Provisional per-player choices; no creature is blocking until the combined declaration is legal. */
@Serializable
data class TeamBlockerChoicesComponent(
    val choices: Map<EntityId, Map<EntityId, List<EntityId>>> = emptyMap(),
    val error: String? = null,
) : Component
