package com.wingedsheep.engine.state.components.stack

import com.wingedsheep.engine.state.components.identity.hasHiddenText
import com.wingedsheep.engine.state.components.identity.triggersWithNotes
import com.wingedsheep.engine.state.components.battlefield.chosenColors
import com.wingedsheep.engine.state.components.identity.TextChanges
import com.wingedsheep.engine.state.components.identity.TextReplacementComponent
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachmentsComponent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.PhasedOutComponent
import com.wingedsheep.engine.state.components.combat.AttackingComponent
import com.wingedsheep.engine.state.components.combat.BlockedComponent
import com.wingedsheep.engine.state.components.combat.BlockingComponent
import com.wingedsheep.engine.state.components.battlefield.DamageSourceLki
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.TokenComponent
import com.wingedsheep.engine.state.components.identity.copiableCardComponent
import com.wingedsheep.engine.state.components.identity.copiableDoubleFacedComponent
import com.wingedsheep.engine.state.components.identity.copiableNumericKeywords
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.model.CharacteristicValue
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.Serializable

/**
 * Read-only view of a permanent's characteristics. Implemented by both the *live* projected
 * board ([LiveEntityView], a thin [ProjectedState] adapter) and a *frozen* [EntitySnapshot].
 *
 * This is the single abstraction over "read this permanent's property" that lets last-known
 * information (CR 113.7a / 603.10 / 608.2h) resolve uniformly: a read site asks for an
 * [EntityView] for an entity — live if it is still on the battlefield, otherwise its captured
 * snapshot — and reads the same accessors regardless of whether the permanent is still in play.
 */
interface EntityView {
    val entityId: EntityId
    val power: Int?
    val toughness: Int?
    val controllerId: EntityId?

    /** Count of each counter kind the entity carries. */
    val counters: Map<CounterType, Int>
    val keywords: Set<String>
    val subtypes: Set<String>
    val supertypes: Set<String>
    val lostAllAbilities: Boolean

    val plusOnePlusOneCounters: Int get() = counters[CounterType.PLUS_ONE_PLUS_ONE] ?: 0
    val minusOneMinusOneCounters: Int get() = counters[CounterType.MINUS_ONE_MINUS_ONE] ?: 0
    val totalCounters: Int get() = counters.values.sum()
}

/**
 * Live, projection-backed [EntityView]. Reads flow straight through to [GameState.projectedState]
 * (and the entity's [CountersComponent] for counters, which projection does not surface), so the
 * values are always current. Used as the "still on the battlefield" arm of last-known resolution.
 */
class LiveEntityView(
    private val state: GameState,
    override val entityId: EntityId,
) : EntityView {
    private val projected: ProjectedState get() = state.projectedState
    override val power: Int? get() = projected.getPower(entityId)
    override val toughness: Int? get() = projected.getToughness(entityId)
    override val controllerId: EntityId? get() = projected.getController(entityId)
    override val counters: Map<CounterType, Int> get() = countersOf(state, entityId)
    override val keywords: Set<String> get() = projected.getKeywords(entityId)
    override val subtypes: Set<String> get() = projected.getSubtypes(entityId)
    override val supertypes: Set<String> get() = projected.getSupertypes(entityId)
    override val lostAllAbilities: Boolean get() = projected.hasLostAllAbilities(entityId)
}

/**
 * Frozen projected characteristics of a permanent captured at a specific moment — typically just
 * before it leaves the battlefield (CR 113.7a / 603.10 / 608.2h, "as it last existed on the
 * battlefield"). The single last-known-information value type for the whole engine. It backs:
 *
 * - **cost-time references** — sacrificed / tapped / chosen permanents and a self-sacrificing
 *   source (CR 113.7a), so "deals damage equal to its power" reads the pre-cost power; and
 * - **death / leaves-the-battlefield triggers** — carried as a single value on
 *   [com.wingedsheep.engine.core.ZoneChangeEvent.lastKnown] and threaded into trigger resolution,
 *   replacing what used to be ~16 parallel `lastKnown*` scalar fields.
 *
 * The first six parameters preserve the order of the former `PermanentSnapshot` so positional
 * construction at existing call sites is unaffected; the remaining fields (defaulted) carry the
 * death/leave last-known information that previously lived as loose scalars on the event.
 */
