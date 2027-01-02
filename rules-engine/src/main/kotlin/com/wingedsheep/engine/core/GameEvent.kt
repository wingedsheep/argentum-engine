package com.wingedsheep.engine.core

import com.wingedsheep.sdk.scripting.AbilityTriggerCause
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.TapReason
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.wingedsheep.sdk.scripting.OnceOnlyAbilityKind

/**
 * Sealed hierarchy of all game events.
 *
 * These are trusted engine events, not player-safe transport objects. Events may retain private
 * rules facts needed by trigger processing and later audience-aware projection. A player-facing
 * integration must project them through [com.wingedsheep.engine.view.ClientEventTransformer] (or
 * its own perspective-safe equivalent) rather than serialize them directly.
 */
@Serializable
sealed interface GameEvent

@Serializable
@SerialName("VariantDeckEvent")
data class VariantDeckEvent(
    val playerId: EntityId,
    val kind: com.wingedsheep.sdk.scripting.VariantEventKind,
    val cardId: EntityId? = null,
    val cardName: String? = null,
    /** Schemes already face up at this step of a multi-scheme instruction (CR 701.32c). */
    val faceUpSchemes: List<EntityId>? = null,
    val rollOrdinal: Int? = null,
) : GameEvent

/** A turn occurrence was replaced before it began; it consumes no turn number. */
@Serializable
@SerialName("TurnSkippedEvent")
data class TurnSkippedEvent(val playerId: EntityId, val sourceId: EntityId? = null) : GameEvent

// =============================================================================
// Zone Change Events
// =============================================================================

/**
 * An owner chose the order of simultaneous graveyard arrivals.
 */
@Serializable
@SerialName("GraveyardOrderedEvent")
data class GraveyardOrderedEvent(val playerId: EntityId, val topFirst: List<EntityId>) : GameEvent

/** An entity moved between zones. */
@Serializable
@SerialName("ZoneChangeEvent")
data class ZoneChangeEvent(
    val entityId: EntityId,
    val entityName: String,
    val fromZone: Zone?,
    val toZone: Zone,
    val ownerId: EntityId,
    /**
     * Frozen last-known information (CR 113.7a / 603.10 / 608.2h) captured the instant this
     * permanent left the battlefield: projected power/toughness, counters, keywords, type line,
     * controller, the aura host it was attached to, combat pairings, token-ness, per-player damage,
     * damage sources, and lost-abilities. `null` for any transition that did not leave the
     * battlefield (entries, library→graveyard mill, etc.), so readers fall back to live state.
     * An additional meld-card arrival shares the departed permanent's snapshot for controller
     * provenance, but [isBattlefieldDeparture] remains false and its front face supplies card types.
     *
     * This replaces what were ~16 parallel `lastKnown*` scalar fields. See [EntitySnapshot] for the
     * per-field documentation.
     */
    val lastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /** Battlefield visit created by this entry; distinct from the departed visit in lastKnown. */
    val enteredBattlefieldTimestamp: Long? = null,
    /** Engine-internal group for one simultaneous entry instruction, never a whole resolution. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val simultaneousEntryGroup: String? = null,
    /** The original card name when this permanent entered as a copy (e.g., "Clever Impersonator") */
    val copyOfOriginalName: String? = null,
    /**
     * The `{X}` associated with this object's zone change. On entry to the battlefield it is the X
     * of the spell that put the permanent there (for ETB triggers using `DynamicAmount.XValue`). On
     * leaving the battlefield it is the cast-time X carried by `CastChoicesComponent`, captured as
     * last-known information so dies/leaves triggers can still read `DynamicAmount.CastX`. Kept off
     * [lastKnown] because, unlike that leave-only snapshot, it is also populated on entry.
     */
    val xValue: Int? = null,
    /**
     * True when this battlefield exit was a sacrifice (CR 701.21). Lets leaves/dies triggers
     * distinguish a sacrifice from any other way a permanent is put into the graveyard —
     * e.g. Urza's Miter ("if it wasn't sacrificed"). Always `false` for non-battlefield exits and
     * for non-sacrifice deaths (destruction, lethal damage, state-based actions).
     */
    val wasSacrificed: Boolean = false,
    val destroyedBy: EntityId? = null,
    /** Controller of the resolving instruction that moved the permanent. Costs and state-based actions have none. */
    val movedByEffectController: EntityId? = null,
    /**
     * True when this battlefield exit was the exile of a material chosen to pay a Craft cost
     * (CR 702.167). Lets a SELF exile trigger ("When this creature is exiled from the battlefield
     * while you're activating a craft ability", Market Gnome) distinguish craft-material exile
     * from any other way a permanent is exiled. Always `false` for non-exile exits and for exiles
     * that are not craft materials (removal, the crafted card's own self-exile, etc.).
     */
    val craftMaterial: Boolean = false,
    /**
     * True when this battlefield exit was the sacrifice of the creature chosen to pay an emerge
     * cost (CR 702.119a). Lets a SELF trigger "When you sacrifice this creature while casting a
     * spell with emerge" (Foul Emissary) tell it apart from every other sacrifice. Always `false`
     * for anything but that one sacrifice.
     */
    val emergeSacrifice: Boolean = false,
    /** Captured at the actual move, never reconstructed from the final event-batch state. */
    val oldObject: com.wingedsheep.engine.state.ObjectRef? = null,
    val newObject: com.wingedsheep.engine.state.ObjectRef? = null,
    val transitionCause: ZoneTransitionCause = ZoneTransitionCause.PRIMARY,
    /** The move's requested destination, before any redirect chose [toZone]. */
    val requestedDestination: Zone = toZone,
    /** Internal: this arrival's simultaneous graveyard batch has already been ordered. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val graveyardOrderFinalized: Boolean = false,
    /** The one departed melded permanent represented by this additional card arrival. */
    val meldedPermanent: com.wingedsheep.engine.state.ObjectRef? = null,
    /** Captured before movement clears the marker; exile-to-hidden-zone logs must stay private. */
    val fromFaceDownExile: Boolean = false,
    /**
     * True when this card left a graveyard where it had lost its abilities ("Cards in graveyards
     * lose all abilities", Yixlid Jailer), so its "when this card is put into your hand from your
     * graveyard" trigger, which looks back, finds nothing. Kept off [lastKnown], which is about
     * permanents.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val hadLostGraveyardAbilities: Boolean = false,
    /** The player who put this permanent onto the battlefield, when different from its owner. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val putOntoBattlefieldBy: EntityId? = null,
    /** The controller of the exiling spell or ability, kept even for immediate exile-and-return. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val exiledByEffect: EntityId? = null,
    /**
     * On an entry: the conditional self-granted enters abilities ("has 'When this creature enters, …'
     * as long as …") each permanent had right after it, which is when it's checked for triggers
     * (CR 603.6a, 603.10). Null when nothing has frozen them, and they are read live
     * ([com.wingedsheep.engine.event.ConditionalSelfGrants]).
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val selfGrantsAtEvent: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
) : GameEvent {
    /** A meld partner arrives as a card; it is not another permanent leaving (CR 712.21). */
    val isBattlefieldDeparture: Boolean get() = fromZone == Zone.BATTLEFIELD && meldedPermanent == null

    /** Set when the departed permanent was making graveyard cards lose all abilities (Yixlid Jailer). */
    val removedGraveyardAbilitiesAt: Long?
        get() = lastKnown?.removedGraveyardAbilitiesAt?.takeIf { isBattlefieldDeparture }
}

@Serializable
enum class ZoneTransitionCause { PRIMARY, REPLACEMENT_ADDITIONAL, DURATION_RETURN }

// =============================================================================
// Life Events
// =============================================================================

/**
 * A player's life total changed.
 *
 * [firstThisTurn] is `true` when this is the first event of its direction for [playerId] this turn:
 * for [LifeChangeReason.LIFE_GAIN], the first life-gaining event (stamped by `DamageUtils.gainLife`
 * before the per-turn life-gained marker is set) — "whenever you gain life for the first time each
 * turn" (Leech Collector); for every other reason, the first life-losing event (stamped via
 * `DamageUtils.isFirstLifeLossThisTurn` before the per-turn life-lost marker is set) — "whenever an
 * opponent loses life for the first time during each of their turns" (Valgavoth, Harrower of Souls).
 *
 * [causeControllerId] is the controller of the spell or ability that caused it, null when none did.
 */
@Serializable
@SerialName("LifeChangedEvent")
data class LifeChangedEvent(
    val playerId: EntityId,
    val oldLife: Int,
    val newLife: Int,
    val reason: LifeChangeReason,
    val firstThisTurn: Boolean = false,
    val causeControllerId: EntityId? = null,
    val causingSpell: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /** For a [LifeChangeReason.PAYMENT], the life paid. A replacement can make the life lost for it differ. */
    val paid: Int? = null
) : GameEvent

@Serializable
enum class LifeChangeReason {
    DAMAGE,
    LIFE_LOSS,
    RADIATION,
    LIFE_GAIN,
    PAYMENT
}

// =============================================================================
// Damage Events
// =============================================================================

/**
 * Damage was dealt.
 */
@Serializable
@SerialName("DamageDealtEvent")
data class DamageDealtEvent(
    val sourceId: EntityId?,
    val targetId: EntityId,
    val amount: Int,
    val isCombatDamage: Boolean,
    val sourceName: String? = null,
    val targetName: String? = null,
    val targetIsPlayer: Boolean = false,
    val targetWasFaceDown: Boolean = false,
    /**
     * The recipient permanent as it was at the instant the damage was dealt (CR 603.10). Lets
     * recipient-based damage triggers ("whenever a creature you control / an opponent controls is
     * dealt damage") still match a recipient that has left the battlefield by the time triggers are
     * detected, because the instruction that dealt the damage then moved it. `null` for players.
     */
    val targetLastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /**
     * Excess damage (CR 120.4a). For a creature: damage in excess of what it needed to be
     * destroyed — `max(0, amount - max(0, projectedToughness - markedDamageBeforeThisHit))`, or
     * `max(0, amount - 1)` if the source has deathtouch. For a planeswalker / battle: damage in
     * excess of its loyalty / defense before the hit. Always 0 for players. Used by triggers like
     * Fall of Cair Andros that fire on "excess [non]combat damage" via
     * `DealsDamageEvent(requireExcess = true)` and by payoffs that read
     * `ContextPropertyKey.TRIGGER_EXCESS_DAMAGE_AMOUNT`.
     */
    val excessAmount: Int = 0,
    /**
     * The recipient creature's toughness at the instant the damage was dealt (CR 603.10 last-known
     * information), whatever becomes of the creature after. Read by triggers keyed on "damage equal to that creature's toughness" (Taii Wakeen,
     * Perfect Shot) via `ContextPropertyKey.TRIGGER_RECIPIENT_TOUGHNESS`. `null` for players,
     * planeswalkers, and events emitted before this was captured.
     */
    val targetToughnessAtDamage: Int? = null,
    /**
     * The damage source's chosen targets at the instant damage was dealt. Resolving spells lose
     * their TargetsComponent before event-trigger detection, so target/recipient relationship
     * predicates consume this event-side snapshot instead of consulting later state.
     */
    val sourceTargetIdsAtDamage: List<EntityId>? = null,
    /**
     * The Auras/Equipment attached to the damage source at the instant the damage was dealt
     * (CR 603.2: an ability triggers when its event happens, not when it's detected). A creature that
     * the same instruction then moves is unattached before trigger detection runs, so "whenever equipped creature deals damage" (Kusari-Gama, Armadillo
     * Cloak's Equipment kin) finds its Equipment through this snapshot rather than the live links.
     */
    val sourceAttachmentIds: List<EntityId> = emptyList(),
    /**
     * The damage source as it was at the instant the damage was dealt (CR 603.10) — set for every
     * damage event whose source still existed then. The source may have left, or changed, before
     * trigger detection runs, so the batched
     * "one or more creatures deal combat damage to you / to a player" triggers read its controller
     * and characteristics from here, and so does a damage trigger's "that creature's controller"
     * (`TriggerContext.damageSourceControllerId`), and a "source you control deals damage" observer
     * reads a source gone from the battlefield from it.
     */
    val sourceLastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /**
     * True when this event is part of the same simultaneous damage event as the [DamageDealtEvent]
     * before it in the event stream: another recipient (or source) of one combat damage step, of
     * one damage effect, or of one sentence authored as adjacent damage effects ("2 damage to any
     * target and 3 damage to itself"). False opens a new one. Read by
     * [com.wingedsheep.engine.event.TriggerDetector], which folds an ability's triggers on one
     * damage event into one.
     */
    val continuesInstruction: Boolean = false,
    /** The source's first damage to any player this turn, read before this damage was recorded. */
    val sourcesFirstToPlayersThisTurn: Boolean = false,
) : GameEvent

/**
 * Reports the portion of incoming damage prevented. [linkId] also routes a particular shield's
 * reaction to its delayed ability. A shield that merely reflects damage reports the captured
 * amount with [prevented] false so an observer of actual prevention ignores the reaction.
 */
@Serializable
@SerialName("DamagePreventedEvent")
data class DamagePreventedEvent(
    val sourceId: EntityId?,
    val recipientId: EntityId,
    val amount: Int,
    val linkId: String? = null,
    val sourceName: String? = null,
    val sourceControllerId: EntityId? = null,
    val prevented: Boolean = true,
) : GameEvent

/**
 * A card was played (cast as a spell or played as a land) using an impulse-style
 * "you may play this card" permission that carried an "When you play a card this way, …"
 * rider (Fires of Mount Doom). Emitted at the play site; carries [linkId] so the granting
 * permission's linked delayed triggered ability fires the rider on the stack. Mirrors
 * [DamagePreventedEvent]'s link-id scoping.
 *
 * @property cardId The card that was played
 * @property controllerId The player who played it
 * @property sourceId The permanent that granted the play permission (the rider's source)
 * @property linkId The id shared with the linked delayed triggered ability
 */
@Serializable
@SerialName("CardPlayedFromPermissionEvent")
data class CardPlayedFromPermissionEvent(
    val cardId: EntityId,
    val controllerId: EntityId,
    val sourceId: EntityId,
    val linkId: String
) : GameEvent

/**
 * A land was **played** (the special land-play action, CR 305.1) — distinct from a land an effect
 * puts onto the battlefield (which emits only a [ZoneChangeEvent]). Emitted by
 * `PlayLandHandler` alongside the entry [ZoneChangeEvent], carrying the zone it was played from so
 * "whenever you play a land … from anywhere other than your hand" triggers (Shadow of the Goblin)
 * can gate on [fromZone].
 *
 * @property cardId The land that was played
 * @property controllerId The player who played it
 * @property fromZone The zone it was played from (HAND for a normal land drop; GRAVEYARD / EXILE /
 *   LIBRARY for a land played via a play permission)
 */
@Serializable
@SerialName("LandPlayedEvent")
data class LandPlayedEvent(
    val cardId: EntityId,
    val controllerId: EntityId,
    val fromZone: com.wingedsheep.sdk.core.Zone
) : GameEvent

/**
 * Stats were modified (e.g., +3/+3 until end of turn).
 */
@Serializable
@SerialName("StatsModifiedEvent")
data class StatsModifiedEvent(
    val targetId: EntityId,
    val targetName: String,
    val powerChange: Int,
    val toughnessChange: Int,
    val sourceName: String
) : GameEvent

/**
 * A keyword was granted (e.g., "gains flying until end of turn").
 */
@Serializable
@SerialName("KeywordGrantedEvent")
data class KeywordGrantedEvent(
    val targetId: EntityId,
    val targetName: String,
    val keyword: String,
    val sourceName: String
) : GameEvent

/**
 * A player gained the city's blessing (CR 702.131).
 *
 * Fired by Ascend triggers when their controller controls 10+ permanents on
 * resolution. The blessing is permanent for the rest of the game — this event
 * fires at most once per player per game.
 */
@Serializable
@SerialName("CitysBlessingGainedEvent")
data class CitysBlessingGainedEvent(
    val playerId: EntityId,
    val playerName: String,
    val sourceName: String
) : GameEvent

/**
 * The monarch changed hands (CR 725). [previousMonarchId] is `null` when the game had no monarch
 * yet (CR 725.1); [newMonarchId] is `null` only when the monarch left the game and no player still
 * in it could take the title (CR 725.4). [sourceName] attributes the change — the card whose effect
 * crowned a player, the inherent combat-damage steal (CR 725.2), or the leave-the-game hand-off.
 */
@Serializable
@SerialName("MonarchChangedEvent")
data class MonarchChangedEvent(
    val previousMonarchId: EntityId?,
    val newMonarchId: EntityId?,
    val sourceName: String
) : GameEvent