@Serializable
data class EntitySnapshot(
    override val entityId: EntityId,
    override val power: Int? = null,
    override val toughness: Int? = null,
    override val subtypes: Set<String> = emptySet(),
    /** Projected supertypes at capture time (e.g. "LEGENDARY", "BASIC", "SNOW", "WORLD"). */
    override val supertypes: Set<String> = emptySet(),
    /**
     * Controller frozen at capture time, NOT at the eventual zone-leave. If control shifts after the
     * snapshot is taken (e.g. Threaten resolves while the ability is on the stack) and the permanent
     * then leaves, this reports the older controller — acceptable for current callers; revisit if a
     * card needs control-at-zone-leave fidelity.
     */
    override val controllerId: EntityId? = null,
    /** Owner captured independently of control, retained after a token ceases to exist. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val ownerId: EntityId? = null,
    override val counters: Map<CounterType, Int> = emptyMap(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val stickers: List<com.wingedsheep.engine.state.components.identity.PlacedSticker> = emptyList(),
    override val keywords: Set<String> = emptySet(),
    override val lostAllAbilities: Boolean = false,
    /**
     * The layer-6 timestamp of the latest effect behind [lostAllAbilities], so a look-back keeps the
     * abilities the permanent gained after it (CR 603.10a, 613.7). Read [abilitiesStrippedAt].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lostAllAbilitiesTimestamp: Long? = null,
    /** Identity of this battlefield visit, retained after the entity changes zones. */
    val battlefieldEntryTimestamp: Long? = null,
    // --- battlefield-exit-only fields (no meaning for a live permanent) ---
    /** Projected type line at capture, so leaves-battlefield triggers see continuous-effect-granted types. */
    val typeLine: TypeLine? = null,
    /** Card definition id, so dies/leaves triggers resolve for tokens after 704.5d cleanup. */
    val cardDefinitionId: String? = null,
    /**
     * Copiable values (CR 707.2) as the permanent last existed on the battlefield — its copy
     * effects and face-down status applied — so an effect that copies a creature which has since
     * left ("create a token that's a copy of that creature") copies it from last-known
     * information (CR 608.2h). Null outside a battlefield exit.
     */
    val copiableCard: com.wingedsheep.engine.state.components.identity.CardComponent? = null,
    /** Numeric abilities carried outside CardComponent, normalized to the copiable upright face. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val copiableNumericKeywords: List<com.wingedsheep.sdk.scripting.KeywordAbility.Numeric> = emptyList(),
    /** Both copiable faces and the active face, independent of any later visit to the battlefield. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val copiableDoubleFaced: com.wingedsheep.engine.state.components.identity.DoubleFacedComponent? = null,
    /** Effective text at departure, before zone movement ends the object's text changes. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val textChanges: TextReplacementComponent? = null,
    /**
     * The permanent's name at capture time. Frozen because a *cost* has to be describable after the
     * permanent it consumed is gone: the emerge sacrifice (CR 702.119a) is named on the stack card
     * and in the game log, and a sacrificed token leaves no entity to look the name up on once
     * 704.5d cleanup has run.
     */
    val name: String? = null,
    /** The original card name when this permanent entered as a copy (Clever Impersonator). */
    val copyOfOriginalName: String? = null,
    /** For auras/equipment: the entity this was attached to when it left (enchanted-creature dies triggers). */
    val attachedTo: EntityId? = null,
    /** The identity [attachedTo] had then, so a host that left and came back isn't mistaken for it (CR 400.7). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attachedToRef: com.wingedsheep.engine.state.ObjectRef? = null,
    /**
     * The host as it last existed on the battlefield, once it has left too — before this attachment
     * or after it. "Enchanted creature" then still has the keywords, controller and owner it had,
     * even for a token that has ceased to exist (CR 608.2h).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attachedHost: EntitySnapshot? = null,
    /**
     * The zone this permanent went to as it left the battlefield, or null for a snapshot not taken
     * on departure. Whether a departed host *died* is read from here: a token host has ceased to
     * exist (CR 704.5d) before its Aura's "when enchanted creature dies" is checked.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val leftTo: com.wingedsheep.sdk.core.Zone? = null,
    /**
     * True if this permanent had at least one Equipment attached when it left the battlefield. The
     * live attachment links are torn down by the exit cleanup, so leaves/dies triggers asking "was
     * it equipped?" must read last-known information (CR 608.2h). Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEquipped].
     */
    val wasEquipped: Boolean = false,
    /**
     * The Auras/Equipment that were attached to this permanent when it left the battlefield, in
     * attachment order. [wasEquipped]/[wasEnchanted] answer "was it attached to *anything* of this
     * kind"; this field answers "by *what*", which is what an ATTACHED-bound leaves/dies trigger
     * borne by a still-on-the-battlefield Equipment needs to find itself again.
     *
     * The live links are torn down by the exit cleanup (CR 704.5m/n), and when the permanent dies
     * to a state-based action the unattach runs in the *same* SBA pass as the death — so by the
     * time triggers are detected, the attachment index no longer connects the Equipment to its
     * dead host. Freezing the ids here is the last-known information (CR 608.2h) that lets
     * `AttachmentTriggerDetector` still fire "whenever equipped creature dies".
     */
    val attachmentIds: List<EntityId> = emptyList(),
    /**
     * [attachmentIds] with each attachment's controller and subtypes frozen too, so "for each Aura
     * **you controlled** that was attached to it" (Hateful Eidolon) counts the Auras as they were,
     * not as their owners' graveyard cards — the last-known leg of
     * [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.AttachmentCount]. A separate field
     * rather than a replacement because persisted snapshots carry [attachmentIds].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val attachments: List<AttachmentLki> = emptyList(),
    /**
     * True if this permanent had at least one Aura attached when it left the battlefield (CR 303.4).
     * Last-known counterpart to [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsEnchanted];
     * see [wasModified] for the last-known
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsModified].
     */
    val wasEnchanted: Boolean = false,
    /**
     * True if this permanent was modified (CR 700.9) when it left the battlefield: it had a counter,
     * an Equipment, or an Aura controlled by its own controller. Not derivable from [wasEnchanted],
     * which counts an opponent's Aura too. Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsModified].
     */
    val wasModified: Boolean = false,
    /**
     * True if this permanent was cast (it carried `WasCastComponent`) when it left. The marker is
     * stripped on the zone change (CR 400.7), so an "if you cast it" intervening-if rechecked on
     * resolution after its source died (CR 603.4) reads it from here — Retriever Phoenix's ruling.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val wasCast: Boolean = false,
    /** The player who cast it, when [wasCast]; null when it wasn't cast (or the state predates the record). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val castBy: EntityId? = null,
    /** Last-known alternative cost for a triggering permanent that left before resolution. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val castUsing: Keyword? = null,
    /** What was sacrificed to cast it (`WasCastComponent.sacrificed`). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sacrificedToCast: List<EntitySnapshot> = emptyList(),
    /** Whether this permanent was its controller's Ring-bearer at capture. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val wasRingBearer: Boolean = false,
    /**
     * True if this permanent had the monstrous designation (CR 701.37b) when it left. The marker
     * lives on the permanent and is gone after the zone change (CR 400.7), so "if this creature is
     * monstrous" rechecked on resolution after its source left (CR 603.4) reads it from here —
     * Polis Crusher's ruling: once the ability triggers, it resolves even if the creature is gone.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val wasMonstrous: Boolean = false,
    /** The zone it was cast from (hand, graveyard, library, exile) when it left; null if not cast or untracked. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val castFromZone: com.wingedsheep.sdk.core.Zone? = null,
    /**
     * The zone it was put onto the battlefield from without being cast (a reanimation, a blink, a
     * library search) when it left; null if it resolved as a spell or never changed zones. The
     * zone-exit strip removes the marker (CR 400.7), so "if it entered from …" reads it here.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val enteredFromZone: com.wingedsheep.sdk.core.Zone? = null,
    /** Creatures blocking, or blocked by, this one when it left (CR 509; Abu Ja'far). */
    val blockingOrBlockedByIds: List<EntityId> = emptyList(),
    /**
     * True if this permanent was an attacking creature (CR 506.4) at the moment it left the
     * battlefield. Frozen here because the live `AttackingComponent` is torn down by the exit's
     * combat cleanup, so a dies/leaves trigger asking "was it attacking?" has to read last known
     * information (CR 608.2h) — Garna, Bloodfist of Keld ("draw a card if it was attacking").
     * Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttacking].
     */
    val wasAttacking: Boolean = false,
    /** An attack requirement applied to this creature when it was declared as an attacker. */
    val hadToAttack: Boolean = false,
    /** Goad is a designation, so it cannot be recovered from the departed creature's keywords. */
    val wasGoaded: Boolean = false,
    /** Whether it had been turned face up during the turn it was last seen. */
    val wasTurnedFaceUpThisTurn: Boolean = false,
    /**
     * True if this permanent was a blocking creature (CR 509.1g) at capture time — the blocking
     * half of [wasAttacking]. Frozen because damage that kills a blocker moves it (and tears down
     * its `BlockingComponent`) before triggers are detected, so "whenever equipped creature deals
     * damage to a blocking creature" (Kusari-Gama) can only recognise that blocker from last-known
     * information (CR 603.10). Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsBlocking].
     */
    val wasBlocking: Boolean = false,
    val wasAttackingOrBlockingAlone: Boolean = false,
    /** Attacker-side history independent of whether combat has already ended. */
    val wasBlockedThisTurn: Boolean = false,
    /**
     * What this permanent was attacking when it left the battlefield — the player, planeswalker or
     * battle its `AttackingComponent` named. The id half of [wasAttacking], and CR 802.2a is why it
     * has to be frozen: when the creature "is no longer attacking", the defending player its
     * ability refers to is still "the player that creature was attacking before it was removed from
     * combat". Mindstab Thrull sacrifices itself and *then* makes the defending player discard, so
     * by that point the live component the defender is normally read off has been torn down.
     */
    val attackedDefenderId: EntityId? = null,
    /**
     * True if the permanent was tapped at capture time. Frozen because the zone exit drops the live
     * `TappedComponent`, so an intervening "if [this] is untapped" read after the permanent has left
     * the battlefield has to use last-known information (CR 608.2h) — Voodoo Doll destroys itself,
     * then deals damage, under a check answered as it last existed. Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsTapped] / `IsUntapped`.
     */
    val wasTapped: Boolean = false,
    /** True if the leaving entity was a token (CR 704.5d — suppress persist-style return triggers). */
    val wasToken: Boolean = false,
    /**
     * The permanent that created this one ([CreatedByComponent]), frozen as it left. A token is
     * swept out of existence before a leaves-the-battlefield trigger gates (CR 704.5d), so
     * "when **the token** leaves the battlefield" (Dance of Many) can only tell its own token from
     * anyone else's by last-known information. See
     * [com.wingedsheep.engine.state.components.identity.CreatedByComponent].
     */
    val createdBy: EntityId? = null,
    /**
     * True if this permanent carried the suspected designation (CR 701.60a) at capture time.
     *
     * Frozen because the designation is a floating effect keyed on the entity, and a sacrificed
     * permanent's floating effects are torn down with it — so "if the sacrificed creature was
     * suspected" (Agency Coroner) has to read last-known information (CR 608.2h), exactly as
     * [supertypes] does for "was legendary".
     */
    val wasSuspected: Boolean = false,
    /** Per-player damage dealt to this entity this turn, keyed by source-controller (Grothama). */
    val damageDealtByPlayers: Map<EntityId, Int> = emptyMap(),
    /**
     * Snapshots of the sources that dealt damage to this entity this turn, each frozen as it dealt
     * the damage (Shelob, Child of Ungoliant) — the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasDealtDamageThisTurnBy]. A damage
     * event's recipient snapshot carries the record *including* that hit, so "is dealt excess
     * damage, if a spell you controlled dealt damage to it this turn" (Aegar, the Freezing Flame)
     * still reads it when the damage destroyed the permanent. Only meaningful during the turn it
     * was captured.
     */
    val damageSources: Set<DamageSourceLki> = emptySet(),
    /**
     * The creatures this entity dealt damage to this turn, so "a creature dealt damage by this creature this
     * turn" is still answered when its source has left with the ability on the stack (Krovikan Vampire).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val damagedCreatureIds: Set<EntityId> = emptySet(),
    /** The cast-time {X} carried by `CastChoicesComponent`, so dies/leaves triggers read `DynamicAmount.CastX`. */
    val castX: Int? = null,
    /**
     * The creature this permanent chose as it entered (`ChoiceSlot.CREATURE`), with the chosen
     * object's generation. Frozen because the cast-choices bag is stripped on departure (CR 400.7),
     * yet "when this creature leaves the battlefield, sacrifice the chosen creature" (Tyrannical
     * Pitlord) resolves after that.
     */
    val chosenCreature: com.wingedsheep.engine.state.components.battlefield.ChoiceValue.EntityChoice? = null,
    /**
     * The numbers locked into the cast-choices bag (`ChoiceValue.NumberChoice`, e.g.
     * `ChoiceSlot.CHOSEN_NUMBER` / `NOTED_NUMBER`), frozen at departure because the bag is stripped
     * then (CR 400.7). An ability whose source has left reads "the last noted life total for this
     * enchantment" (Sigarda's Splendor) from here — as the source last existed (CR 113.7a).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val numberChoices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, Int> = emptyMap(),
    /**
     * The text choices locked into the cast-choices bag (`ChoiceValue.TextChoice`, e.g.
     * `ChoiceSlot.CREATURE_TYPE`), frozen at departure for the same reason as [numberChoices]. A
     * self-sacrificing ability still reads "target card of the chosen type" (Dawn-Blessed Pennant)
     * from here once its source is in the graveyard (CR 113.7a).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val textChoices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, String> = emptyMap(),
    /**
     * The colors chosen as the permanent entered (`ChoiceSlot.COLOR` — one, or several for "choose
     * two colors"), frozen at departure for the same reason as [numberChoices]: Tablet of the
     * Guilds' trigger still reads "the chosen colors" if the Tablet leaves before it resolves
     * (CR 113.7a). Read through [sourceChosenColors].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val colorChoices: List<com.wingedsheep.sdk.core.Color> = emptyList(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val notedCardNames: Set<String> = emptySet(),
    /**
     * True if this permanent was face down (CR 708) when it left the battlefield.
     *
     * Frozen because a card put into a graveyard is always turned face up (CR 708.9), so by the
     * time a dies trigger is gated the `FaceDownComponent` is gone along with the battlefield
     * entity — "whenever a face-down creature you control dies" (Yarus, Roar of the Old Gods) can
     * only be answered from last-known information (CR 608.2h). Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsFaceDown] / `IsFaceUp`, the same
     * way [wasSuspected] does for the suspected designation.
     */
    val wasFaceDown: Boolean = false,
    /** Whether another object's text had been given to it (CR 612.5), which it has even face down. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val hadExchangedText: Boolean = false,
    /**
     * True if this permanent's blitz cost was paid (CR 702.152a) as it left. Frozen because the
     * marker is stripped on departure, yet the blitz "when this permanent dies, draw a card" trigger
     * looks back to it (CR 603.10a).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val wasBlitzed: Boolean = false,
    /**
     * The turn number in which this permanent entered the battlefield — from the entered-this-turn
     * marker or the stamped `EnteredOnTurnComponent` (null when it carried neither). Frozen because the marker
     * is stripped on departure, yet "unless this creature entered this turn" (Moon-Circuit Hacker)
     * resolving after the creature left reads last-known information (CR 608.2h). A turn number
     * rather than a flag so the information can't go stale on a card that sits in a graveyard
     * into later turns. Backs the last-known leg of
     * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.EnteredThisTurn].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val enteredOnTurn: Int? = null,
    /** Copy-added rules text, frozen before the original identity is restored on departure. */
    val copyTriggeredAbilities: List<com.wingedsheep.sdk.scripting.TriggeredAbility> = emptyList(),
    /**
     * The granted triggered abilities this permanent had immediately before it left that can't be
     * read back afterwards: its "as long as …" self-grants whose condition held, and the triggered
     * abilities its Auras / Equipment granted it. Leaves-the-battlefield abilities look back in time
     * (CR 603.10a) — Oculus Whelp's conditional "when this creature dies" and Infernal Scarring's
     * granted one are read from here. See [com.wingedsheep.engine.event.LookBackGrants].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lookBackGrants: com.wingedsheep.engine.event.LookBackGrants? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val objectRef: com.wingedsheep.engine.state.ObjectRef? = null,
    /** Mana value before the cost or zone change, including copy/face-down characteristics. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val manaValue: Int? = null,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val genericManaAmount: Int = 0,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val stickerTriggers: List<com.wingedsheep.sdk.scripting.TriggeredAbility> = emptyList(),
    /**
     * The types of mana this land could produce as it left the battlefield, granted abilities and
     * mana replacements included (Mana Web asks after a land that sacrificed itself). Null for a
     * nonland and outside a battlefield exit.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val landManaTypes: com.wingedsheep.engine.mechanics.mana.LandManaTypes? = null,
    /**
     * How many times the permanent had mutated (CR 702.140c) as it last existed on the battlefield,
     * so "the number of times this creature has mutated" still reads it once it has left (CR 608.2h)
     * Null when it never mutated.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val timesMutated: Int? = null,
    /**
     * Base power at capture — the layer-7b value after copy effects, characteristic-defining
     * abilities and "base power is N" effects, before counters and modifiers (CR 613.4b). Frozen
     * because off the battlefield only the printed value is readable, yet "if its power was
     * different from its base power" (Jason Bright, Glowing Prophet) compares the departed
     * creature's last-known power against its last-known base power (CR 608.2h).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val basePower: Int? = null,
    /** Base toughness at capture — the toughness sibling of [basePower]. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val baseToughness: Int? = null,
    /**
     * Projected colors at capture (CR 105.2), null when not captured. Frozen because a sacrificed
     * token ceases to exist and a color-changing effect ends as the permanent leaves, yet "count
     * the colors of the sacrificed creature" (Evolving Door) reads it as it last existed on the
     * battlefield (CR 608.2h).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val colors: Set<String>? = null,
    /**
     * When this permanent was making cards in graveyards lose all abilities (Yixlid Jailer), the
     * timestamp of that effect. Frozen because a graveyard card's trigger that looks back at the
     * departure (CR 603.10a) was already lost when the removal left with its source.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val removedGraveyardAbilitiesAt: Long? = null,
    /**
     * Which of [com.wingedsheep.engine.handlers.FROZEN_STATUS_WORDS] were true of it as it left the
     * battlefield. Null when whoever took the snapshot didn't ask.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val statusWords: Set<com.wingedsheep.sdk.scripting.predicates.StatePredicate>? = null,
) : EntityView {
    /** It was face down with nothing but its own, hidden, text: it had no abilities of its own (CR 708.2a). */
    val hadHiddenText: Boolean get() = wasFaceDown && !hadExchangedText

    /** The last-known counterpart of [ProjectedState.abilitiesStrippedAt]. */
    val abilitiesStrippedAt: Long?
        get() = if (lostAllAbilities) lostAllAbilitiesTimestamp ?: Long.MAX_VALUE else null

    companion object {
        /**
         * Capture the projection-derivable characteristics of [entityId] from [state], including
         * counters/keywords/lost-abilities. Caller must invoke this BEFORE any zone change so
         * projected values still resolve. The zone-transition path augments the result with the
         * battlefield-exit-only fields ([typeLine], [attachedTo], …) via `copy(...)`.
         */
        fun fromProjection(entityId: EntityId, state: GameState): EntitySnapshot {
            val projected = state.projectedState
            return EntitySnapshot(
                entityId = entityId,
                objectRef = state.objectRef(entityId),
                wasFaceDown = state.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() == true,
                hadExchangedText = state.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.identity.TextBoxExchangeComponent>() == true,
                battlefieldEntryTimestamp = state.getEntity(entityId)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.timestamp,
                manaValue = permanentManaValue(state, entityId),
                timesMutated = timesMutatedOf(state, entityId).takeIf { it > 0 },
                power = projected.getPower(entityId),
                toughness = projected.getToughness(entityId),
                basePower = projected.getBasePower(entityId),
                baseToughness = projected.getBaseToughness(entityId),
                colors = projected.getColors(entityId),
                removedGraveyardAbilitiesAt = projected.removesGraveyardAbilitiesAt(entityId),
                subtypes = projected.getSubtypes(entityId),
                supertypes = projected.getSupertypes(entityId),
                controllerId = projected.getController(entityId),
                ownerId = state.getEntity(entityId)?.get<CardComponent>()?.ownerId,
                counters = countersOf(state, entityId),
                genericManaAmount = genericManaAmount(state, entityId),
                stickerTriggers = stickerTriggersOf(state, entityId),
                stickers = state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed.orEmpty(),
                keywords = projected.getKeywords(entityId),
                lostAllAbilities = projected.hasLostAllAbilities(entityId),
                lostAllAbilitiesTimestamp = projected.abilitiesStrippedAt(entityId),
                wasSuspected = projected.isSuspected(entityId),
                name = lastKnownName(state.getEntity(entityId), projected, entityId),
                numberChoices = numberChoicesOf(state, entityId),
                textChoices = textChoicesOf(state, entityId),
                colorChoices = colorChoicesOf(state, entityId),
                notedCardNames = notedCardNamesOf(state, entityId),
            )
        }
    }
}

/** The numbers in [entityId]'s cast-choices bag, by slot. */
internal fun numberChoicesOf(state: GameState, entityId: EntityId): Map<com.wingedsheep.sdk.scripting.ChoiceSlot, Int> =
    state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
        ?.chosen.orEmpty().mapNotNull { (slot, value) ->
            (value as? com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice)?.let { slot to it.amount }
        }.toMap()

/** The text choices in [entityId]'s cast-choices bag, by slot. */
internal fun textChoicesOf(state: GameState, entityId: EntityId): Map<com.wingedsheep.sdk.scripting.ChoiceSlot, String> =
    state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
        ?.chosen.orEmpty().mapNotNull { (slot, value) ->
            (value as? com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice)?.let { slot to it.text }
        }.toMap()

/** Names chosen by this object's abilities as of the snapshot. */
fun notedCardNamesOf(state: GameState, entityId: EntityId): Set<String> =
    state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent>()
        ?.notedCardNames.orEmpty()

/** The colors in [entityId]'s cast-choices bag (WUBRG order), empty when none was chosen. */
fun colorChoicesOf(state: GameState, entityId: EntityId): List<com.wingedsheep.sdk.core.Color> =
    state.getEntity(entityId)?.chosenColors().orEmpty()

/**
 * The colors [sourceId] chose as it entered — from [lastKnown] when it is that source's
 * last-known information (the source has left; CR 113.7a / 608.2h), else live. The color
 * counterpart of the `chosenSubtype` reads.
 */