/**
 * A player took the initiative (CR 726). Unlike [MonarchChangedEvent] this fires even when
 * [newHolderId] already had it — taking the initiative again still triggers "whenever a player takes
 * the initiative" (CR 726.5) — so [previousHolderId] can equal [newHolderId]. [previousHolderId] is
 * `null` when nobody had it yet (CR 726.1). [sourceName] attributes it: the card whose effect handed
 * it out, the inherent combat-damage steal, or the leave-the-game hand-off (CR 726.4).
 */
@Serializable
@SerialName("InitiativeTakenEvent")
data class InitiativeTakenEvent(
    val previousHolderId: EntityId?,
    val newHolderId: EntityId,
    val sourceName: String
) : GameEvent

/**
 * A player ventured into the dungeon (CR 701.49) and moved their venture marker into room
 * [roomIndex] of [dungeonName] — its topmost room when [enteredDungeon] (a new dungeon card was just
 * put into the command zone, CR 701.49a). The room's ability triggers off this event (CR 309.4c), and
 * so does "whenever you venture into the dungeon".
 *
 * @property dungeonEntityId The dungeon card in the command zone — the room ability's source.
 * @property sourceName The card or ability that made the player venture.
 */
@Serializable
@SerialName("VenturedIntoDungeonEvent")
data class VenturedIntoDungeonEvent(
    val playerId: EntityId,
    val dungeonEntityId: EntityId,
    val dungeonName: String,
    val roomIndex: Int,
    val roomName: String,
    val enteredDungeon: Boolean,
    val sourceName: String
) : GameEvent

/**
 * A player completed a dungeon (CR 309.7) — its card was removed from the game, by the state-based
 * action once the bottommost room's ability left the stack (CR 704.5t), or by venturing from the
 * bottommost room (CR 701.49c). [completedCount] is how many dungeons the player has completed now.
 */
@Serializable
@SerialName("DungeonCompletedEvent")
data class DungeonCompletedEvent(
    val playerId: EntityId,
    val dungeonName: String,
    val completedCount: Int
) : GameEvent

/**
 * A player gained an enduring story (The Hobbit, CR 702.195).
 *
 * Fired by the storied state-based action the first time its controller controls three or more
 * permanents that are artifacts, Sagas, and/or legendary. The designation is permanent for the rest
 * of the game (CR 702.195a), so this event fires at most once per player per game.
 */
@Serializable
@SerialName("EnduringStoryGainedEvent")
data class EnduringStoryGainedEvent(
    val playerId: EntityId,
    val playerName: String,
    val sourceName: String
) : GameEvent

/**
 * A player's speed changed (Aetherdrift, CR 702.179).
 *
 * Fired both by the CR 704.5aa state-based action that starts a speed at 1 ([oldSpeed] = 0) and by
 * every later increase. Speed only ever rises and never past
 * [com.wingedsheep.sdk.core.Speed.MAX], so [newSpeed] > [oldSpeed] always holds and reaching
 * [com.wingedsheep.sdk.core.Speed.MAX] fires at most once per player per game — which is what lets
 * the client animate "max speed reached" off this event alone.
 *
 * @param sourceName The permanent or ability that raised the speed; "Start your engines!" for the
 *   state-based action, which has no source object.
 */
@Serializable
@SerialName("SpeedChangedEvent")
data class SpeedChangedEvent(
    val playerId: EntityId,
    val playerName: String,
    val oldSpeed: Int,
    val newSpeed: Int,
    val sourceName: String
) : GameEvent

/**
 * A player lost their maximum hand size for the rest of the game (Wisdom of Ages,
 * "You have no maximum hand size for the rest of the game"). Permanent — fires at most
 * once per player per game.
 */
@Serializable
@SerialName("MaximumHandSizeRemovedEvent")
data class MaximumHandSizeRemovedEvent(
    val playerId: EntityId,
    val playerName: String,
    val sourceName: String
) : GameEvent

/**
 * A player's maximum hand size was reduced for the rest of the game (Inspired Idea,
 * "Your maximum hand size is reduced by three for the rest of the game"). [amount] is the
 * amount this application reduced by; [newReductionTotal] is the accumulated reduction after it.
 * Permanent — fires once per application (repeat casts stack).
 */
@Serializable
@SerialName("MaximumHandSizeReducedEvent")
data class MaximumHandSizeReducedEvent(
    val playerId: EntityId,
    val playerName: String,
    val amount: Int,
    val newReductionTotal: Int,
    val sourceName: String
) : GameEvent

/**
 * The Ring tempted a player (CR 701.54d). Emitted after the "the Ring tempts you" action
 * completes (even if some or all of it was impossible). Drives "Whenever the Ring tempts you"
 * triggers; see [com.wingedsheep.sdk.scripting.EventPattern.RingTemptedEvent].
 *
 * @property playerId The tempted player.
 * @property temptCount That player's tempt count after this tempt (1..n).
 * @property bearerId The creature designated Ring-bearer, or null if the player controlled none.
 * @property sourceName The card/ability that caused the temptation (for display).
 */
@Serializable
@SerialName("RingTemptedEvent")
data class RingTemptedEvent(
    val playerId: EntityId,
    val temptCount: Int,
    val bearerId: EntityId?,
    val sourceName: String
) : GameEvent

/**
 * A player just finished a `scry N` (CR 701.22). Fires once per scry, after the
 * top/bottom moves have all resolved. Drives "Whenever you scry" triggers; see
 * [com.wingedsheep.sdk.scripting.EventPattern.ScriedEvent].
 *
 * @property playerId The player who scried.
 * @property count Number of cards actually looked at (equals scry N unless the
 *   library held fewer cards). Surfaced via `TRIGGER_SCRY_COUNT` so payoffs can
 *   scale by "the number of cards looked at."
 * @property sourceName The card/ability that caused the scry (for display).
 */
@Serializable
@SerialName("ScriedEvent")
data class ScriedEvent(
    val playerId: EntityId,
    val count: Int,
    val sourceName: String,
    /** Number of cards the player chose to put on the bottom during this scry. */
    val bottomCount: Int = 0
) : GameEvent

/**
 * A player just proliferated (CR 701.34). Emitted once per untargeted proliferate, after the
 * counters were placed — including when the player chose nothing or nothing had a counter, since
 * "whenever you proliferate" triggers regardless. Drives
 * [com.wingedsheep.sdk.scripting.EventPattern.ProliferatedEvent].
 *
 * @property playerId The player who proliferated.
 * @property sourceName The card/ability that caused the proliferate (for display).
 */
@Serializable
@SerialName("ProliferatedEvent")
data class ProliferatedEvent(
    val playerId: EntityId,
    val sourceName: String
) : GameEvent

/**
 * Two players just revealed their top cards for a clash (CR 701.30), before either decides where
 * their card goes. Display only: it tells the table whose card is whose and who wins, which the
 * [CardsRevealedEvent]s beside it can't. Triggers watch [ClashedEvent], once the clash has ended.
 *
 * @property sides The two clashing players, the one who started the clash first.
 * @property winnerId Who revealed the strictly greater mana value (CR 701.30d); null on a tie.
 * @property sourceName The card/ability that caused the clash.
 */
@Serializable
@SerialName("ClashRevealedEvent")
data class ClashRevealedEvent(
    val sides: List<ClashSide>,
    val winnerId: EntityId?,
    val sourceName: String
) : GameEvent

/** What one player revealed for a clash; every card field is null when their library was empty. */
@Serializable
data class ClashSide(
    val playerId: EntityId,
    val cardId: EntityId? = null,
    val cardName: String? = null,
    val imageUri: String? = null,
    val manaValue: Int? = null
)

/**
 * A player just finished clashing (CR 701.30), after both cards were revealed, both top-or-bottom
 * decisions were made and both moves resolved. Drives "Whenever you clash" and "Whenever you clash
 * and win" triggers; see [com.wingedsheep.sdk.scripting.EventPattern.ClashedEvent].
 *
 * **Emitted once per clashing player**, so a two-player clash produces two of these — the clash
 * names both participants, and per the Entangling Trap ruling a clash caused by an opponent's spell
 * still fires your own clash triggers, and you can win a clash you did not initiate.
 *
 * @property playerId The clashing player this event is about.
 * @property opponentId The other player in the same clash.
 * @property won Whether [playerId] won it — CR 701.30d, a strictly greater mana value than every
 *   other card revealed. A tie means this is false for both players, and so does an empty library
 *   (nothing revealed can't be the greatest).
 * @property sourceName The card/ability that caused the clash (for display).
 * @property putOnBottom Whether [playerId] put their card on the bottom of their library.
 * @property cardName The card [playerId] revealed; null when their library was empty.
 */
@Serializable
@SerialName("ClashedEvent")
data class ClashedEvent(
    val playerId: EntityId,
    val opponentId: EntityId,
    val won: Boolean,
    val sourceName: String,
    val putOnBottom: Boolean = false,
    val cardName: String? = null
) : GameEvent

/**
 * A player just finished a `surveil N` (CR 701.25). Fires once per surveil, after the
 * kept/graveyard moves have all resolved. Drives "Whenever you surveil" and "Whenever you
 * scry or surveil" triggers; see [com.wingedsheep.sdk.scripting.EventPattern.SurveiledEvent].
 *
 * @property playerId The player who surveiled.
 * @property count Number of cards actually looked at (equals surveil N unless the library held
 *   fewer cards). Surfaced via `TRIGGER_SCRY_COUNT` ("the number of cards looked at").
 * @property sourceName The card/ability that caused the surveil (for display).
 * @property firstThisTurn true when this is [playerId]'s first surveil this turn — read before the
 *   surveil marks `SurveiledThisTurnComponent`; backs `EventPattern.SurveiledEvent.firstTimeEachTurn`.
 */
@Serializable
@SerialName("SurveiledEvent")
data class SurveiledEvent(
    val playerId: EntityId,
    val count: Int,
    val sourceName: String,
    val firstThisTurn: Boolean = true,
    /** Number of the cards looked at that the player chose to put into their graveyard. */
    val graveyardCount: Int = 0
) : GameEvent

/**
 * A player just faced a dilemma — chose one or more modes for a spell or ability ("You face a
 * dilemma as you choose one or more modes for a spell or ability"). Emitted once per mode choice,
 * whatever the number of modes, by [com.wingedsheep.engine.mechanics.modal.Dilemmas], which also
 * advances the player's `DilemmasFacedThisTurnComponent`. Drives
 * [com.wingedsheep.sdk.scripting.EventPattern.DilemmaFacedEvent] triggers; internal-only on the
 * client (the cast / activation / trigger it rides on is what the log shows).
 *
 * @property playerId The player who chose the modes.
 * @property sourceName The spell or ability source the modes were chosen for (for display).
 */
@Serializable
@SerialName("DilemmaFacedEvent")
data class DilemmaFacedEvent(
    val playerId: EntityId,
    val sourceName: String
) : GameEvent

/**
 * A player just finished a `discover N` (CR 701.55). Fires once per discover, after the whole
 * process — including the "cast for free or put into hand" decision — resolves (CR 701.55b). Drives
 * "Whenever you discover" triggers; see [com.wingedsheep.sdk.scripting.EventPattern.DiscoveredEvent].
 *
 * @property playerId The player who discovered.
 * @property value The discover threshold N used (the mana value, not the number of cards exiled).
 *   Surfaced via `TRIGGER_DISCOVER_VALUE` so "discover again for the same value" payoffs can reuse it.
 * @property sourceName The card/ability that caused the discover (for display).
 */
@Serializable
@SerialName("DiscoveredEvent")
data class DiscoveredEvent(
    val playerId: EntityId,
    val value: Int,
    val sourceName: String
) : GameEvent

/**
 * A player just collected evidence (CR 701.57). Fires once per collection, after the chosen cards
 * have all been exiled — never when the collection was declined or was impossible (CR 701.57b), so
 * a payoff can trust that evidence genuinely changed hands. Drives "Whenever you collect evidence"
 * triggers (Surveillance Monitor, Evidence Examiner); see
 * [com.wingedsheep.sdk.scripting.EventPattern.EvidenceCollectedEvent].
 *
 * Emitted from the single payment implementation shared by every context the mechanic appears in —
 * activated-ability cost, cast-time additional cost, ward cost, and the resolution-time
 * [com.wingedsheep.sdk.scripting.effects.CollectEvidenceEffect] — so no context can collect evidence
 * without the payoffs seeing it.
 *
 * @property playerId The player who collected evidence (and whose graveyard was spent).
 * @property value The threshold N that was met — the *required* total, not the total actually
 *   exiled, which may be higher since the player may exile more than needed (CR 701.57a).
 * @property exiledCards The cards exiled to collect, in selection order.
 * @property totalManaValue The combined mana value actually exiled; always >= [value].
 * @property sourceName The card/ability that caused the collection (for display).
 */
@Serializable
@SerialName("EvidenceCollectedEvent")
data class EvidenceCollectedEvent(
    val playerId: EntityId,
    val value: Int,
    val exiledCards: List<EntityId>,
    val totalManaValue: Int,
    val sourceName: String
) : GameEvent

/**
 * A player just foraged (CR 701.59a — "Exile three cards from your graveyard or sacrifice a Food").
 * Fires once per forage, after the three cards are exiled or the Food is sacrificed — never for a
 * declined forage and never for one no mode was feasible for, since forage has no "even if you
 * can't" clause. Drives "Whenever you forage" triggers (Corpseberry Cultivator); see
 * [com.wingedsheep.sdk.scripting.EventPattern.ForagedEvent].
 *
 * Emitted from **two** places, which is one more than [EvidenceCollectedEvent] needs and the reason
 * worth recording: forage's three *cost* contexts share one payment implementation
 * (`ForageCostResolver.pay`) and emit it there, while its *effect* form lowers to generic
 * gather/select/move and sacrifice effects with no forage-shaped executor to emit from — so that one
 * carries the [com.wingedsheep.sdk.scripting.effects.ForagedEffect] marker instead. Waterbend is
 * split the same way. A third path added later must pick one of the two.
 *
 * @property playerId The player who foraged — whoever *paid*, which need not be the source's
 *   controller: Feed the Cycle can be cast by either player and a ward cost is paid by an opponent.
 * @property sourceName The card/ability that caused the forage (for display), null when unknown.
 */
@Serializable
@SerialName("ForagedEvent")
data class ForagedEvent(
    val playerId: EntityId,
    val sourceName: String? = null
) : GameEvent

/**
 * A player just foretold a card — took the foretell special action, paying the setup cost and
 * exiling the card from their hand face down (CR 702.143a). Emitted only by `ForetellCardHandler`,
 * once per card foretold; casting a foretold card later doesn't emit it. Drives "Whenever you
 * foretell a card" triggers (Dream Devourer); see
 * [com.wingedsheep.sdk.scripting.EventPattern.ForetoldEvent].
 *
 * @property playerId The player who foretold.
 * @property cardId The foretold card, now face down in exile — hidden from opponents, so this is
 *   an internal signal with no client event (the exile itself is surfaced by its zone change).
 */
@Serializable
@SerialName("ForetoldEvent")
data class ForetoldEvent(
    val playerId: EntityId,
    val cardId: EntityId,
) : GameEvent

/**
 * A player investigated once (CR 701.16a) — fires
 * [com.wingedsheep.sdk.scripting.EventPattern.InvestigatedEvent]. Emitted only by the
 * `InvestigateExecutor`, one per investigate, so "investigate twice" is two of these and a plain
 * "create a Clue token" is none.
 *
 * @property playerId The player who investigated
 * @property firstThisTurn true when this is that player's first investigate this turn — read before
 *   the per-turn marker is set, so of several investigates in one resolution only the first is
 * @property sourceName Name of the object whose effect made the player investigate, for logs
 */
@Serializable
@SerialName("InvestigatedEvent")
data class InvestigatedEvent(
    val playerId: EntityId,
    val firstThisTurn: Boolean = true,
    val sourceName: String? = null
) : GameEvent

/**
 * A permanent just explored (CR 701.44). Fires once per explore, after the reveal + hand/counter
 * resolution is determined. Drives [com.wingedsheep.sdk.scripting.EventPattern.ExploredEvent]
 * triggers ("whenever a creature you control explores [a land / nonland card]").
 *
 * @property exploringPermanentId The permanent that explored (the trigger's subject).
 * @property controllerId The exploring permanent's controller at explore time.
 * @property revealedCardWasLand `true` if the revealed card was a land, `false` if a nonland,
 *   `null` if no card was revealed (empty library — the permanent still explored per CR 701.44b).
 *   Gates the `LAND` / `NONLAND` reveal-type triggers; `ANY` matches regardless.
 * @property sourceName The card/ability that caused the explore (for display).
 */