fun sourceChosenColors(
    state: GameState,
    sourceId: EntityId,
    lastKnown: EntitySnapshot?,
): List<com.wingedsheep.sdk.core.Color> =
    lastKnown?.takeIf { it.entityId == sourceId }?.colorChoices?.takeIf { it.isNotEmpty() }
        ?: colorChoicesOf(state, sourceId)

/**
 * The subtype `CardPredicate.HasChosenSubtype` matches, as the permanent last existed — the
 * snapshot counterpart of `ComponentContainer.chosenSubtype()`.
 */
val EntitySnapshot.chosenSubtype: String?
    get() = textChoices[com.wingedsheep.sdk.scripting.ChoiceSlot.CREATURE_TYPE]
        ?: textChoices[com.wingedsheep.sdk.scripting.ChoiceSlot.PLANESWALKER_TYPE]
        ?: textChoices[com.wingedsheep.sdk.scripting.ChoiceSlot.LAND_TYPE]

/**
 * How many mutating spells have merged with [entityId] (CR 702.140c): each merge adds exactly one
 * component to its pile, the host being the remaining one. Zero for a permanent that never mutated.
 */
fun timesMutatedOf(state: GameState, entityId: EntityId): Int =
    state.getEntity(entityId)?.get<com.wingedsheep.engine.mechanics.MergedComponent>()
        ?.let { it.componentIds.size - 1 } ?: 0

/** The non-zero counters on [entityId]. */
private fun countersOf(state: GameState, entityId: EntityId): Map<CounterType, Int> =
    state.getEntity(entityId)?.get<CountersComponent>()?.counters?.filterValues { it > 0 } ?: emptyMap()

/**
 * Capture frozen [EntitySnapshot]s (projected P/T, subtypes, supertypes, controller) for a list of
 * permanents, in order. Caller must invoke this BEFORE any zone change so projected values still
 * resolve. Used for cost-time last-known information (sacrificed / tapped / chosen permanents).
 */
fun captureEntitySnapshots(
    ids: List<EntityId>,
    projected: ProjectedState,
    state: GameState? = null,
): List<EntitySnapshot> = ids.map { id ->
    EntitySnapshot(
        entityId = id,
        objectRef = state?.objectRef(id),
        stickers = state?.getEntity(id)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed.orEmpty(),
        wasFaceDown = state?.getEntity(id)?.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() == true,
        hadExchangedText = state?.getEntity(id)?.has<com.wingedsheep.engine.state.components.identity.TextBoxExchangeComponent>() == true,
        name = lastKnownName(state?.getEntity(id), projected, id),
        manaValue = state?.let { permanentManaValue(it, id) },
        timesMutated = state?.let { timesMutatedOf(it, id) }?.takeIf { it > 0 },
        power = projected.getPower(id),
        toughness = projected.getToughness(id),
        basePower = projected.getBasePower(id),
        baseToughness = projected.getBaseToughness(id),
        // Any zone: a spell's colors too, for a copy that ceases to exist once it has dealt damage.
        colors = projected.colorsOf(id),
        subtypes = projected.getSubtypes(id),
        supertypes = projected.getSupertypes(id),
        controllerId = projected.getController(id),
        ownerId = state?.getEntity(id)?.get<CardComponent>()?.ownerId,
        wasSuspected = projected.isSuspected(id),
        // The projected type line rides along so a "shares a card type with the sacrificed
        // permanent" read sees the types it had on the battlefield — an animated land's Creature,
        // a token that no longer exists at all (CR 608.2h).
        typeLine = state?.getEntity(id)?.get<CardComponent>()?.typeLine
            ?.let { projectedTypeLine(projected, id, it) },
    )
}