@Serializable
@SerialName("PermanentExploredEvent")
data class PermanentExploredEvent(
    val exploringPermanentId: EntityId,
    val controllerId: EntityId,
    val revealedCardWasLand: Boolean?,
    val sourceName: String? = null
) : GameEvent

/**
 * A permanent just connived (CR 701.50). Emitted once per connive as the tail of the connive
 * pipeline — after the discard decision and the +1/+1 counter — so it lands in a completed
 * resolution batch. Per CR 701.50f the permanent connives even if some or all of the draw/discard
 * was impossible, so this fires on an empty hand or an empty library too. Drives
 * [com.wingedsheep.sdk.scripting.EventPattern.ConnivedEvent] triggers ("whenever a creature you
 * control connives").
 *
 * Internal-only: dropped from the client log (`ClientEventTransformer`) — the draw, discard and
 * counter are each surfaced by their own events already.
 *
 * @property connivingPermanentId The permanent that connived (the trigger's subject).
 * @property controllerId The connive effect's controller at connive time.
 * @property sourceName The card/ability that caused the connive (for display).
 * @property lastKnown The conniving permanent as it last existed on the battlefield, when it had
 *   already left as it connived (CR 701.50b — a creature that convoked Lethal Scheme and was
 *   destroyed by it). Trigger subject filters match this instead of the live object. Null for an
 *   ordinary connive by a permanent still on the battlefield.
 */
@Serializable
@SerialName("PermanentConnivedEvent")
data class PermanentConnivedEvent(
    val connivingPermanentId: EntityId,
    val controllerId: EntityId,
    val sourceName: String? = null,
    val lastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null
) : GameEvent

/**
 * A creature just fought (CR 701.14). Emitted by the fight executor once per creature that fights —
 * twice per fight, or once when a creature fights itself (CR 701.14c) — and only when the fight
 * actually happens (CR 701.14b: no event when a fighter is gone, no longer a creature, or an illegal
 * target). Damage dealt is irrelevant: a 0-power or fully prevented fight still fought. Drives
 * [com.wingedsheep.sdk.scripting.EventPattern.FoughtEvent] triggers ("whenever a creature you
 * control fights").
 *
 * Internal-only: dropped from the client log (`ClientEventTransformer`) — the fight's damage is
 * surfaced by its own [DamageDealtEvent]s.
 *
 * @property creatureId The creature that fought (the trigger's subject and triggering entity).
 * @property opponentId The creature it fought (itself when it fought itself).
 * @property controllerId The fighter's controller as it fought.
 */
@Serializable
@SerialName("CreatureFoughtEvent")
data class CreatureFoughtEvent(
    val creatureId: EntityId,
    val opponentId: EntityId,
    val controllerId: EntityId,
    /** Another fighter in this same simultaneous fight instruction. */
    val continuesInstruction: Boolean = false,
    /** The same fight as the event before it, told from the other side. */
    val second: Boolean = false,
) : GameEvent

/**
 * A player just performed one of the four elemental bending keyword actions (CR 701.65b Airbend /
 * 701.66b Earthbend / 701.67c Waterbend / 702.189b Firebending). Fires once per bend so
 * [com.wingedsheep.sdk.scripting.EventPattern.BendPerformedEvent] triggers
 * (`Triggers.you.bends(types)`) match. Emitted alongside a fold of [bendType] into
 * the player's `BendsThisTurnComponent` (see `BendEvents.record`). Internal-only: dropped from the
 * client log (`ClientEventTransformer`).
 *
 * @property playerId The player who bent.
 * @property bendType Which of the four elemental actions was performed.
 */
@Serializable
@SerialName("BendPerformedEvent")
data class BendPerformedEvent(
    val playerId: EntityId,
    val bendType: BendType
) : GameEvent

/**
 * A player just finished a `manifest dread` (CR 701.60). Fires once per manifest-dread, after the
 * chosen card has been manifested face down and the other card(s) put into the graveyard. Drives
 * "Whenever you manifest dread" triggers; see
 * [com.wingedsheep.sdk.scripting.EventPattern.ManifestedDreadEvent]. Per CR 701.60b it fires even
 * when the library held fewer than two cards.
 *
 * @property playerId The player who manifested dread.
 * @property graveyardCardIds The card(s) put into the graveyard this way (the looked-at cards that
 *   were not manifested). Carried so a payoff that references "a card you put into your graveyard
 *   this way" (Paranormal Analyst) can move it out — seeded into the trigger's pipeline under
 *   `PipelineState.TRIGGER_CAPTURED_COLLECTION` via [TriggerContext.capturedEntityIds]. Empty when
 *   the library held fewer than two cards.
 * @property sourceName The card/ability that caused the manifest dread (for display).
 */
@Serializable
@SerialName("ManifestedDreadEvent")
data class ManifestedDreadEvent(
    val playerId: EntityId,
    val graveyardCardIds: List<EntityId>,
    val sourceName: String
) : GameEvent

/**
 * A player just searched their library (CR 701.23). Fires once per search, after the found
 * cards have been moved and the library shuffled. Drives "Whenever a player searches their
 * library" triggers (Wan Shi Tong, Librarian); see
 * [com.wingedsheep.sdk.scripting.EventPattern.SearchLibraryEvent]. Searching is the act of looking
 * through the zone (CR 701.23a) and finding a card is not required (CR 701.23b), so any ability that
 * triggers on a library being searched still fires even when no card was found.
 *
 * @property playerId The player whose library was searched (the searcher).
 * @property sourceName The card/ability that caused the search (for display).
 */
@Serializable
@SerialName("LibrarySearchedEvent")
data class LibrarySearchedEvent(
    val playerId: EntityId,
    val sourceName: String,
    /** A search of another player's library does not trigger "searches their library". */
    val searchedOwn: Boolean = true
) : GameEvent

/**
 * A player cast a vote (CR 701.38) for [choice] while [sourceName]'s spell or ability resolved.
 * Votes are public and cast in turn order, so each one is announced as it happens — a later voter
 * sees every earlier vote before choosing.
 *
 * @property choices Everything on the ballot when it offers words; empty when it offers objects
 * @property candidateId The object voted for, when the ballot offers objects
 * @property stillToVote Who votes after this, in order, once per vote
 */
@Serializable
@SerialName("VoteCastEvent")
data class VoteCastEvent(
    val playerId: EntityId,
    val choice: String,
    val sourceId: EntityId?,
    val sourceName: String?,
    val choices: List<String> = emptyList(),
    val candidateId: EntityId? = null,
    val stillToVote: List<EntityId> = emptyList(),
) : GameEvent

/** A single trigger point, after the last vote (including optional additional votes). */
@Serializable
@SerialName("VotingFinishedEvent")
data class VotingFinishedEvent(val ballots: List<VoteCastEvent>) : GameEvent

/**
 * A creature type that had been chosen secretly is now public information — "Reveal the creature
 * type you chose" (A Killer Among Us), the reveal half of the hidden-agenda pair (CR 702.106c).
 *
 * It announces *what* the choice was, and fires once, when the reveal cost is paid.
 */
@Serializable
@SerialName("CreatureTypeRevealedEvent")
data class CreatureTypeRevealedEvent(
    val playerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String,
    val revealedType: String
) : GameEvent

/**
 * A creature's type was changed (e.g., "becomes a Goblin until end of turn").
 */
@Serializable
@SerialName("CreatureTypeChangedEvent")
data class CreatureTypeChangedEvent(
    val targetId: EntityId,
    val targetName: String,
    val newType: String,
    val sourceName: String
) : GameEvent

// =============================================================================
// Spell/Ability Events
// =============================================================================

/**
 * A spell was cast.
 */
@Serializable
@SerialName("SpellCastEvent")
data class SpellCastEvent(
    val spellEntityId: EntityId,
    /**
     * The name safe to show every audience at the moment of the cast. This remains the historical
     * serialized contract: an ordinary face-up cast stores its real name, while a face-down cast
     * stores [com.wingedsheep.engine.state.FACE_DOWN_DISPLAY_NAME].
     */
    val cardName: String,
    val casterId: EntityId,
    val targetNames: List<String> = emptyList(),
    val xValue: Int? = null,
    /**
     * Trusted underlying card identity and viewer entitlement snapshot captured from event-time
     * [com.wingedsheep.engine.view.Visibility]. Knowledge bookkeeping uses [underlyingCardName];
     * client projection selects one safe display name through this snapshot.
     *
     * `null` represents serialized events produced before this field existed. Their [cardName]
     * remains a safe presentation fallback and the only identity information that historical
     * event retained.
     */
    val cardPresentation: EventCardPresentation? = null,
    /**
     * The name the spell has on the stack ([com.wingedsheep.engine.mechanics.ObjectNames]): the face
     * it was cast as, or blank for a face-down spell, which has none (CR 708.2a). Null only in events
     * serialized before this field existed.
     */
    val spellName: String? = null,
    /**
     * Which optional-additional-cost mechanic this cast declared, or null when none — the fact
     * "whenever you cast a kicked spell" filters on (`SpellCastPredicate.WasKicked` matches
     * [ChoiceSlot.KICKED] only, so a bargained spell doesn't satisfy it).
     */
    val declaredCostSlot: ChoiceSlot? = null,
    /**
     * How many times this cast was kicked: the multikicker count (CR 702.33c), the number of
     * kicker costs paid for "kicker [A] and/or [B]" (CR 702.33d), 1 for a single kicker, 0 when
     * unkicked. Feeds `ContextPropertyKey.TIMES_TRIGGERING_SPELL_WAS_KICKED` (Rumbling Aftershocks).
     */
    val timesKicked: Int = 0,
    /** Total mana spent to cast this spell (for Expend trigger detection) */
    val totalManaSpent: Int = 0,
    /**
     * Number of distinct colors of mana spent to cast this spell (0–5); colorless is not a
     * color (CR 105.1) and never contributes. Feeds
     * `ContextPropertyKey.COLORS_SPENT_ON_TRIGGERING_SPELL` so a "Whenever you cast an instant
     * or sorcery spell, … for each color of mana spent to cast that spell" payoff on a separate
     * permanent (Magmablood Archaic) scales by the triggering spell's color count.
     */
    val distinctColorsSpent: Int = 0,
    /**
     * Producing-source subtypes of the mana spent on this cast (`Subtype.TREASURE` when any came
     * from a Treasure, `Subtype.CAVE` from a Cave, …). Drives SDK triggers built with
     * `Triggers.you.casts(requires = setOf(SpellCastPredicate.PaidWithManaFromSubtype(subtype)))`.
     * See [com.wingedsheep.engine.state.components.player.ManaPoolComponent.manaBySubtype].
     */
    val spentManaSubtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
    /**
     * Entity ids of the sources whose mana was spent on this cast. Drives
     * `SpellCastPredicate.PaidWithManaFromSource` ("cast … using mana produced by this land" —
     * Tecutlan, Barracks of the Thousand, The Myriad Pools).
     */
    val spentManaSourceIds: Set<EntityId> = emptySet(),
    /**
     * Number of mode picks recorded on this cast (size of
     * [com.wingedsheep.engine.state.components.stack.SpellOnStackComponent.chosenModes]).
     * `0` for non-modal spells. Drives `SpellCastPredicate.IsModal` matching and feeds
     * `ContextPropertyKey.MODES_CHOSEN_ON_TRIGGERING_SPELL` for cards like Riku of Many
     * Paths whose triggered ability scales by the cast's mode count.
     */
    val chosenModesCount: Int = 0,
    /**
     * Mana value of the cast spell (CR 202.3), captured at cast time. Distinct from
     * [totalManaSpent] (actual mana paid, which can differ with cost reductions, alternative
     * costs, or X). Feeds `ContextPropertyKey.TRIGGERING_SPELL_MANA_VALUE` so payoffs that key
     * off "a spell with equal or lesser mana value" (Kellan, the Kid) read the mana value of the
     * spell that fired the trigger — its {X} counted as the chosen X (CR 202.3e) — not the mana
     * spent on it.
     */
    val manaValue: Int = 0,
    /**
     * The zone this spell was cast from (CR 601.2a), or null when it couldn't be resolved. Purely
     * descriptive — triggers that care about the origin zone read
     * [com.wingedsheep.engine.state.CastSpellRecord] — but it is what lets the client say *where*
     * a spell came from instead of leaving every cast looking like a cast out of hand. See
     * [com.wingedsheep.engine.view.CastProvenance].
     */
    val castFromZone: Zone? = null,
    /**
     * Which alternative casting cost paid for this spell (CR 118.9), or null for a normal cast.
     * Mirrors [com.wingedsheep.engine.state.components.stack.SpellOnStackComponent.alternativeCost].
     */
    val alternativeCost: AlternativeCostType? = null,
    /**
     * Names of the permanents sacrificed to pay this cast's cost, as last known before they left
     * (CR 608.2h). Descriptive only, and only meaningful alongside [alternativeCost]: emerge
     * (CR 702.119a) prices itself off the sacrificed creature's mana value, so the log line has to
     * name the body or the reduced [totalManaSpent] looks arbitrary. See
     * [com.wingedsheep.engine.view.CastProvenance.logPhrase].
     */
    val sacrificedAsCostNames: List<String> = emptyList()
) : GameEvent {
    /**
     * Underlying card-definition identity when current event-time capture retained it; legacy
     * events kept only [cardName]. This is not the name characteristic of a face-down spell.
     */
    val underlyingCardName: String get() = cardPresentation?.semanticName ?: cardName
}

/**
 * An ability was activated.
 *
 * [costsTap] is true iff the activation cost includes the {T} symbol; [isManaAbility] is true for
 * mana abilities (CR 605.1). These let triggers distinguish the two "activates an ability" wordings:
 * "isn't a mana ability" (Flamescroll Celebrant — fired only for non-mana abilities, which use the
 * stack) versus "without {T} in its activation cost" (Antiquities Haunting Wind / Powerleech /
 * Artifact Possession — fired for any ability, mana or not, whose cost lacks {T}). [isLoyalty] marks
 * a planeswalker's loyalty ability (CR 606) for "whenever an opponent activates a loyalty ability"
 * (Gideon the Oathless).
 */
@Serializable
@SerialName("AbilityActivatedEvent")
data class AbilityActivatedEvent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val abilityEntityId: EntityId? = null,
    val costsTap: Boolean = false,
    val isManaAbility: Boolean = false,
    /** The "activate only once" keyword the ability carries (exhaust / power-up / boast), if any. */
    val onceOnlyKind: OnceOnlyAbilityKind? = null,
    /** True for a loyalty ability (CR 606) — "whenever you activate a loyalty ability". */
    val isLoyalty: Boolean = false,
    /**
     * How many loyalty counters the activation's cost removed (CR 606.4): N for a [−N] cost, the
     * chosen X for [−X], 0 for [+N] / [0] and for every non-loyalty ability. Read by "if you
     * removed two or more loyalty counters to activate it" (Way of the Mind Sculptor).
     */
    val loyaltyCountersRemoved: Int = 0,
    /**
     * The keyword ability the activated ability is (`ActivatedAbility.keyword`) — ninjutsu for a
     * ninjutsu activation — for "whenever you activate a ninjutsu ability" (Satoru Umezawa).
     */
    val keyword: com.wingedsheep.sdk.core.Keyword? = null,
    /**
     * The source as it last existed in the zone it was activated from ([sourceZone]), when its own
     * activation cost took it out of that zone (CR 113.7a) — a cracked fetch land, a sacrificed
     * Clue or Treasure, a graveyard card exiled to pay for its own embalm or scavenge. Null when the
     * source stays where it was. Trigger filters are matched
     * against it as an object in [sourceZone]: "an ability of an artifact, creature, or land on
     * the battlefield" (Harsh Mentor) still sees the sacrificed fetch land, and "an ability of a
     * card in your graveyard" (Neerdiv, Devious Diver) still sees the card its embalm exiled.
     */
    val sourceLastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /**
     * The zone the source was in when the ability was activated (CR 602.2) — battlefield, or the
     * graveyard / hand / exile / command zone for an ability that functions there. Null when the
     * emitter didn't record it, which the matcher reads as the battlefield.
     */
    val sourceZone: Zone? = null,
    val spentManaSubtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
    val hasXInCost: Boolean = false,
    val lifePaid: Int = 0,
) : GameEvent

/**
 * An ability triggered.
 */
@Serializable
@SerialName("AbilityTriggeredEvent")
data class AbilityTriggeredEvent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val description: String,
    val abilityEntityId: EntityId? = null,
    /**
     * What caused this ability to trigger, when a CR 603.3b meta-trigger can key on it: its own
     * source creature attacking ([AbilityTriggerCause.ATTACK], Firebender Ascension) or a permanent
     * entering the battlefield ([AbilityTriggerCause.PERMANENT_ENTERING], Strict Proctor). Read by
     * the [com.wingedsheep.sdk.scripting.EventPattern.AbilityTriggeredEvent] `cause` pattern. Null
     * for every other trigger and for ability copies (which don't re-fire the meta-trigger).
     */
    val triggerCause: AbilityTriggerCause? = null
) : GameEvent