/**
 * The name to freeze: what the object is called right now ([com.wingedsheep.engine.mechanics.ObjectNames.of]),
 * empty when it has none (a Room with both doors locked). A face-down permanent keeps its card's own
 * name here, masked by [EntitySnapshot.wasFaceDown], because its controller may still be shown it.
 */
internal fun lastKnownName(container: ComponentContainer?, projected: ProjectedState, id: EntityId): String? {
    val card = container?.get<CardComponent>() ?: return null
    if (container.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>()) return card.name
    return com.wingedsheep.engine.mechanics.ObjectNames.of(container, projected.getName(id)).orEmpty()
}

/**
 * [captureEntitySnapshots] overload that also records the facts only [GameState] carries, not
 * [ProjectedState]: each permanent's **token-ness** ([EntitySnapshot.wasToken], via [TokenComponent])
 * and its **name** ([EntitySnapshot.name]), plus its battlefield visit and copiable values.
 *
 * Not for what a spell or ability sacrifices (`EffectContext.sacrificedPermanents`): this record lacks
 * keywords, counters and status, so "if the sacrificed creature was …" would read "no" off it. Such a
 * site records [com.wingedsheep.engine.handlers.PredicateEvaluator.lastKnownInformation].
 *
 * Caller must invoke this BEFORE the zone change so projected values, the token component and the card
 * component all still resolve.
 */
fun captureEntitySnapshots(
    ids: List<EntityId>,
    state: GameState,
): List<EntitySnapshot> = captureEntitySnapshots(ids, state.projectedState, state).map { snapshot ->
    val container = state.getEntity(snapshot.entityId)
    snapshot.copy(
        battlefieldEntryTimestamp = container
            ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()?.timestamp,
        wasToken = container?.has<TokenComponent>() ?: false,
        wasTapped = container?.has<com.wingedsheep.engine.state.components.battlefield.TappedComponent>() ?: false,
        // Copiable values (CR 707.2) as it last existed on the battlefield, so "create a token
        // that's a copy of that [sacrificed] permanent" can still copy it once it is gone — a
        // token has ceased to exist outright (CR 704.5d), and a card in the graveyard is a new
        // object whose own values are not the ones to copy (CR 608.2h).
        copiableCard = container?.copiableCardComponent(),
        copiableNumericKeywords = container?.copiableNumericKeywords().orEmpty(),
        copiableDoubleFaced = container?.copiableDoubleFacedComponent { it },
    )
}

/**
 * Each card's characteristics as it sits off the battlefield — a card revealed from hand to pay a
 * cost (`EffectTarget.RevealedAsCost`), or one put into a graveyard to pay it
 * (`EffectTarget.PutIntoGraveyardAsCost`). Off the battlefield there is no projection, so power and
 * toughness are the printed fixed values; a characteristic-defining `*` is left null so a read falls
 * through to evaluating it live. The type line rides along so a power read of a noncreature card
 * answers 0, as it would there.
 */
fun captureCardSnapshots(state: GameState, ids: List<EntityId>): List<EntitySnapshot> = ids.map { id ->
    val card = state.getEntity(id)?.get<CardComponent>()
    EntitySnapshot(
        entityId = id,
        objectRef = state.objectRef(id),
        stickers = state.getEntity(id)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed.orEmpty(),
        genericManaAmount = genericManaAmount(state, id),
        name = state.getEntity(id)?.let { com.wingedsheep.engine.mechanics.ObjectNames.of(it) },
        ownerId = card?.ownerId,
        manaValue = card?.manaValue ?: 0,
        power = (card?.baseStats?.power as? CharacteristicValue.Fixed)?.value,
        toughness = (card?.baseStats?.toughness as? CharacteristicValue.Fixed)?.value,
        subtypes = state.projectedState.subtypesOf(state, id),
        supertypes = card?.typeLine?.supertypes?.mapTo(linkedSetOf()) { it.name }.orEmpty(),
        colors = state.projectedState.colorsOf(id),
        typeLine = card?.typeLine,
        cardDefinitionId = card?.cardDefinitionId,
    )
}

/**
 * One permanent's last-known information, complete enough for
 * [com.wingedsheep.engine.handlers.PredicateEvaluator.matchesSnapshot]: the state-aware
 * [captureEntitySnapshots] (token-ness, name) plus the projected type line, keywords and
 * card-definition id that call's invariant asks for, and the combat status (attacking / blocking)
 * that [com.wingedsheep.engine.handlers.PredicateEvaluator.matchesSnapshot] answers state
 * predicates from. Take it *before* the event that may remove the
 * permanent — a self-sacrifice cost, the damage that kills it — while the projection still has it.
 */