/**
 * A spell or ability's target was randomly reselected (e.g., by Grip of Chaos).
 *
 * The names are the objects' real names; the ids travel with them so the client boundary can
 * mask a face-down object's name for each viewer who may not see it.
 */
@Serializable
@SerialName("TargetReselectedEvent")
data class TargetReselectedEvent(
    val spellOrAbilityId: EntityId,
    val spellOrAbilityName: String,
    val oldTargetId: EntityId?,
    val oldTargetName: String,
    val newTargetId: EntityId?,
    val newTargetName: String,
    val sourceName: String
) : GameEvent

/**
 * The game, not a player, chose a permanent, player or card at random ("target creature an opponent
 * controls chosen at random", "choose an opponent at random"). [candidateIds] is everything that
 * could have been picked, [chosenId] included, so a client can show the draw and not just its result.
 */
@Serializable
@SerialName("RandomTargetChosenEvent")
data class RandomTargetChosenEvent(
    val controllerId: EntityId,
    /** The object the choice was made for; null when it is already gone. */
    val sourceId: EntityId?,
    val sourceName: String,
    val candidateIds: List<EntityId>,
    val chosenId: EntityId,
    val chosenName: String
) : GameEvent

/** What one player had chosen in secret. An object is named by [entityId] too; null is a player who abstained. */
@Serializable
data class RevealedChoice(val playerId: EntityId, val answer: String?, val entityId: EntityId? = null)

/** Choices made in secret are turned over, all at the same moment. */
@Serializable
@SerialName("SecretChoicesRevealedEvent")
data class SecretChoicesRevealedEvent(
    val sourceId: EntityId?,
    val sourceName: String?,
    val choices: List<RevealedChoice>
) : GameEvent

/** The game drew [chosen] at random out of [options]: a number, a mode, a kind of counter. */
@Serializable
@SerialName("OptionDrawnAtRandomEvent")
data class OptionDrawnAtRandomEvent(
    val sourceId: EntityId?,
    val sourceName: String?,
    val options: List<String>,
    val chosen: String
) : GameEvent

/**
 * The game picked [chosenIds] at random out of [candidateIds], the cards of a hand, graveyard or other
 * zone ("discard a card at random", "return a card at random from your graveyard"). Names what it
 * can about hidden cards, so it is masked per viewer before it leaves the server.
 */
@Serializable
@SerialName("CardsChosenAtRandomEvent")
data class CardsChosenAtRandomEvent(
    /** Whose cards they are, or who discards them. */
    val playerId: EntityId,
    /** Where the cards were when the pick was made; null if they were in no zone. */
    val zone: Zone?,
    val sourceId: EntityId?,
    val sourceName: String?,
    val candidateIds: List<EntityId>,
    val chosenIds: List<EntityId>,
    val chosenNames: List<String>,
    /** The chosen cards are discarded, which shows them to everyone. */
    val discarding: Boolean
) : GameEvent

/**
 * A spell or ability resolved.
 */
@Serializable
@SerialName("ResolvedEvent")
data class ResolvedEvent(
    val entityId: EntityId,
    val name: String
) : GameEvent

/**
 * A copy of a spell was put onto the stack (Storm, Fork, Copy Target Spell, etc.).
 * Per rule 707.10 copies aren't cast, so this event is distinct from [SpellCastEvent]
 * and must not match "whenever you cast" triggers.
 */
@Serializable
@SerialName("SpellCopiedEvent")
data class SpellCopiedEvent(
    val copyEntityId: EntityId,
    val cardName: String,
    val controllerId: EntityId,
    val originalSpellId: EntityId? = null,
    val copyIndex: Int? = null,
    val copyTotal: Int? = null,
    /** The copy's mana value — the original's (CR 707.10), its X included (CR 202.3e), read the same way as [SpellCastEvent.manaValue]. */
    val manaValue: Int = 0
) : GameEvent

/**
 * A spell was countered.
 *
 * [countererId] is the controller of the spell or ability that countered it — the "you" of
 * "whenever a spell or ability you control counters a spell" (Baral, Chief of Compliance). Null
 * when a game rule rather than a spell or ability did the countering.
 */
@Serializable
@SerialName("SpellCounteredEvent")
data class SpellCounteredEvent(
    val spellEntityId: EntityId,
    val cardName: String,
    val countererId: EntityId? = null,
    val casterId: EntityId? = null
) : GameEvent

/**
 * An activated or triggered ability was countered.
 */
@Serializable
@SerialName("AbilityCounteredEvent")
data class AbilityCounteredEvent(
    val abilityEntityId: EntityId,
    val description: String,
    /**
     * The countered ability's source and controller, captured before the ability object is
     * destroyed. Countering removes an ability from the stack and it ceases to exist
     * (Rule 701.6a), so [abilityEntityId] resolves to nothing by the time this event is read —
     * these fields are the only surviving record of what was countered.
     *
     * [controllerId] is the *ability's* controller, which need not be whoever controls
     * [sourceId] now: once on the stack an ability exists independently of its source
     * (Rule 113.7a). Null only for a stack object carrying neither ability component — the same
     * case that yields the "Unknown ability" [description].
     */
    val sourceId: EntityId? = null,
    val sourceName: String? = null,
    val controllerId: EntityId? = null,
) : GameEvent

/**
 * A spell fizzled (all targets became invalid).
 */
@Serializable
@SerialName("SpellFizzledEvent")
data class SpellFizzledEvent(
    val spellEntityId: EntityId,
    val cardName: String,
    val reason: String
) : GameEvent

/**
 * A triggered or activated ability finished resolving and left the stack — the ability-side
 * counterpart of [ResolvedEvent]. Mana abilities don't use the stack and emit
 * [ManaAbilityResolvedEvent] instead.
 *
 * @property description The ability's text; empty for an activated ability, whose stack component
 *   carries no rendered text (the same gap [AbilityActivatedEvent] has).
 */
@Serializable
@SerialName("AbilityResolvedEvent")
data class AbilityResolvedEvent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val description: String,
    val abilityEntityId: EntityId? = null,
    val mentoredCreatureId: EntityId? = null
) : GameEvent

/**
 * A Saga's chapter ability resolved. Emitted by [com.wingedsheep.engine.mechanics.stack.StackResolver]
 * when a triggered ability carrying saga-chapter metadata finishes resolving. [isFinalChapter] is
 * true when [chapterNumber] equals the Saga's highest chapter number (CR 714) — the cue for
 * "Whenever the final chapter ability of a Saga you control resolves" (Tom Bombadil).
 *
 * @property sagaId The Saga permanent whose chapter ability resolved.
 * @property controllerId The Saga's controller (used to scope "Saga you control" triggers).
 * @property chapterNumber Which chapter ability resolved.
 * @property finalChapterNumber The Saga's highest chapter number.
 * @property isFinalChapter Whether [chapterNumber] is the final chapter.
 * @property sagaSnapshot The Saga as it stood on the battlefield when the chapter ability began
 *   resolving — "that Saga's mana value" (Narci, Fable Singer) once CR 714.4 has sacrificed it,
 *   even a token Saga that has since ceased to exist. Null if it had already left.
 */
@Serializable
@SerialName("SagaChapterResolvedEvent")
data class SagaChapterResolvedEvent(
    val sagaId: EntityId,
    val controllerId: EntityId,
    val chapterNumber: Int,
    val finalChapterNumber: Int,
    val isFinalChapter: Boolean,
    val sagaSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null
) : GameEvent

/**
 * The "action" half of a `ReflexiveTriggerEffect` ("You may [action]. When you do, [reflexiveEffect]")
 * completed successfully. Per CR 603.12, "when you do" is a genuinely separate reflexive triggered
 * ability — this event is what [com.wingedsheep.engine.event.TriggerDetector]'s
 * `detectReflexiveTriggers` pass turns into a real [com.wingedsheep.engine.event.PendingTrigger], so
 * the reflexive half goes on the stack, gets its target chosen as it's placed there, and gets a real
 * priority round before it resolves — instead of resolving inline/atomically with no response window.
 *
 * @property carriedPipeline Pipeline state the action produced (e.g. `Amass`'s army reference, a
 * discard's resolved count) that the reflexive effect may read via `EffectTarget.SingleEntity`/
 * `VariableReference` — carried across the stack round-trip since the reflexive ability builds a
 * fresh [com.wingedsheep.engine.handlers.EffectContext] when it resolves.
 */
@Serializable
@SerialName("ReflexiveAbilityTriggeredEvent")
data class ReflexiveAbilityTriggeredEvent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val granterId: EntityId? = null,
    val reflexiveEffect: com.wingedsheep.sdk.scripting.effects.Effect,
    val reflexiveTargetRequirements: List<com.wingedsheep.sdk.scripting.targets.TargetRequirement> = emptyList(),
    val descriptionOverride: String? = null,
    val carriedPipeline: com.wingedsheep.engine.handlers.PipelineState = com.wingedsheep.engine.handlers.PipelineState.EMPTY,
    val carriedObjectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment =
        com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    /**
     * The ORIGINAL ability's own trigger context (X value, triggering entity/player, damage/counter
     * amounts, etc.) — a reflexive effect (or its target filter) may reference any of these (e.g.
     * Fire Lord Sozin's "target creature card in the graveyard of the player dealt combat damage" or
     * Wildborn Preserver's "put X +1/+1 counters" reading the X the original ability's context held),
     * and the reflexive ability builds a brand-new `EffectContext` on resolve, so this must be
     * threaded across the stack round-trip rather than assumed to still be in scope.
     */
    val carriedTriggerContext: com.wingedsheep.engine.event.TriggerContext = com.wingedsheep.engine.event.TriggerContext()
) : GameEvent

/**
 * An ability fizzled (all targets became invalid).
 */
@Serializable
@SerialName("AbilityFizzledEvent")
data class AbilityFizzledEvent(
    val sourceId: EntityId,
    val description: String,
    val reason: String
) : GameEvent

/**
 * An optional ("you may") ability's may-question was resolved automatically from the controller's
 * persistent auto-answer yield instead of prompting (MTGO "Always yes/no" — backlog §C). Emitted so
 * the controller sees in the log that the system acted for them; it carries no rules effect of its
 * own (the chosen branch's own events follow when [answer] is true).
 */
@Serializable
@SerialName("AbilityAutoAnsweredEvent")
data class AbilityAutoAnsweredEvent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val answer: Boolean
) : GameEvent

/**
 * Automatic trigger ordering put [count] of [playerId]'s simultaneous triggered abilities on the
 * stack in an order they could have chosen differently (CR 603.3b) — the player had not turned on
 * ordering their own triggers, and the abilities weren't interchangeable copies. It carries no rules
 * effect; the controller's client uses it to point out, once, that they can choose the order.
 */
@Serializable
@SerialName("TriggersOrderedAutomaticallyEvent")
data class TriggersOrderedAutomaticallyEvent(
    val playerId: EntityId,
    val count: Int
) : GameEvent

/**
 * A player committed a crime (CR Outlaws of Thunder Junction). Emitted at the same time
 * as [SpellCastEvent], [AbilityActivatedEvent], or [AbilityTriggeredEvent] when at least
 * one initial target is an opponent, a permanent/spell/ability an opponent controls, or
 * a card in an opponent's graveyard. Emitted at most once per spell or ability.
 */
@Serializable
@SerialName("CommitCrimeEvent")
data class CommitCrimeEvent(
    val playerId: EntityId,
    val sourceEntityId: EntityId,
    val sourceName: String
) : GameEvent

/**
 * A player chose one or more targets. Emitted at the same time as [SpellCastEvent],
 * [AbilityActivatedEvent], or [AbilityTriggeredEvent] when the spell/ability has at least one
 * chosen target. Emitted at most once per spell or ability. [stackObjectId] is the spell/ability
 * on the stack (the trigger's triggering entity), so an effect resolving from a
 * "whenever a player chooses targets" trigger can read and change those targets (Psychic Battle).
 */
@Serializable
@SerialName("TargetsChosenEvent")
data class TargetsChosenEvent(
    val chooserId: EntityId,
    val stackObjectId: EntityId,
    val sourceName: String
) : GameEvent

// =============================================================================
// Combat Events
// =============================================================================

/**
 * Attackers were declared.
 *
 * [firstTimeAttackers] is the subset of [attackers] that were declared as an attacker
 * *for the first time this turn* — i.e. they had not attacked in an earlier combat phase
 * this turn. It backs `AttackPredicate.FirstTimeEachTurn` ("attacks for the first time
 * each turn"): the matcher cannot derive this from post-declaration state because the
 * per-turn attacker set already includes the just-declared attacker by detection time, so
 * the "first time" fact is captured on the event at declaration (mirroring
 * `LifeChangeEvent.firstThisTurn` / `BecomesTargetEvent.firstTimeByThisController`).
 *
 * [attackersAgainstPlayer] is the subset of [attackers] declared as attacking a **player**
 * (CR 508.1), as opposed to a planeswalker or battle. It backs
 * `AttackPredicate.DefenderIsPlayer` ("attacks an opponent"): the defender kind is fixed at
 * declaration and the event doesn't otherwise carry per-attacker defender identity, so the
 * player-vs-permanent fact is stamped here rather than re-derived downstream.
 * [attackersAgainstBattle] is the battle-defender sibling, backing
 * `AttackPredicate.DefenderIsBattle` ("attacks a battle").
 *
 * [attackersAloneAgainstPlayer] is the subset of [attackersAgainstPlayer] that are the only
 * creature declared as attacking their player — "attacks a player alone" (CR 506.6). It backs
 * `AttackPredicate.AloneAgainstPlayer`; it needs every attacker's defender, which the event
 * doesn't otherwise carry, so it's stamped here too.
 */
@Serializable
@SerialName("AttackersDeclaredEvent")
data class AttackersDeclaredEvent(
    val attackers: List<EntityId>,
    val attackerNames: List<String> = emptyList(),
    val attackingPlayerId: EntityId? = null,
    val firstTimeAttackers: Set<EntityId> = emptySet(),
    val attackersAgainstPlayer: Set<EntityId> = emptySet(),
    val attackersAgainstBattle: Set<EntityId> = emptySet(),
    val attackersAloneAgainstPlayer: Set<EntityId> = emptySet()
) : GameEvent

/**
 * Blockers were declared.
 */
@Serializable
@SerialName("BlockersDeclaredEvent")
data class BlockersDeclaredEvent(
    override val blockers: Map<EntityId, List<EntityId>>,  // blocker -> blocked attackers
    override val blockerNames: Map<EntityId, String> = emptyMap(),
    override val attackerNames: Map<EntityId, String> = emptyMap(),
    /**
     * The defending player submitting this declaration (for the whole side under shared team
     * turns). Separate defending sides declare in turn; null only on hand-built events.
     */
    val blockingPlayerId: EntityId? = null
) : GameEvent, BlockingRelationshipsEvent {
    override val newBlockers: Set<EntityId> get() = blockers.keys
    @kotlinx.serialization.Transient
    override val newlyBlockedAttackers: Set<EntityId> = blockers.values.flatten().toSet()
    override val previousBlockedCounts: Map<EntityId, Int> get() = emptyMap()
    @kotlinx.serialization.Transient
    override val blockedCounts: Map<EntityId, Int> = blockers.mapValues { it.value.size }
}

/**
 * A creature was goaded (CR 701.15). Emitted whenever a goader is newly added to
 * the creature's goader set — repeat goads by the same player are silent
 * (CR 701.15d) so this event fires at most once per (creature, goader) pair.
 */
@Serializable
@SerialName("CreatureGoadedEvent")
data class CreatureGoadedEvent(
    val creatureId: EntityId,
    val creatureName: String,
    val goaderId: EntityId,
    val goaderName: String
) : GameEvent

/**
 * A creature's goaded designation lapsed (CR 701.15a). Emitted at the start of
 * each goader's next turn as that player is removed from the creature's goader
 * set, with [stillGoadedByPlayerIds] listing any goaders still in effect after
 * the removal. When the set is empty, the [GoadedComponent] has been removed.
 */
@Serializable
@SerialName("CreatureNoLongerGoadedEvent")
data class CreatureNoLongerGoadedEvent(
    val creatureId: EntityId,
    val creatureName: String,
    val expiredGoaderId: EntityId,
    val stillGoadedByPlayerIds: Set<EntityId>
) : GameEvent

// =============================================================================
// Turn/Phase Events
// =============================================================================