fun captureLastKnown(state: GameState, entityId: EntityId): EntitySnapshot {
    val container = state.getEntity(entityId)
    val attachedTo = container?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
    return captureEntitySnapshots(listOf(entityId), state).single().copy(
        typeLine = projectedTypeLine(state, entityId),
        // A spell has no projected controller; its caster controls it (CR 112.2). A card in any
        // other zone has none at all, and its owner answers instead (CR 108.4a).
        controllerId = state.projectedState.getController(entityId)
            ?: container?.get<SpellOnStackComponent>()?.casterId
            ?: container?.get<CardComponent>()?.ownerId,
        keywords = state.projectedState.getKeywords(entityId),
        // A self-sacrifice cost wipes the counters before the effect reads "the number of stash
        // counters on this artifact" (Glittering Stockpile) — freeze them here like the zone-exit
        // snapshot does (CR 113.7a).
        counters = countersOf(state, entityId),
        stickers = state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed.orEmpty(),
        stickerTriggers = stickerTriggersOf(state, entityId),
        cardDefinitionId = container?.get<CardComponent>()?.cardDefinitionId,
        copyTriggeredAbilities = captureCopyTriggeredAbilities(state, entityId),
        textChanges = TextChanges.of(state, entityId),
        blockingOrBlockedByIds = (container?.get<BlockedComponent>()?.blockerIds.orEmpty() +
            container?.get<BlockingComponent>()?.blockedAttackerIds.orEmpty()).distinct(),
        wasAttacking = container?.has<AttackingComponent>() ?: false,
        attackedDefenderId = container?.get<AttackingComponent>()?.defenderId,
        hadToAttack = container?.get<AttackingComponent>()?.hadToAttack == true,
        wasBlocking = container?.has<BlockingComponent>() ?: false,
        wasAttackingOrBlockingAlone = attackingOrBlockingAlone(state, entityId),
        wasTurnedFaceUpThisTurn = container?.has<com.wingedsheep.engine.state.components.identity.TurnedFaceUpThisTurnComponent>() == true,
        wasBlockedThisTurn = container?.get<com.wingedsheep.engine.state.components.combat.CombatPartnersThisTurnComponent>()?.becameBlocked == true,
        enteredOnTurn = com.wingedsheep.engine.handlers.effects.PermanentEntryTracker.enteredOnTurn(state, container),
        // CR 700.9, frozen like the zone-exit snapshot: a cost that sacrifices or exiles the
        // source wipes its counters and attachments before "if it's modified" is read.
        wasModified = com.wingedsheep.engine.handlers.predicates.isModified(state, state.projectedState, entityId),
        damageSources = damagedBySourcesOf(state, entityId),
        damagedCreatureIds = creaturesDamagedBy(state, entityId),
        wasCast = container?.has<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>() == true,
        castBy = container?.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.castBy,
        castUsing = container?.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.castUsing,
        sacrificedToCast = container?.get<com.wingedsheep.engine.state.components.battlefield.WasCastComponent>()?.sacrificed.orEmpty(),
        wasRingBearer = com.wingedsheep.engine.mechanics.targeting.SourceKindProtection.isRingBearer(state, entityId),
        wasMonstrous = container?.has<com.wingedsheep.engine.state.components.battlefield.MonstrousComponent>() == true,
        castFromZone = container?.let(::castFromZoneOf),
        enteredFromZone = container?.get<com.wingedsheep.engine.state.components.battlefield.EnteredFromZoneComponent>()?.zone,
        attachedTo = attachedTo,
        attachedToRef = attachedTo?.let(state::objectRef),
        attachmentIds = attachmentIdsOf(state, entityId),
        attachments = attachmentLkiOf(state, entityId),
        // The cost strips the cast-choices bag too; "the last noted …" reads it from here.
        numberChoices = numberChoicesOf(state, entityId),
        textChoices = textChoicesOf(state, entityId),
        colorChoices = colorChoicesOf(state, entityId),
        notedCardNames = notedCardNamesOf(state, entityId),
    )
}

/**
 * One attachment of a permanent as it last existed on the battlefield: which object it was, who
 * controlled it, and its projected subtypes (Aura / Equipment / Curse). See
 * [EntitySnapshot.attachments].
 */
@Serializable
data class AttachmentLki(
    val entityId: EntityId,
    val controllerId: EntityId?,
    val subtypes: Set<String>,
) {
    fun hasSubtype(subtype: Subtype): Boolean = subtypes.any { it.equals(subtype.value, ignoreCase = true) }
}

/** This departed attachment's snapshot once [departed] leaves too, if that is the host it was attached to. */
fun EntitySnapshot.withHostDeparture(departed: EntitySnapshot): EntitySnapshot =
    if (attachedHost == null && attachedToRef != null && attachedToRef == departed.objectRef) copy(attachedHost = departed)
    else this

/**
 * The attachments of [entityId] right now, each with its projected controller and subtypes
 * (printed subtypes when unprojected) — the value frozen into [EntitySnapshot.attachments].
 */
fun attachmentLkiOf(state: GameState, entityId: EntityId?): List<AttachmentLki> =
    attachmentIdsOf(state, entityId).map { id ->
        val projectedSubtypes = state.projectedState.getSubtypes(id)
        AttachmentLki(
            entityId = id,
            controllerId = state.projectedState.getController(id),
            subtypes = projectedSubtypes.ifEmpty {
                state.getEntity(id)?.get<CardComponent>()?.typeLine?.subtypes?.mapTo(mutableSetOf()) { it.value }
                    ?: emptySet()
            },
        )
    }

/**
 * The Auras/Equipment attached to [entityId] right now, in attachment order — the value frozen into
 * [EntitySnapshot.attachmentIds] and [com.wingedsheep.engine.core.DamageDealtEvent.sourceAttachmentIds]
 * so an attachment trigger still finds its host after a state-based action tears the link down.
 */
fun attachmentIdsOf(state: GameState, entityId: EntityId?): List<EntityId> =
    entityId?.let { state.getEntity(it)?.get<AttachmentsComponent>()?.attachedIds }.orEmpty()
        // The link survives phasing, but the attachment is absent from last-known information.
        .filterNot { state.getEntity(it)?.has<PhasedOutComponent>() == true }

/**
 * The permanent's **projected** type line: its printed types overlaid with whatever continuous
 * effects have granted or replaced (an animated artifact reads "Artifact Creature", a Vehicle
 * crewed this turn reads "Artifact Creature — Vehicle"). Falls back to the printed type line when
 * the entity has no projection entry, and returns null when it has no [CardComponent] at all.
 *
 * Caller must invoke this BEFORE any zone change, while the projection entry still exists. It is
 * the single value frozen into [EntitySnapshot.typeLine], so the zone-exit path
 * (`ZoneTransitionService`) and the cost-time path (`ActivateAbilityHandler`'s
 * [com.wingedsheep.engine.state.components.stack.ActivatedAbilityOnStackComponent.lastKnownSourceSnapshot])
 * capture the same thing rather than two hand-rolled copies.
 */
fun projectedTypeLine(state: GameState, entityId: EntityId): TypeLine? {
    val base = state.getEntity(entityId)?.get<CardComponent>()?.typeLine ?: return null
    return projectedTypeLine(state, entityId, base)
}