/**
 * The phase changed.
 */
@Serializable
@SerialName("PhaseChangedEvent")
data class PhaseChangedEvent(
    val newPhase: Phase
) : GameEvent

/**
 * The step changed.
 */
@Serializable
@SerialName("StepChangedEvent")
data class StepChangedEvent(
    val newStep: Step
) : GameEvent

/**
 * An effect restarted the game (CR 728). The old game ended with no winner, loser or draw, and a new
 * one began with [startingPlayerId] — the controller of the restarting effect — taking the first turn
 * (CR 728.1a). Everything after this event belongs to the new game.
 */
@Serializable
@SerialName("GameRestartedEvent")
data class GameRestartedEvent(
    val startingPlayerId: EntityId
) : GameEvent

/**
 * A Magic subgame began (CR 729.2): the main game is discontinued and everything after this event,
 * up to the matching [SubgameEndedEvent], belongs to the subgame. [startingPlayerId] was chosen at
 * random to go first; [depth] is 1 for a subgame of the main game, 2 for a subgame of that one
 * (CR 729.6). [sourceName] is the spell that created it.
 */
@Serializable
@SerialName("SubgameStartedEvent")
data class SubgameStartedEvent(
    val startingPlayerId: EntityId,
    val depth: Int,
    val sourceName: String? = null,
) : GameEvent

/**
 * A Magic subgame ended (CR 729.5) and its main game resumed. [winnerIds] won it — empty for a
 * draw — and [nonWinnerIds] are the players who didn't. Everything after this event belongs to the
 * main game again.
 */
@Serializable
@SerialName("SubgameEndedEvent")
data class SubgameEndedEvent(
    val winnerIds: List<EntityId>,
    val nonWinnerIds: List<EntityId>,
    val depth: Int,
    val sourceName: String? = null,
) : GameEvent

/**
 * An effect ended the turn (CR 724.1 — Ultima, Time Stop). Emitted once the expedited process has
 * reached the cleanup step, just before the next turn begins. Triggered abilities that triggered
 * before this point never go on the stack (CR 724.1a), so [com.wingedsheep.engine.core.Settler]
 * detects triggers only from the events after the last one of these.
 */
@Serializable
@SerialName("TurnEndedByEffectEvent")
data class TurnEndedByEffectEvent(
    val activePlayerId: EntityId
) : GameEvent

/**
 * The turn changed.
 */
@Serializable
@SerialName("TurnChangedEvent")
data class TurnChangedEvent(
    val turnNumber: Int,
    val activePlayerId: EntityId,
    /** An extra turn (CR 500.7), not the next one around the table. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val extraTurn: Boolean = false
) : GameEvent

/**
 * The game's day/night designation changed (CR 731). [oldDesignation] is `null` when the game gains
 * a designation from the "neither" state it starts in (CR 731.1); a non-null → non-null change is a
 * "day becomes night" / "night becomes day" flip (CR 731.1a). [sourceName] attributes the change —
 * the untap-step turn-based action (CR 502.2), a daybound/nightbound keyword (CR 702.145d/g), or an
 * effect such as Into the Night.
 */
@Serializable
@SerialName("DayNightChangedEvent")
data class DayNightChangedEvent(
    val oldDesignation: com.wingedsheep.sdk.core.DayNight?,
    val newDesignation: com.wingedsheep.sdk.core.DayNight,
    val sourceName: String
) : GameEvent

/**
 * Priority changed to a player.
 */
@Serializable
@SerialName("PriorityChangedEvent")
data class PriorityChangedEvent(
    val playerId: EntityId
) : GameEvent

// =============================================================================
// Permanent Events
// =============================================================================

/**
 * A permanent was tapped.
 *
 * @property tappedById the player who tapped it — the controller of the spell, ability, or cost
 *   payment that caused the permanent to become tapped. A permanent tapped as a turn-based action
 *   (declaring it as an attacker) or to pay its own controller's cost is tapped by its controller,
 *   which is why [com.wingedsheep.engine.core.tap] defaults this to the permanent's controller
 *   rather than leaving it unattributed. Drives the "whenever **you tap** a creature an opponent
 *   controls" trigger family ([com.wingedsheep.sdk.scripting.EventPattern.TapEvent.tapper]); null
 *   only for a permanent with no controller at all.
 * @property reason *why* it became tapped, for triggers that name a cause ("becomes tapped to pay a
 *   teamwork cost" — [com.wingedsheep.sdk.scripting.EventPattern.TapEvent.reason]). Orthogonal to
 *   [tappedById], which says *who* tapped it: a teamwork tap and an attack tap are both performed by
 *   the permanent's own controller. Defaults to [TapReason.UNSPECIFIED] — only the tap sites the
 *   engine has been taught to classify name a cause, and an unclassified tap must never masquerade
 *   as a classified one. The default also lets an event serialized before the field existed decode
 *   unchanged.
 * @property firstThisTurn true when this is the **first time this permanent became tapped this
 *   turn** — the per-permanent rider
 *   ([com.wingedsheep.sdk.scripting.EventPattern.TapEvent.firstTimeEachTurn], Captain America,
 *   Living Legend). Computed against the permanent's
 *   [com.wingedsheep.engine.state.components.battlefield.HasBecomeTappedComponent] stamp
 *   *before* [com.wingedsheep.engine.core.tap] records this tap, so the tap that sets the stamp is
 *   itself reported as the first one. A permanent that entered the battlefield tapped never became
 *   tapped (CR 701.26a), so it carries no stamp and its first real tap that turn reports true.
 *   Defaults to true, matching [BecameSaddledEvent.firstThisTurn]: a hand-constructed or
 *   previously-serialized event names no earlier tap.
 */
@Serializable
@SerialName("TappedEvent")
data class TappedEvent(
    val entityId: EntityId,
    val entityName: String,
    val tappedById: EntityId? = null,
    val reason: TapReason = TapReason.UNSPECIFIED,
    val firstThisTurn: Boolean = true
) : GameEvent

/**
 * A permanent was exerted (CR 701.43a) — it won't untap during its controller's next untap step.
 * Lets animations and "whenever you exert a creature" triggers (Vizier of the True) react instead
 * of the state changing silently. Emitted for every exert, including re-exerting an
 * already-exerted permanent (CR 701.43b): the player still exerted it.
 */
@Serializable
@SerialName("ExertedEvent")
data class ExertedEvent(
    val entityId: EntityId,
    val entityName: String,
    /** The player who exerted it — "whenever **you** exert a creature". */
    val exertedBy: EntityId,
    /**
     * True when the exert was chosen as an optional cost to attack ("you may exert this creature
     * as it attacks", CR 701.43d / 508.1g) — the only exert that fires the linked "when you do"
     * trigger (CR 607.2h). False for an exert paid as an activated ability's cost.
     */
    val asItAttacks: Boolean = false,
) : GameEvent

/**
 * A permanent became saddled (CR 702.171b) — a Saddle ability resolved. Lets animations and
 * "whenever this becomes saddled" triggers react instead of the state changing silently.
 *
 * [firstThisTurn] is true when the permanent was not already saddled when this Saddle ability
 * resolved — i.e. this is the first time it became saddled this turn. Saddle may be activated
 * again while a permanent is already saddled (CR 702.171a/b), and the SaddledComponent persists
 * until the cleanup step, so a second activation in the same turn reports false. Drives the
 * "becomes saddled for the first time each turn" intervening-if (Stubborn Burrowfiend).
 */
@Serializable
@SerialName("BecameSaddledEvent")
data class BecameSaddledEvent(
    val entityId: EntityId,
    val entityName: String,
    val firstThisTurn: Boolean = true
) : GameEvent

/**
 * A Vehicle became crewed — one of its crew abilities resolved (CR 702.122e). Lets "whenever this
 * Vehicle becomes crewed" triggers react.
 *
 * [firstThisTurn] is true when no earlier crew ability of this permanent resolved this turn
 * (counted on [com.wingedsheep.engine.state.components.battlefield.CrewSaddleContributorsComponent.crewResolutions]);
 * drives the "becomes crewed for the first time each turn" rider.
 */
@Serializable
@SerialName("BecameCrewedEvent")
data class BecameCrewedEvent(
    val entityId: EntityId,
    val entityName: String,
    val firstThisTurn: Boolean = true
) : GameEvent

/**
 * A Case became solved (CR 719.3b) — its "To solve" trigger resolved with the condition met.
 * Fires once per permanent: the designation is sticky, and the trigger's intervening-if stops an
 * already-solved Case from triggering again, so there is no "already solved" flag to carry.
 *
 * Emitted so the log and the client can show the moment a Case flips, and so "whenever a Case you
 * control becomes solved" payoffs have an event to match.
 */
@Serializable
@SerialName("CaseSolvedEvent")
data class CaseSolvedEvent(
    val entityId: EntityId,
    val entityName: String,
    /**
     * The player who solved it — the Case's controller at the moment the "To solve" trigger
     * resolved. Carried on the event rather than looked up from the Case, because a "whenever you
     * solve a Case" payoff (Case File Auditor) is matched after the fact, when the Case may already
     * have been sacrificed by its own Solved ability.
     */
    val controllerId: EntityId
) : GameEvent

/**
 * A player took the companion special action (CR 702.139a, 116.2g): paid {3} and put their revealed
 * companion from outside the game into their hand. The card's own move is a separate
 * [ZoneChangeEvent] (sideboard → hand); this one carries what the log announces, since a move
 * between two hidden zones names no card — but a revealed companion is public.
 */
@Serializable
@SerialName("CompanionPutIntoHandEvent")
data class CompanionPutIntoHandEvent(
    val playerId: EntityId,
    val cardId: EntityId,
    val cardName: String,
) : GameEvent

/**
 * A player took the CR 116.2d special action: paid [cost] to ignore [sourceName]'s static effect
 * until end of turn (Leonin Arbiter).
 */
@Serializable
@SerialName("StaticEffectIgnoredEvent")
data class StaticEffectIgnoredEvent(
    val playerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String,
    val cost: String,
) : GameEvent

/**
 * A player took the CR 116.2c special action: paid [cost] to stop [sourceName]'s delayed triggered
 * ability before it triggered (Quenchable Fire's {U}). The trigger is gone.
 */
@Serializable
@SerialName("DelayedTriggerStoppedEvent")
data class DelayedTriggerStoppedEvent(
    val playerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String,
    val cost: String,
) : GameEvent

/**
 * A creature became renowned (CR 702.112b) — its renown trigger resolved with the intervening-`if`
 * still holding.
 *
 * Fires once per permanent: the designation is sticky and renown's intervening-`if` stops an
 * already-renowned creature from triggering again (CR 702.112c), so there is no "already renowned"
 * flag to carry.
 *
 * Emitted so the log and the client can show the moment a creature is renowned, and so "when this
 * creature becomes renowned" (Relic Seeker) and "whenever a creature you control becomes renowned"
 * (Valeron Wardens) payoffs have an event to match.
 */
@Serializable
@SerialName("BecameRenownedEvent")
data class BecameRenownedEvent(
    val entityId: EntityId,
    val entityName: String,
    /**
     * The renowned creature's controller as the renown trigger resolved. Carried on the event for
     * the same reason [CaseSolvedEvent.controllerId] is: a "whenever a creature *you control*
     * becomes renowned" payoff is matched after the fact.
     */
    val controllerId: EntityId
) : GameEvent

/**
 * A permanent became monstrous (CR 701.37b) — a monstrosity ability resolved on a permanent that
 * wasn't yet monstrous. Fires once per permanent: the designation is sticky and monstrosity does
 * nothing to a permanent that is already monstrous. Matches "when this creature becomes
 * monstrous" (Ember Swallower) payoffs.
 */
@Serializable
@SerialName("BecameMonstrousEvent")
data class BecameMonstrousEvent(
    val entityId: EntityId,
    val entityName: String,
    /** The monstrous permanent's controller as the ability resolved, for "you control" filters. */
    val controllerId: EntityId,
    /**
     * The X of the "monstrosity X" ability that made it monstrous (CR 701.37c), read by its
     * becomes-monstrous triggers as their own X. Null for a fixed "monstrosity N".
     */
    val xValue: Int? = null
) : GameEvent

/**
 * An Aura, Equipment, or Fortification became attached to a permanent (CR 603.2f). Emitted only
 * at the moment of attaching — when the attachment moves onto a new host — not when an
 * already-attached state persists, and not on phasing in/out (CR 702.26j). Emitted from every
 * attach site: aura ETB onto its enchant target (StackResolver), equip resolution
 * (AttachEquipmentExecutor), and an aura moved onto the battlefield attached by an effect
 * (MoveCollectionExecutor).
 *
 * Drives the "becomes attached" trigger family
 * ([com.wingedsheep.sdk.scripting.EventPattern.BecomesAttachedEvent]): Assimilation Aegis
 * ("whenever this Equipment becomes attached to a creature") and Eriette, the Beguiler
 * ("whenever an Aura you control becomes attached to a … permanent an opponent controls").
 *
 * @property attachmentId the aura/equipment that became attached (the triggering entity).
 * @property attachedToId the permanent it became attached to.
 * @property controllerId the controller of the attachment.
 */
@Serializable
@SerialName("PermanentAttachedEvent")
data class PermanentAttachedEvent(
    val attachmentId: EntityId,
    val attachmentName: String,
    val attachedToId: EntityId,
    val controllerId: EntityId,
) : GameEvent

/**
 * An Aura/Equipment became unattached from its host (CR 701.3d) — the mirror of
 * [PermanentAttachedEvent], driving the "becomes unattached" trigger family
 * ([com.wingedsheep.sdk.scripting.EventPattern.BecomesUnattachedEvent]): Stitcher's Graft.
 *
 * Emitted from **every** path that breaks an attachment, because the card asks for all of them:
 * the explicit unattach effect
 * ([com.wingedsheep.engine.handlers.effects.permanent.attachments.UnattachEquipmentExecutor]),
 * re-equipping onto a different host
 * ([com.wingedsheep.engine.handlers.effects.permanent.attachments.AttachEquipmentExecutor]), the
 * CR 704.5m/n state-based unattach
 * ([com.wingedsheep.engine.mechanics.sba.permanent.UnattachedAurasCheck]), and the attachment
 * itself leaving the battlefield while attached
 * ([com.wingedsheep.engine.handlers.effects.ZoneTransitionService]).
 *
 * @property attachmentId the aura/equipment that became unattached.
 * @property attachedToId the permanent it was attached to (its former host). May already have left
 *   the battlefield — that is the case where Stitcher's Graft's trigger fires but does nothing.
 * @property controllerId the attachment's controller at the moment it unattached. Captured here
 *   rather than read back off the entity because the leave-the-battlefield path has already
 *   stripped `ControllerComponent` by the time triggers are detected (CR 603.6e last-known
 *   information).
 */
@Serializable
@SerialName("PermanentUnattachedEvent")
data class PermanentUnattachedEvent(
    val attachmentId: EntityId,
    val attachmentName: String,
    val attachedToId: EntityId,
    val controllerId: EntityId,
    val formerHost: com.wingedsheep.engine.state.ObjectRef? = null,
) : GameEvent

/**
 * A player tapped a permanent for mana (a mana ability with {T} in its cost resolved) — a land, an
 * artifact like Sol Ring or a Treasure, a creature.
 *
 * Drives the "Whenever a player taps a [permanent] for mana" trigger family
 * ([com.wingedsheep.sdk.scripting.EventPattern.PermanentTappedForMana]); the land triggers
 * (Forbidden Orchard, Manabarbs) are the same pattern narrowed to lands. Emitted by the manual
 * mana-ability pipeline and, through [tapForMana], by every auto-pay / explicit-source path, so the
 * trigger fires however the player paid.
 */
@Serializable
@SerialName("PermanentTappedForManaEvent")
data class PermanentTappedForManaEvent(
    val tapperId: EntityId,
    val permanentId: EntityId,
    val permanentName: String,
    /**
     * The permanent as it last existed, when paying for or resolving its own mana ability took it off
     * the battlefield (`{T}, Sacrifice this land`, Gemstone Mine's last counter). It was still tapped for mana.
     */
    val lastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /**
     * The colors of the mana the permanent's mana ability produced — "the mana that land produced"
     * (C.A.M.P.). Empty for colorless mana, and on the few legacy auto-pay paths that tap a source
     * without knowing what it was credited with.
     */
    val producedColors: Set<Color> = emptySet(),
) : GameEvent

/**
 * A mana ability of [sourceId] resolved, producing [amount] mana for [playerId] — "whenever a mana
 * ability of this creature resolves" ([com.wingedsheep.sdk.scripting.EventPattern.ManaAbilityResolved]).
 * Emitted by the manual mana-ability pipeline for every mana ability (with or without {T}) and,
 * through [tapForMana], by every auto-pay path that taps the source. A source sacrificed to pay
 * (a Treasure) is gone before its ability resolves, so nothing of its can trigger. [amount] is what the ability itself produced, after
 * replacements (Damping Sphere) and before separate triggered mana abilities (Mana Flare).
 */
@Serializable
@SerialName("ManaAbilityResolvedEvent")
data class ManaAbilityResolvedEvent(
    val playerId: EntityId,
    val sourceId: EntityId,
    val amount: Int,
) : GameEvent

/**
 * A permanent was untapped.
 */
@Serializable
@SerialName("UntappedEvent")
data class UntappedEvent(
    val entityId: EntityId,
    val entityName: String
) : GameEvent

/**
 * Two creatures became soulbond-paired (CR 702.95b). Emitted once for the pair, not once per half.
 */
@Serializable
@SerialName("CreaturesPairedEvent")
data class CreaturesPairedEvent(
    val firstId: EntityId,
    val firstName: String,
    val secondId: EntityId,
    val secondName: String,
    val controllerId: EntityId
) : GameEvent

/**
 * A soulbond pair was broken (CR 702.95e) — one half left the battlefield, stopped being a
 * creature, or changed controller. Emitted once per pair by `SoulbondPairingCheck`, naming the half
 * that is still around ([entityId]) and the one it was paired with ([formerPartnerId]), which may
 * already be gone.
 */
@Serializable
@SerialName("CreaturesUnpairedEvent")
data class CreaturesUnpairedEvent(
    val entityId: EntityId,
    val entityName: String,
    val formerPartnerId: EntityId
) : GameEvent

/**
 * A permanent phased out (Rule 702.26).
 */
@Serializable
@SerialName("PhasedOutEvent")
data class PhasedOutEvent(
    val entityId: EntityId,
    val entityName: String
) : GameEvent

/**
 * A permanent phased in (Rule 702.26).
 */
@Serializable
@SerialName("PhasedInEvent")
data class PhasedInEvent(
    val entityId: EntityId,
    val entityName: String
) : GameEvent

/**
 * Counters were added to a permanent.
 */
@Serializable
@SerialName("CountersAddedEvent")
data class CountersAddedEvent(
    val entityId: EntityId,
    val counterType: CounterType,
    val amount: Int,
    val entityName: String = "",
    /**
     * True when this is the first counter placement on [entityId] this turn. Drives
     * "first time counters have been put on that creature this turn" intervening-if triggers
     * (Stalwart Successor). Computed against the target's [ReceivedCountersThisTurnComponent]
     * before that marker is set; defaults to false for emitters that don't track it.
     */
    val firstThisTurn: Boolean = false,
    /**
     * True when no [counterType] counter had been put on [entityId] yet this turn — the per-kind
     * window behind a kind-scoped "if it's the first time **+1/+1** counters have been put on that
     * permanent this turn" (Botanical Brawler), which an earlier counter of another kind does not
     * close. Unlike [firstThisTurn] it is not creature-only. Read before the placement is marked;
     * defaults to false for emitters that don't track it.
     */
    val firstOfTypeThisTurn: Boolean = false,
    /**
     * The player who *put* these counters, per CR 122.6a — the controller of the effect that
     * placed them, that permanent's controller (for a permanent entering with counters), the mover's
     * controller (CR 122.5: moving a counter "puts" it on the destination), or the damage source's
     * controller (wither, CR 702.80). Drives "Whenever **you** put one or more counters on a
     * creature" triggers ([com.wingedsheep.sdk.scripting.EventPattern.CountersPlacedEvent.placedBy]).
     * `null` for the few paths that don't attribute a placer (saga lore counters, poison counters on
     * players); a null placer never matches a placer-restricted trigger.
     */
    val placedBy: EntityId? = null,
    /**
     * How many [counterType] counters [entityId] had immediately after *this* placement, or null
     * when the emitter didn't record it. Read by the ordinal "when the Nth counter is put on"
     * template ([com.wingedsheep.sdk.scripting.EventPattern.CountersPlacedEvent.nth]); like
     * [CountersRemovedEvent.remainingCount] it can't be re-derived at detection time when one
     * resolution makes several placements on the same permanent, so the matcher falls back to the
     * live count only when this is null.
     */
    val totalCount: Int? = null
) : GameEvent

/**
 * Counters were removed from a permanent.
 *
 * @property remainingCount How many counters of [counterType] the permanent had left immediately
 *   after *this* removal, or null when the emitter didn't record it. It can't be re-derived from
 *   game state at trigger-detection time: several removals can happen in one batch (two attackers
 *   damaging the same battle), and by the time triggers are detected the state shows the count
 *   after *all* of them — which would make every removal in the batch look like the one that
 *   emptied the permanent. "When the last counter is removed" (CR 310.12b) reads this field, and
 *   falls back to the live count when it is null.
 */
@Serializable
@SerialName("CountersRemovedEvent")
data class CountersRemovedEvent(
    val entityId: EntityId,
    val counterType: CounterType,
    val amount: Int,
    val entityName: String = "",
    val remainingCount: Int? = null,
    /**
     * True when a counter-spending damage prevention ability did this removal — the "**this
     * way**" in Magma Pummeler's "When one or more counters are removed from this creature this
     * way, it deals that much damage to any target."
     *
     * Without it that trigger would also fire for a counter leaving as a cost, or removed by an
     * opponent's effect, which the printed wording excludes. It is a property of the removal, not
     * of the permanent, so it rides the event rather than living in state.
     */
    val byDamagePrevention: Boolean = false,
    /**
     * The player who *removed* these counters — the controller of the effect that removed them,
     * or the player who paid a remove-counters cost. Drives "When **you** remove the last
     * intervention counter" ([com.wingedsheep.sdk.scripting.EventPattern.CountersRemovedEvent.removedBy]).
     * `null` for removals no player made (state-based actions, damage removing counters); a null
     * remover never matches a remover-restricted trigger.
     */
    val removedBy: EntityId? = null
) : GameEvent

// =============================================================================
// Card Events
// =============================================================================

/**
 * Cards were drawn.
 */
@Serializable
@SerialName("CardsDrawnEvent")
data class CardsDrawnEvent(
    val playerId: EntityId,
    val count: Int,
    val cardIds: List<EntityId>,
    val cardNames: List<String> = emptyList(),
    /** Additional players entitled to this identity at the moment of the draw. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val identityViewers: Set<EntityId> = emptySet(),
    /** The card whose cycling ability caused these draws (`EventPattern.DrawEvent.cyclingOf`), else null. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val cycledCardId: EntityId? = null,
) : GameEvent

/**
 * A card was revealed from the first draw of a turn.
 * Emitted when a permanent with RevealFirstDrawEachTurn is on the battlefield
 * and the controller draws their first card of a turn.
 *
 * [revealedBy] lists the permanents whose reveal applied to this draw; a "whenever you reveal
 * … this way" trigger only fires for its own source (CR 607.1).
 */
@Serializable
@SerialName("CardRevealedFromDrawEvent")
data class CardRevealedFromDrawEvent(
    val playerId: EntityId,
    val cardEntityId: EntityId,
    val cardName: String,
    val isCreature: Boolean,
    val revealedBy: List<EntityId> = emptyList()
) : GameEvent

/**
 * A player failed to draw (empty library).
 */
@Serializable
@SerialName("DrawFailedEvent")
data class DrawFailedEvent(
    val playerId: EntityId,
    val reason: String
) : GameEvent

/**
 * Cards were discarded.
 */
@Serializable
@SerialName("CardsDiscardedEvent")
data class CardsDiscardedEvent(
    val playerId: EntityId,
    val cardIds: List<EntityId>,
    val cardNames: List<String> = emptyList(),
    /**
     * True when the discard is the cost of a cycling/typecycling ability (CR 702.29a). Cycling
     * really is a discard, so "whenever you discard" triggers still fire on it; only a
     * `DiscardEvent(cause = ZoneChangeCause.NotCycled)` trigger skips it. The client suppresses the
     * "You discarded X" log line, because the accompanying [CardCycledEvent] already narrates the
     * same action.
     */
    val asCyclingCost: Boolean = false,
    /** Unrevealed hidden-zone discard replacements leave characteristics undefined. */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val undefinedCharacteristics: Set<EntityId> = emptySet(),
    /**
     * How many cards [playerId] had discarded earlier this turn — the length of the
     * `CardsDiscardedThisTurnComponent.history` prefix before this event's cards. Stamped at the
     * discard site, so "for the first time each turn" stays exact even when one resolution emits
     * several discard events (detection reads the post-batch history).
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val priorDiscardsThisTurn: Int = 0,
    /**
     * Controller of the spell or ability that caused this discard — null for a discard paid as a
     * cost and for the cleanup-step hand-size discard (CR 514.1), neither of which a spell or
     * ability causes. Read by `EventPattern.DiscardEvent.cause` and, as "that player", by
     * `Player.ControllerOfCause` (Psychic Purge). Stamped here rather than looked up later because
     * the cause has usually left the stack by the time the trigger resolves.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val causeControllerId: EntityId? = null,
) : GameEvent

/**
 * Cards were milled (CR 701.17) — emitted once per mill instruction, after its zone changes, with
 * every card it moved out of a library, in order. One instruction can make several players mill
 * ("each player mills a card"); each card's owner is the player who milled it. A card a
 * replacement sent elsewhere (exile instead of the graveyard) is still a milled card (CR 701.17c).
 * Only a real mill emits this: surveil and other top-of-library moves don't.
 */
@Serializable
@SerialName("CardsMilledEvent")
data class CardsMilledEvent(
    val cardIds: List<EntityId>,
    val ownerIds: List<EntityId>,
    val cardNames: List<String> = emptyList(),
) : GameEvent {
    init {
        require(ownerIds.size == cardIds.size) { "ownerIds must parallel cardIds" }
    }
}

/**
 * A player needs to discard cards during cleanup.
 */
@Serializable
@SerialName("DiscardRequiredEvent")
data class DiscardRequiredEvent(
    val playerId: EntityId,
    val count: Int
) : GameEvent

/**
 * Why a library was shuffled. Only [SPELL_OR_ABILITY] satisfies "a spell or ability causes a
 * player to shuffle their library" (Psychogenic Probe) — the other two are game rules shuffling
 * as part of setting up, not effects, so no ability may key off them.
 */
enum class ShuffleCause {
    /** An effect of a resolving spell, an ability, or a replacement effect (CR 701.24). */
    SPELL_OR_ABILITY,

    /** Shuffling each opening library while the game is set up (CR 103.2). */
    GAME_SETUP,

    /** Shuffling a hand back to take a mulligan (CR 103.5). */
    MULLIGAN
}

/**
 * Library was shuffled (CR 701.24).
 *
 * Emitted once per shuffle, so two effects shuffling the same library simultaneously produce two
 * events and any shuffle trigger fires twice (CR 701.24f). A library holding zero or one cards is
 * still shuffled and still emits (CR 701.24e), as is a search-then-shuffle where the found cards
 * are held out of the randomization (CR 701.24b).
 *
 * [cause] defaults to [ShuffleCause.SPELL_OR_ABILITY] because every shuffle that happens once the
 * game is under way is caused by one; the two game-rules shuffles ([ShuffleCause.GAME_SETUP],
 * [ShuffleCause.MULLIGAN]) name themselves at their emission sites.
 */
@Serializable
@SerialName("LibraryShuffledEvent")
data class LibraryShuffledEvent(
    val playerId: EntityId,
    val cause: ShuffleCause = ShuffleCause.SPELL_OR_ABILITY,
    /** Controller of the effect instructing the shuffle, independent of whose library it is. */
    val causeControllerId: EntityId? = null
) : GameEvent

/**
 * Permanents were sacrificed.
 */
@Serializable
@SerialName("PermanentsSacrificedEvent")
data class PermanentsSacrificedEvent(
    val playerId: EntityId,
    val permanentIds: List<EntityId>,
    val permanentNames: List<String> = emptyList()
) : GameEvent

/**
 * A creature exploited a creature (CR 702.110b): the controller of an exploit ability sacrificed a
 * creature as that ability resolved. Emitted once per sacrificed creature by `EmitExploitedEventExecutor`
 * (wired into the `exploit()` reflexive action right after the sacrifice), so external watchers —
 * [com.wingedsheep.sdk.scripting.EventPattern.ExploitedEvent], e.g. Skull Skaab — can react. Declining the
 * optional sacrifice sacrifices nothing, so no event is emitted.
 *
 * @property exploiterId The creature with exploit that did the sacrificing (the "exploiter").
 * @property exploiterControllerId Controller of the exploit ability (scopes "a creature *you* control exploits").
 * @property sacrificedId The creature that was sacrificed.
 * @property sacrificedWasToken Last-known token-ness of the sacrificed creature, snapshotted **before** the
 *   zone change — the creature is gone by the time watchers resolve. Drives Skull Skaab's "nontoken" clause.
 * @property sacrificedName The sacrificed creature's name (for display).
 * @property sourceName The exploiter's name (for display).
 */
@Serializable
@SerialName("ExploitedEvent")
data class ExploitedEvent(
    val exploiterId: EntityId,
    val exploiterControllerId: EntityId,
    val sacrificedId: EntityId,
    val sacrificedWasToken: Boolean,
    val sacrificedName: String,
    val sourceName: String,
    /** A returned permanent with the same entity id did not perform the old object's exploit. */
    val exploiterIsCurrent: Boolean = true,
) : GameEvent

/**
 * A creature trained (CR 702.149c): a resolving training ability put one or more +1/+1 counters on
 * this creature. Emitted by `EmitKeywordCounterEventExecutor` — the tail of the `training()` ability's
 * composite, right after its `AddCountersEffect` — but **only when the counter actually landed**
 * (the ability places nothing under a "can't have counters put on it" prohibition, and then no event
 * fires, faithful to "puts one or more +1/+1 counters"). Drives "When this creature trains" payoffs
 * ([com.wingedsheep.sdk.scripting.EventPattern.TrainedEvent], e.g. Savior of Ollenbock).
 *
 * Distinct from [CountersAddedEvent], which the same counter placement also emits for generic
 * "whenever counters are placed" watchers (Cloaked Cadet): this event marks that the placement came
 * from a *resolving training ability* specifically (the Option A distinction).
 *
 * @property trainedId The creature that trained (the trigger's subject; selected by the watching
 *   ability's `TriggerBinding` — SELF for "this creature trains").
 * @property controllerId The trained creature's controller at train time.
 * @property counters How many +1/+1 counters the training ability placed (>= 1; normally 1, more
 *   under a Hardened Scales / Doubling Season counter-placement replacement).
 * @property sourceName The trained creature's name (for display / logging).
 */
@Serializable
@SerialName("TrainedEvent")
data class TrainedEvent(
    val trainedId: EntityId,
    val controllerId: EntityId,
    val counters: Int,
    val sourceName: String
) : GameEvent

/**
 * The cost of a permanent's keyword ability was paid — echo's upkeep payment, or cumulative
 * upkeep's. Drives "when this creature's echo cost is paid" (Shah of Naar Isle) and "whenever you pay
 * this enchantment's cumulative upkeep" (Hibernation's End), both
 * [com.wingedsheep.sdk.scripting.EventPattern.KeywordCostPaidEvent]. Whatever
 * the payment itself did (mana spent, a card discarded) has already emitted its own events.
 *
 * @property permanentId The permanent whose keyword cost was paid (the trigger's subject).
 * @property keyword The keyword whose cost it was.
 * @property controllerId The player whose ability asked for the payment, and who paid it.
 * @property manaSpent The mana that paid it, for "spent this way"; null when no mana payment was recorded.
 */
@Serializable
@SerialName("KeywordCostPaidEvent")
data class KeywordCostPaidEvent(
    val permanentId: EntityId,
    val keyword: com.wingedsheep.sdk.core.Keyword,
    val controllerId: EntityId,
    val manaSpent: com.wingedsheep.engine.mechanics.mana.SpentMana? = null
) : GameEvent

/**
 * A creature evolved (CR 702.100b): one or more +1/+1 counters were put on it as a result of its
 * evolve ability resolving. The evolve twin of [TrainedEvent], emitted by
 * `EmitKeywordCounterEventExecutor` at the tail of `evolveTriggeredAbility()` only when the counter
 * actually landed. Drives "Whenever this creature evolves" payoffs
 * ([com.wingedsheep.sdk.scripting.EventPattern.EvolvedEvent], e.g. Watchful Radstag).
 *
 * @property evolvedId The creature that evolved (the trigger's subject).
 * @property controllerId The evolved creature's controller at evolve time.
 * @property counters How many +1/+1 counters the evolve ability placed (>= 1).
 * @property sourceName The evolved creature's name (for display / logging).
 */
@Serializable
@SerialName("EvolvedEvent")
data class EvolvedEvent(
    val evolvedId: EntityId,
    val controllerId: EntityId,
    val counters: Int,
    val sourceName: String
) : GameEvent

/**
 * A permanent was championed (CR 702.72c): a resolving champion ability exiled it as the direct
 * result of that ability. Emitted by `EmitChampionedEventExecutor` — the `then` branch of the gate
 * the `champion()` helper builds (`com.wingedsheep.sdk.dsl.champion`) — and therefore **only when a
 * permanent actually reached exile**; declining the choice sacrifices the champion instead and fires
 * nothing. Drives "When a [quality] is championed with this creature" payoffs
 * ([com.wingedsheep.sdk.scripting.EventPattern.ChampionedEvent], i.e. Mistbind Clique).
 *
 * Distinct from the [ZoneChangeEvent] the same exile also emits for generic "whenever a permanent is
 * exiled" watchers: this marks that the exile came from a *resolving champion ability* specifically,
 * which is what CR 702.72c defines "championed" to mean. A permanent exiled by any other effect —
 * including another linked-exile ability on the same source — is not championed.
 *
 * @property championId The permanent that did the championing (the trigger's subject; selected by
 *   the watching ability's `TriggerBinding` — SELF for "championed with this creature"). This is the
 *   champion ability's source.
 * @property championControllerId The champion's controller at champion time.
 * @property championedId The permanent that was championed — still a live entity, in exile.
 * @property championedName The championed permanent's name (for display / logging).
 * @property sourceName The champion's name (for display / logging).
 */
@Serializable
@SerialName("ChampionedEvent")
data class ChampionedEvent(
    val championId: EntityId,
    val championControllerId: EntityId,
    val championedId: EntityId,
    val championedName: String,
    val sourceName: String
) : GameEvent

// =============================================================================
// Class Level Events
// =============================================================================

/**
 * A Class enchantment gained a new level.
 * Used to fire "When this Class becomes level N" triggers.
 */
@Serializable
@SerialName("ClassLevelChangedEvent")
data class ClassLevelChangedEvent(
    val entityId: EntityId,
    val newLevel: Int,
    val controllerId: EntityId
) : GameEvent

// =============================================================================
// Decision Events
// =============================================================================

/**
 * The engine paused and is awaiting a decision.
 */
@Serializable
@SerialName("DecisionRequestedEvent")
data class DecisionRequestedEvent(
    val decisionId: String,
    val playerId: EntityId,
    val decisionType: String,
    val prompt: String
) : GameEvent

/**
 * A player submitted a decision response.
 */
@Serializable
@SerialName("DecisionSubmittedEvent")
data class DecisionSubmittedEvent(
    val decisionId: String,
    val playerId: EntityId,
    /** Human-readable description of what was decided, for the game log */
    val description: String? = null,
    /**
     * The name of a private decision source ([DecisionContext.sourceIsPrivate]), which only the
     * deciding player's log line prefixes; every other seat reads [description] alone.
     */
    val privateSourceName: String? = null,
) : GameEvent

// =============================================================================
// Game State Events
// =============================================================================

/**
 * The game ended.
 */
@Serializable
@SerialName("GameEndedEvent")
data class GameEndedEvent(
    val winnerId: EntityId?,
    val reason: GameEndReason
) : GameEvent

@Serializable
enum class GameEndReason {
    LIFE_ZERO,
    DECK_EMPTY,
    POISON_COUNTERS,
    CONCESSION,
    ALTERNATIVE_WIN,
    CARD_EFFECT,
    DRAW,
    /** Commander format: 21+ combat damage from a single commander (CR 903.10a). */
    COMMANDER_DAMAGE,
    /** Two-Headed Giant: a player lost with their team (CR 810.8a). */
    TEAM_DEFEATED,
    /** Rule 104.4b — SBAs never stabilized, treated as an unbreakable infinite loop. */
    INFINITE_LOOP,
    UNKNOWN
}

/**
 * A player lost the game.
 */
@Serializable
@SerialName("PlayerLostEvent")
data class PlayerLostEvent(
    val playerId: EntityId,
    val reason: GameEndReason,
    val message: String? = null,
    /**
     * What each delayed trigger with a `PlayerLostGameEvent.capture` remembers of this player's
     * permanents, by the trigger's id: taken before CR 800.4a removes them or ends the effects that
     * gave this player control of them.
     */
    val captured: Map<String, List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>> = emptyMap()
) : GameEvent {
    /** This event with [captured] read off [state], the game as the player loses. */
    fun capturePermanents(
        state: com.wingedsheep.engine.state.GameState,
        predicateEvaluator: com.wingedsheep.engine.handlers.PredicateEvaluator,
    ): PlayerLostEvent {
        val captured = state.delayedTriggers.mapNotNull { delayed ->
            val filter = (delayed.trigger?.event as? com.wingedsheep.sdk.scripting.EventPattern.PlayerLostGameEvent)
                ?.capture ?: return@mapNotNull null
            if (delayed.watchedEntityId != null && delayed.watchedEntityId != playerId) return@mapNotNull null
            val projected = state.projectedState
            val context = com.wingedsheep.engine.handlers.PredicateContext(
                controllerId = delayed.controllerId, sourceId = delayed.sourceId
            )
            delayed.id to state.getBattlefield()
                .filter { projected.getController(it) == playerId && predicateEvaluator.matches(state, projected, it, filter, context) }
                .mapNotNull { com.wingedsheep.engine.state.components.identity.captureCopiableSnapshot(state, it) }
        }
        return if (captured.isEmpty()) this else copy(captured = captured.toMap())
    }
}

/**
 * A player left the game and their "leaving the game" processing (CR 800.4a–c) was
 * applied: all objects they owned left the game, their stack objects were removed, and
 * control effects involving them ended. In a multiplayer pod the game continues for the
 * remaining players. [removedObjectCount] is informational (for logs / animation).
 */
@Serializable
@SerialName("PlayerLeftGameEvent")
data class PlayerLeftGameEvent(
    val playerId: EntityId,
    val reason: GameEndReason,
    val removedObjectCount: Int
) : GameEvent

// =============================================================================
// Creature Events
// =============================================================================

/**
 * A creature was destroyed.
 */
@Serializable
@SerialName("CreatureDestroyedEvent")
data class CreatureDestroyedEvent(
    val entityId: EntityId,
    val name: String,
    val reason: String,
    val controllerId: EntityId? = null
) : GameEvent

// =============================================================================
// Mana Events
// =============================================================================

/**
 * Mana was added to a player's pool.
 */
@Serializable
@SerialName("ManaAddedEvent")
data class ManaAddedEvent(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?,
    val white: Int = 0,
    val blue: Int = 0,
    val black: Int = 0,
    val red: Int = 0,
    val green: Int = 0,
    val colorless: Int = 0
) : GameEvent {
    val total: Int get() = white + blue + black + red + green + colorless
}

/**
 * Mana was spent from a player's pool.
 */
@Serializable
@SerialName("ManaSpentEvent")
data class ManaSpentEvent(
    val playerId: EntityId,
    val reason: String,
    val white: Int = 0,
    val blue: Int = 0,
    val black: Int = 0,
    val red: Int = 0,
    val green: Int = 0,
    val colorless: Int = 0
) : GameEvent {
    val total: Int get() = white + blue + black + red + green + colorless
}

// =============================================================================
// Information Events
// =============================================================================

/**
 * A player looked at another player's hand.
 * The cards in the hand are now revealed to the viewing player.
 */
@Serializable
@SerialName("HandLookedAtEvent")
data class HandLookedAtEvent(
    val viewingPlayerId: EntityId,
    val targetPlayerId: EntityId,
    val cardIds: List<EntityId>,
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val identityViewers: Set<EntityId> = emptySet(),
) : GameEvent

/**
 * A player revealed their hand to all players.
 * Unlike HandLookedAtEvent, this reveals cards publicly to everyone.
 */
@Serializable
@SerialName("HandRevealedEvent")
data class HandRevealedEvent(
    val revealingPlayerId: EntityId,
    val cardIds: List<EntityId>
) : GameEvent

/**
 * A player revealed specific cards to all players.
 * Used for tutor effects that require revealing the chosen card.
 */
@Serializable
@SerialName("CardsRevealedEvent")
data class CardsRevealedEvent(
    val revealingPlayerId: EntityId,
    val cardIds: List<EntityId>,
    val cardNames: List<String>,
    val imageUris: List<String?> = emptyList(),
    val source: String? = null,
    /**
     * Owner of each revealed card, parallel to [cardIds]. Populated when one reveal spans
     * cards from more than one player (e.g. Psychic Battle: each player reveals their top card)
     * so the UI can attribute each card to its revealer, or when a player's effect reveals cards
     * they don't own (a clash reveals the chosen opponent's top card; Ignite Memories makes its
     * target reveal). [revealingPlayerId] stays the player whose effect it is. Empty when every card is the
     * revealer's own.
     */
    val cardOwnerIds: List<EntityId> = emptyList(),
    /** If false, the revealing player does not see the reveal overlay (e.g., behold from hand) */
    val revealToSelf: Boolean = true,
    /**
     * Optional zone transition context. When the reveal represents a card moving
     * between zones (e.g., graveyard → hand via Morcant's Loyalist), the UI can
     * use these to render an explanatory message like
     * "Returned from graveyard to hand — <source>" instead of the generic "Revealed".
     */
    val fromZone: com.wingedsheep.sdk.core.Zone? = null,
    val toZone: com.wingedsheep.sdk.core.Zone? = null,
    /**
     * The card stays revealed in its owner's hand for a stated duration ("plays with that card
     * revealed", forecast's CR 702.57b), held by
     * [com.wingedsheep.engine.mechanics.HandObjectRestrictions]. The table sees it for exactly that
     * long, so this reveal adds no lasting hand knowledge of its own.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val heldRevealed: Boolean = false,
    /**
     * Set when a library was gone through card by card until something turned up (cascade, discover,
     * "reveal cards until you reveal a …"): the cards it was looking for, empty if there were none.
     * [cardIds] is then in the order they came. Null for cards revealed all at once.
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val soughtIds: List<EntityId>? = null
) : GameEvent

/**
 * A player looked at cards (from library, etc.).
 * Used for "look at the top N cards" effects.
 */
@Serializable
@SerialName("LookedAtCardsEvent")
data class LookedAtCardsEvent(
    val playerId: EntityId,
    val cardIds: List<EntityId>,
    val source: String? = null
) : GameEvent

/**
 * A player reordered cards on top of their library.
 * Used for effects like Omen ("put them back in any order").
 */
@Serializable
@SerialName("LibraryReorderedEvent")
data class LibraryReorderedEvent(
    val playerId: EntityId,
    val cardCount: Int,
    val source: String? = null
) : GameEvent

// =============================================================================
// Morph Events
// =============================================================================

/**
 * A face-down creature was turned face up.
 */
@Serializable
@SerialName("TurnFaceUpEvent")
data class TurnFaceUpEvent(
    val entityId: EntityId,
    val cardName: String,
    val controllerId: EntityId,
    val xValue: Int? = null
) : GameEvent

/**
 * A mutating creature spell merged with [permanentId] (CR 702.140c–d) — "whenever this creature
 * mutates". [mutatingCardId] is the spell's card, now a component of the permanent; [onTop] is
 * whether it went over the creature (true) or under it.
 */
@Serializable
@SerialName("MutatedEvent")
data class MutatedEvent(
    val permanentId: EntityId,
    val mutatingCardId: EntityId,
    val controllerId: EntityId,
    val mutatingCardName: String,
    /** The creature's name as it was before the merge. */
    val targetName: String,
    val onTop: Boolean,
) : GameEvent

/**
 * A creature was turned face down (e.g., by Backslide).
 */
@Serializable
@SerialName("TurnedFaceDownEvent")
data class TurnedFaceDownEvent(
    val entityId: EntityId,
    val controllerId: EntityId
) : GameEvent

/**
 * A double-faced permanent transformed (CR 701.27).
 *
 * [intoBackFace] is true when the permanent transformed from its front face to its back face,
 * and false when it transformed from its back face to its front face.
 * [newFaceName] is the name of the face that is now up after transform.
 */
@Serializable
@SerialName("TransformedEvent")
data class TransformedEvent(
    val entityId: EntityId,
    val intoBackFace: Boolean,
    val newFaceName: String,
    val controllerId: EntityId
) : GameEvent

/**
 * A flip-card permanent flipped (CR 710) — it now has its flip half's characteristics, [newName].
 * Not a [TransformedEvent]: flipping is a different action, so "whenever this transforms" never
 * sees it.
 */
@Serializable
@SerialName("FlippedEvent")
data class FlippedEvent(
    val entityId: EntityId,
    val newName: String,
    val controllerId: EntityId
) : GameEvent

// =============================================================================
// Control Events
// =============================================================================

/**
 * Control of a permanent changed — or of a spell on the stack (Invert Polarity), in which case
 * [permanentId] names the spell and permanent-only control triggers ignore it.
 */
@Serializable
@SerialName("ControlChangedEvent")
data class ControlChangedEvent(
    val permanentId: EntityId,
    val permanentName: String,
    val oldControllerId: EntityId,
    val newControllerId: EntityId
) : GameEvent

/**
 * A card's owner changed — something only the ante cards can do (CR 407.3): Darkpact's "You own
 * target card in the ante", Bronze Tablet's swap. The card stays where it is; [zone] is where it
 * sat when it changed hands.
 */
@Serializable
@SerialName("OwnershipChangedEvent")
data class OwnershipChangedEvent(
    val cardId: EntityId,
    val cardName: String,
    val zone: Zone,
    val oldOwnerId: EntityId,
    val newOwnerId: EntityId
) : GameEvent

// =============================================================================
// Targeting Events
// =============================================================================

/**
 * A permanent, spell, or player became the target of a spell or ability.
 * [firstTimeByThisController] indicates whether this is the first time this turn
 * the target was targeted by a spell/ability controlled by [controllerId].
 * Used for Valiant triggers ("… you control for the first time each turn").
 * [firstTimeThisTurn] is its controller-blind sibling: whether this is the first time this turn
 * the target was targeted by *any* spell or ability ("becomes the target of a spell or ability for
 * the first time each turn" — Angelic Cub).
 * [targetIsSpell] is true when the targeted object is a spell on the stack rather
 * than a permanent on the battlefield (Rule 601.2c). Lets triggers that fire on a
 * "creature spell you control" being targeted (e.g. Surrak, Elusive Hunter) match,
 * while battlefield-only triggers (ward) never see spell targets because they are
 * generated only from permanents.
 * [targetIsPlayer] is its player counterpart — true when the chosen target is a player
 * (Loki, God of Mischief: "a player or permanent becomes the target"). Like spell targets,
 * player targets are opt-in on the trigger side (`EventPattern.BecomesTargetEvent
 * .playerTargets`), so the permanent-only wordings already in the card pool don't
 * start firing on them.
 */
@Serializable
@SerialName("BecomesTargetEvent")
data class BecomesTargetEvent(
    val targetEntityId: EntityId,
    val targetName: String,
    val sourceEntityId: EntityId,
    val controllerId: EntityId,
    val firstTimeByThisController: Boolean = true,
    val firstTimeThisTurn: Boolean = true,
    val targetIsSpell: Boolean = false,
    /** True when the targeting source is a spell on the stack (vs. an activated/triggered ability). */
    val sourceIsSpell: Boolean = false,
    val targetIsPlayer: Boolean = false,
    /**
     * The conditional self-granted becomes-target abilities each permanent had as the target was
     * chosen, which for a spell or activated ability is before its costs are paid (CR 601.2c, 601.2h).
     * Null when nothing has frozen them, and they are read live
     * ([com.wingedsheep.engine.event.ConditionalSelfGrants]).
     */
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val selfGrantsAtEvent: Map<EntityId, List<com.wingedsheep.sdk.scripting.AbilityId>>? = null,
) : GameEvent

// =============================================================================
// Cycling Events
// =============================================================================

/**
 * A player cycled a card.
 *
 * @property xValue The value announced for `{X}` in the cycling cost, for cards with an X cycling
 *   cost (Webstrike Elite's "Cycling {X}{G}{G}"). A "when you cycle this card" trigger reads it as
 *   `DynamicAmount.XValue` via `TriggerContext.xValue`, so "destroy … with mana value X" and
 *   "create X tokens" resolve against the X that was actually paid. Null for ordinary cycling.
 * @property firstThisTurn true when this is [playerId]'s first cycle this turn — read before
 *   the cycle marks `CycledThisTurnComponent`; backs `CycleEvent.firstTimeEachTurn`.
 */
@Serializable
@SerialName("CardCycledEvent")
data class CardCycledEvent(
    val playerId: EntityId,
    val cardId: EntityId,
    val cardName: String,
    val xValue: Int? = null,
    val firstThisTurn: Boolean = true
) : GameEvent

/**
 * A creature was tapped as a contributor to a Crew or Saddle activation cost.
 *
 * One event is emitted per contributing creature. [permanentId] is the Vehicle or Mount that the
 * creature crewed or saddled and becomes the triggering entity for the resolving payoff.
 * [power] is what the creature counted for towards the cost, which an ability can make more or less
 * than its actual power.
 */
@Serializable
@SerialName("CrewOrSaddleContributionEvent")
data class CrewOrSaddleContributionEvent(
    val contributorId: EntityId,
    val permanentId: EntityId,
    val controllerId: EntityId,
    val kind: CrewOrSaddleKind,
    val power: Int = 0
) : GameEvent

@Serializable
enum class CrewOrSaddleKind { CREW, SADDLE }

/**
 * A creature was tapped to pay for a station ability (CR 702.184a). Nothing triggers on it; it tells
 * the players which creature stationed [permanentId], which the tap and the activation apart don't.
 * [power] is the number of charge counters it is worth right now — the ability reads it again as it
 * resolves.
 */
@Serializable
@SerialName("CreatureStationedEvent")
data class CreatureStationedEvent(
    val creatureId: EntityId,
    val permanentId: EntityId,
    val controllerId: EntityId,
    val power: Int
) : GameEvent

// =============================================================================
// Plot Events
// =============================================================================

/**
 * A player plotted a card (Outlaws of Thunder Junction).
 *
 * Fires when the plot special action resolves — the plot cost was paid and the
 * card was exiled face-up from hand. The card is now marked plotted and may be
 * cast from exile on a later turn without paying its mana cost.
 */
@Serializable
@SerialName("CardPlottedEvent")
data class CardPlottedEvent(
    val playerId: EntityId,
    val cardId: EntityId,
    val cardName: String
) : GameEvent

// =============================================================================
// Madness Events
// =============================================================================

/**
 * A card with madness (CR 702.35) was discarded into exile instead of into its owner's graveyard.
 *
 * Fires from the discard path immediately after the redirected move, alongside the ordinary
 * [CardsDiscardedEvent] and [ZoneChangeEvent] — the card really was discarded, so discard payoffs
 * still see it. This event is what the trigger detector turns into the CR 702.35a triggered
 * ability ("when this card is exiled this way, its owner may cast it for its madness cost"), which
 * is why it carries the owner rather than whoever caused the discard.
 */
@Serializable
@SerialName("CardExiledWithMadnessEvent")
data class CardExiledWithMadnessEvent(
    val ownerId: EntityId,
    val cardId: EntityId,
    val cardName: String
) : GameEvent

// =============================================================================
// Miracle Events
// =============================================================================

/**
 * A player chose to reveal a card with miracle (CR 702.94a) as they drew it as their first card of
 * the turn.
 *
 * Emitted alongside the [CardsRevealedEvent] that shows the card to the table. This event is what
 * the trigger detector turns into the miracle triggered ability ("when you reveal this card this
 * way, you may cast it by paying [cost] rather than its mana cost"). [cost] is the miracle cost the
 * card had as it was revealed (printed, or granted in hand) and only labels the trigger.
 */
@Serializable
@SerialName("CardRevealedForMiracleEvent")
data class CardRevealedForMiracleEvent(
    val playerId: EntityId,
    val cardId: EntityId,
    val cardName: String,
    val cost: com.wingedsheep.sdk.core.ManaCost
) : GameEvent

// =============================================================================
// Gift Events
// =============================================================================

/**
 * A player gave a gift (Bloomburrow gift mechanic).
 * Emitted when a gift mode is chosen and the gift effect resolves.
 *
 * @property controllerId The player who gave the gift
 * @property sourceId The card/spell that provided the gift
 * @property sourceName The name of the source card
 */
@Serializable
data class GiftGivenEvent(
    val controllerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String?
) : GameEvent

// =============================================================================
// Sticker Events
// =============================================================================

/**
 * A player put a sticker on something they own (CR 123).
 *
 * @property recipient The object it was put on
 * @property text The sticker's own text, public like everything printed on it
 * @property onCreature Whether the recipient was a creature at that moment
 */
@Serializable
@SerialName("StickerPlacedEvent")
data class StickerPlacedEvent(
    val playerId: EntityId,
    val recipient: EntityId,
    val kind: com.wingedsheep.sdk.model.StickerKind,
    val text: String,
    val onCreature: Boolean,
) : GameEvent

// =============================================================================
// Coin Flip Events
// =============================================================================

/**
 * A player flipped a coin.
 *
 * One event per coin that was actually flipped. Under a
 * [com.wingedsheep.sdk.scripting.FlipAdditionalCoins] replacement (Krark's Thumb) a single coin the
 * game asked for becomes several real flips, all of which are reported — only one of them decides
 * the outcome and the rest carry [ignored].
 *
 * @property playerId The player who flipped the coin
 * @property heads Whether the coin came up heads. A called flip that was won counts as heads.
 * @property sourceId The entity that caused the coin flip
 * @property sourceName The name of the card/ability that caused the coin flip
 * @property ignored True when this coin was flipped but then discarded by a "flip N coins and
 *   ignore all but one" replacement, so its result had no effect. The flip still happened — it is
 *   reported so the log and the animation show what was really flipped — but nothing reads its
 *   result.
 * @property hasWinner False for a flip that cares only about heads or tails, which nobody wins or
 *   loses (CR 705.2): both [won] and [lost] are then false.
 */
@Serializable
@SerialName("CoinFlipEvent")
data class CoinFlipEvent(
    val playerId: EntityId,
    val heads: Boolean,
    val sourceId: EntityId,
    val sourceName: String,
    val ignored: Boolean = false,
    val hasWinner: Boolean = true
) : GameEvent {
    val won: Boolean get() = hasWinner && heads
    val lost: Boolean get() = hasWinner && !heads
}

/**
 * A card was flipped onto the battlefield (Chaos Orb) and came to rest at [landing] on [table].
 * Carries the whole table so every client can replay the flip as it happened, not as the
 * battlefield looks after the destruction it caused.
 *
 * @property touched Every permanent the landed card overlaps, eligible or not
 * @property affected The touched permanents the flip counts — empty when it didn't turn over
 */
@Serializable
@SerialName("CardFlippedOntoBattlefieldEvent")
data class CardFlippedOntoBattlefieldEvent(
    val playerId: EntityId,
    val sourceId: EntityId?,
    val sourceName: String,
    val sourceImageUri: String?,
    val table: com.wingedsheep.engine.mechanics.dexterity.FlipTable,
    val landing: com.wingedsheep.engine.mechanics.dexterity.FlipLanding,
    val touched: List<EntityId>,
    val affected: List<EntityId>,
) : GameEvent

/**
 * Emitted when a player has been scheduled to control another player's next turn
 * (Mindslaver-style hijack). PR 1 ships this as informational only — the full
 * input/visibility routing arrives in a follow-up PR.
 */
@Serializable
@SerialName("TurnHijackedEvent")
data class TurnHijackedEvent(
    val controllerId: EntityId,
    val hijackedPlayerId: EntityId,
    val sourceId: EntityId,
    val sourceName: String
) : GameEvent

// =============================================================================
// Room Events (DSK)
// =============================================================================

/**
 * A player fully unlocked a Room (Duskmourn mechanic).
 * Emitted when both doors of a Room permanent have been unlocked.
 * Used to trigger Eerie abilities.
 */
@Serializable
@SerialName("RoomFullyUnlockedEvent")
data class RoomFullyUnlockedEvent(
    val roomId: EntityId,
    val roomName: String,
    val controllerId: EntityId
) : GameEvent

/**
 * A door of a Room was given the "unlocked" designation (CR 709.5h). Fires both for the
 * cast face's ETB unlock and for the unlock special action; either way, the Room's
 * face-scoped "When you unlock this door" abilities see this event.
 */
@Serializable
@SerialName("DoorUnlockedEvent")
data class DoorUnlockedEvent(
    val roomId: EntityId,
    val roomName: String,
    val faceId: com.wingedsheep.engine.state.components.identity.RoomFaceId,
    val faceName: String,
    val controllerId: EntityId,
    /**
     * True when this unlock transition completes the Room (the second door becoming
     * unlocked while the other is already unlocked). The handler also emits a separate
     * [RoomFullyUnlockedEvent] in this case for Eerie matching.
     */
    val becameFullyUnlocked: Boolean
) : GameEvent

/**
 * A door of a Room lost its "unlocked" designation — it was locked (CR 709.5g). The twin of
 * [DoorUnlockedEvent], emitted by the resolution-time "lock a door" effect (`LockDoorEffect`, e.g.
 * Keys to the House). Locking is not a trigger source in the rules and can never fully unlock a
 * Room, so unlike unlocking there is no companion event — this is purely informational (game log /
 * animation). The locked half's name, mana cost, and rules text turn off via projection.
 */
@Serializable
@SerialName("DoorLockedEvent")
data class DoorLockedEvent(
    val roomId: EntityId,
    val roomName: String,
    val faceId: com.wingedsheep.engine.state.components.identity.RoomFaceId,
    val faceName: String,
    val controllerId: EntityId
) : GameEvent

/** A resolving effect added, removed or converted unspent mana without paying a cost. */
@Serializable
@SerialName("ManaPoolChangedEvent")
data class ManaPoolChangedEvent(val playerId: EntityId) : GameEvent

/** A text-changing effect attached a word replacement to a spell or permanent. */
@Serializable
@SerialName("TextChangedEvent")
data class TextChangedEvent(val targetId: EntityId, val fromWord: String, val toWord: String) : GameEvent

/** Two permanents exchanged text boxes (CR 612.5) — each now has the other's rules text. */
@Serializable
@SerialName("TextBoxesExchangedEvent")
data class TextBoxesExchangedEvent(val firstId: EntityId, val secondId: EntityId) : GameEvent

@Serializable
@SerialName("PlayerActionPermissionsChangedEvent")
data class PlayerActionPermissionsChangedEvent(val playerId: EntityId) : GameEvent

@Serializable
@SerialName("PlayerActionTakenEvent")
data class PlayerActionTakenEvent(val playerId: EntityId, val description: String, val randomChoice: Boolean = false) : GameEvent

/** The rule used to declare blockers changed. */
@Serializable
@SerialName("BlockerDeclarationPolicyChangedEvent")
data object BlockerDeclarationPolicyChangedEvent : GameEvent

/** A duration-bounded static ability was installed; legal actions may have changed. */
@Serializable
@SerialName("StaticAbilityGrantedEvent")
data class StaticAbilityGrantedEvent(val entityId: EntityId) : GameEvent

/** A copy effect replaced an existing permanent's copiable characteristics. */
@Serializable
@SerialName("CopiableCharacteristicsChangedEvent")
data class CopiableCharacteristicsChangedEvent(val entityId: EntityId) : GameEvent

@Serializable
@SerialName("SpellXChangedEvent")
data class SpellXChangedEvent(val spellId: EntityId, val xValue: Int) : GameEvent

/** A copy exception added intrinsic triggered rules text to an existing permanent. */
@Serializable
@SerialName("CopiableTriggeredAbilityAddedEvent")
data class CopiableTriggeredAbilityAddedEvent(val entityId: EntityId) : GameEvent

/** New pairings, with the two creature-level transitions kept distinct from new edges. */
interface BlockingRelationshipsEvent {
    val blockers: Map<EntityId, List<EntityId>>
    val blockerNames: Map<EntityId, String>
    val attackerNames: Map<EntityId, String>
    val newBlockers: Set<EntityId>
    val newlyBlockedAttackers: Set<EntityId>
    val previousBlockedCounts: Map<EntityId, Int>
    val blockedCounts: Map<EntityId, Int>
    /**
     * Blockers in [blockers] that were put onto the battlefield blocking (CR 509.4): they are
     * blocking but never "blocked", so blocker-side triggers skip them (CR 509.3a-b) while the
     * attacker's becomes-blocked triggers still see the pair (CR 509.3c-d). Never in [newBlockers].
     */
    val enteredBlockers: Set<EntityId> get() = emptySet()
}

@Serializable
@SerialName("BlocksCreatedEvent")
data class BlocksCreatedEvent(
    override val blockers: Map<EntityId, List<EntityId>>,
    override val newBlockers: Set<EntityId>,
    override val newlyBlockedAttackers: Set<EntityId>,
    override val previousBlockedCounts: Map<EntityId, Int>,
    override val blockedCounts: Map<EntityId, Int>,
    override val blockerNames: Map<EntityId, String> = emptyMap(),
    override val attackerNames: Map<EntityId, String> = emptyMap(),
    override val enteredBlockers: Set<EntityId> = emptySet(),
) : GameEvent, BlockingRelationshipsEvent

/** Combat removal changes live relationships without undoing previously triggered abilities. */
@Serializable
@SerialName("RemovedFromCombatEvent")
data class RemovedFromCombatEvent(val entityId: EntityId) : GameEvent

/** The live attack assignment changed independently of the declaration. */
@Serializable
@SerialName("AttackDefenderChangedEvent")
data class AttackDefenderChangedEvent(val attackerId: EntityId, val defenderId: EntityId) : GameEvent

/** Internal notification; the shield itself is exposed through state projection. */
@Serializable
@SerialName("DamagePreventionShieldCreatedEvent")
data class DamagePreventionShieldCreatedEvent(val entityId: EntityId, val shieldId: EntityId) : GameEvent

/** Public battlefield identities appended to a source visit's history. Internal bookkeeping signal. */
@Serializable
@SerialName("SourceObjectsRecordedEvent")
data class SourceObjectsRecordedEvent(
    val sourceId: EntityId,
    val key: String,
    val objectIds: List<EntityId>,
) : GameEvent


/** Internal authority lifecycle. Client routing is derived from actorFor; never exposes the captured card. */
@Serializable
@SerialName("ResolutionControlEvent")
data class ResolutionControlEvent(
    val control: com.wingedsheep.engine.state.ResolutionControl,
    val stage: Stage,
) : GameEvent {
    @Serializable
    enum class Stage { GRANTED, STARTED, ENDED }
}

/** One enlist attack cost was paid by tapping [enlistedId]. */
@Serializable
@SerialName("EnlistedEvent")
data class EnlistedEvent(
    val attackerId: EntityId,
    val attackerName: String,
    val enlistedId: EntityId,
    val enlistedName: String,
    val controllerId: EntityId,
) : GameEvent

/** The optional attack payment was declined; declaration taps and their queued triggers were rolled back. */
@Serializable
@SerialName("AttackDeclarationCancelledEvent")
data class AttackDeclarationCancelledEvent(val playerId: EntityId) : GameEvent

/**
 * One final numerical die roll. Results are public; the immutable RNG advances once per die.
 * [ignored] marks a roll a [com.wingedsheep.sdk.scripting.RollAdditionalDice] replacement
 * discarded: it is reported so the log shows it, but it never happened (CR 706.6) and triggers
 * nothing. [result] is the die's result after the instruction's modifier ("subtract the number
 * of cards in your hand"), which every observer reads; [natural] is the face that came up (CR 706.2).
 */
@Serializable
@SerialName("DieRolledEvent")
data class DieRolledEvent(
    val playerId: EntityId,
    val sides: Int,
    val result: Int,
    val sourceId: EntityId? = null,
    val sourceName: String = "Ability",
    val ignored: Boolean = false,
    val natural: Int = result,
    val ordinalThisTurn: Int = 0,
    val visitedAttractions: List<EntityId>? = null,
) : GameEvent

/**
 * One roll instruction finished for [playerId]: every die it rolled for them, emitted once after
 * that player's [DieRolledEvent]s. The "whenever you roll one or more dice" trigger observes this,
 * so it fires once per instruction however many dice were rolled. Not animated — the per-die
 * events already are.
 */
@Serializable
@SerialName("DiceRolledEvent")
data class DiceRolledEvent(
    val playerId: EntityId,
    val sides: Int,
    val results: List<Int>,
    val sourceId: EntityId? = null,
) : GameEvent

/** A partial team block choice was saved, or an illegal combined choice restarted. */
@Serializable
@SerialName("TeamBlockerChoiceEvent")
data class TeamBlockerChoiceEvent(val playerId: EntityId, val description: String) : GameEvent

/** Priority and subsequent turns follow the new order immediately. */
@Serializable
@SerialName("TurnOrderReversedEvent")
data class TurnOrderReversedEvent(val newOrder: List<EntityId>) : GameEvent