/** [projectedTypeLine] for a caller that already holds the printed [baseTypeLine]. */
fun projectedTypeLine(state: GameState, entityId: EntityId, baseTypeLine: TypeLine): TypeLine =
    projectedTypeLine(state.projectedState, entityId, baseTypeLine)

/**
 * Projected types mix card types with supertypes and subtypes, so most lookups here miss — which is
 * why this isn't `CardType.valueOf`, which throws for each miss.
 */
internal val CARD_TYPES_BY_NAME: Map<String, CardType> = CardType.entries.associateBy { it.name }

/** [projectedTypeLine] read through an explicit [projection] (a caller mid-cost holding its own). */
fun projectedTypeLine(projection: ProjectedState, entityId: EntityId, baseTypeLine: TypeLine): TypeLine {
    val projected = projection.getProjectedValues(entityId) ?: return baseTypeLine
    // A face-down permanent must not inherit printed characteristics such as Basic from a Forest.
    return TypeLine(
        supertypes = Supertype.fromProjectedTypes(projected.types).toSet(),
        cardTypes = projected.types.mapNotNullTo(LinkedHashSet()) { CARD_TYPES_BY_NAME[it] },
        subtypes = projected.subtypes.map { Subtype(it) }.toSet(),
    )
}

fun List<EntitySnapshot>.snapshotFor(id: EntityId): EntitySnapshot? =
    firstOrNull { it.entityId == id }

val List<EntitySnapshot>.entityIds: List<EntityId>
    get() = map { it.entityId }

/** Freeze copy-added rules text while its battlefield text-changing effects still apply. */
fun captureCopyTriggeredAbilities(state: GameState, entityId: EntityId): List<com.wingedsheep.sdk.scripting.TriggeredAbility> {
    val container = state.getEntity(entityId) ?: return emptyList()
    val abilities = if (container.hasHiddenText) {
        container.get<com.wingedsheep.engine.state.components.identity.FaceDownModeComponent>()?.triggersWithNotes().orEmpty()
    } else container.get<CardComponent>()?.copyTriggeredAbilities.orEmpty()
    if (abilities.isEmpty()) return abilities
    if (state.projectedState.hasLostAllAbilities(entityId)) return emptyList()
    return abilities.applyTextReplacement(TextChanges.of(state, entityId))
}

/** Face-down permanents have no mana cost; copies and transformed faces use the effective card. */
internal fun permanentManaValue(state: GameState, entityId: EntityId): Int =
    if (state.getEntity(entityId)?.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() == true) 0
    else state.getEntity(entityId)?.get<CardComponent>()?.manaValue ?: 0

/**
 * The zone [container] was cast from, read off the cast-origin markers stamped as it resolved onto
 * the battlefield — null when it wasn't cast or the origin isn't tracked. Frozen into snapshots
 * because zone changes strip the markers (CR 400.7).
 */
fun castFromZoneOf(container: com.wingedsheep.engine.state.ComponentContainer): com.wingedsheep.sdk.core.Zone? = when {
    container.has<com.wingedsheep.engine.state.components.battlefield.CastFromHandComponent>() -> com.wingedsheep.sdk.core.Zone.HAND
    container.has<com.wingedsheep.engine.state.components.battlefield.CastFromGraveyardComponent>() -> com.wingedsheep.sdk.core.Zone.GRAVEYARD
    container.has<com.wingedsheep.engine.state.components.battlefield.CastFromLibraryComponent>() -> com.wingedsheep.sdk.core.Zone.LIBRARY
    container.has<com.wingedsheep.engine.state.components.battlefield.CastFromExileComponent>() -> com.wingedsheep.sdk.core.Zone.EXILE
    else -> null
}

/** The creatures [sourceId] dealt damage to this turn, as [EntitySnapshot.damagedCreatureIds] freezes them. */
fun creaturesDamagedBy(state: GameState, sourceId: EntityId): Set<EntityId> =
    state.getEntity(sourceId)
        ?.get<com.wingedsheep.engine.state.components.battlefield.DamageDealtToCreaturesThisTurnComponent>()
        ?.creatureIds?.toSet() ?: emptySet()

/** [targetId]'s record of the sources that dealt damage to it this turn, as [EntitySnapshot.damageSources] freezes it. */
fun damagedBySourcesOf(state: GameState, targetId: EntityId): Set<DamageSourceLki> =
    state.getEntity(targetId)
        ?.get<com.wingedsheep.engine.state.components.battlefield.DamagedBySourcesThisTurnComponent>()
        ?.sources ?: emptySet()

/** CR 506.5. Capture before combat cleanup removes the departing object's combat role. */
internal fun attackingOrBlockingAlone(state: GameState, entityId: EntityId): Boolean {
    val entity = state.getEntity(entityId) ?: return false
    val attacking = entity.has<AttackingComponent>()
    if (!attacking && !entity.has<BlockingComponent>()) return false
    return state.getBattlefield().none { other ->
        if (other == entityId) return@none false
        val permanent = state.getEntity(other) ?: return@none false
        if (attacking) permanent.has<AttackingComponent>() else permanent.has<BlockingComponent>()
    }
}

/** The generic mana in the object's mana cost. A face-down object has no mana cost (CR 708.2a). */
internal fun genericManaAmount(state: GameState, entityId: EntityId): Int {
    val card = state.getEntity(entityId) ?: return 0
    if (card.isFaceDownObject) return 0
    val cost = card.get<CardComponent>()?.manaCost ?: return 0
    return cost.withXAs(card.get<SpellOnStackComponent>()?.xValue ?: 0).genericAmount
}

internal fun stickerTriggersOf(state: GameState, id: EntityId): List<com.wingedsheep.sdk.scripting.TriggeredAbility> {
    val grants = state.stickerGrants.triggered
    if (grants.isEmpty()) return emptyList()
    val stripped = state.projectedState.abilitiesStrippedAt(id)
    return grants.filter {
        it.entityId == id && com.wingedsheep.engine.mechanics.durations.GrantDurationGate.triggeredGrantLive(state, it, stripped)
    }.map { it.ability }
}
