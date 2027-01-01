package com.wingedsheep.engine.state.components.battlefield

import com.wingedsheep.engine.mechanics.layers.AffectsFilter
import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Marks a permanent as tapped.
 */
@Serializable
data object TappedComponent : Component

/**
 * Marks a creature as having summoning sickness.
 * Removed at the beginning of the controller's turn.
 */
@Serializable
data object SummoningSicknessComponent : Component

/**
 * Marks a permanent as phased out (Rule 702.26).
 *
 * A phased-out permanent is treated as though it doesn't exist — it's excluded from
 * [com.wingedsheep.engine.state.GameState.getBattlefield], which in turn removes it
 * from state projection, trigger detection, targeting, combat, and state-based actions.
 * It stays physically in the battlefield zone (phasing is not a zone change) and keeps
 * its tapped state, counters, and attachments.
 *
 * It phases back in before [phasedOutByController] untaps during their next untap step
 * (see `BeginningPhaseManager.performUntapStep`). The controller at phase-out time is
 * stored here because, while phased out, the permanent has no projected controller.
 */
@Serializable
data class PhasedOutComponent(
    val phasedOutByController: EntityId,
    /**
     * When non-null, this permanent was phased out "until [phaseInOnSourceLeaves] leaves the
     * battlefield" (Oubliette). It does NOT phase in at its controller's untap step; instead the
     * source's leaves-battlefield trigger ([com.wingedsheep.sdk.scripting.effects.PhaseInLinkedToSourceEffect])
     * phases it back in. Null for ordinary phasing (phases in at the next untap, Rule 702.26a).
     */
    val phaseInOnSourceLeaves: EntityId? = null,
    /** Tap this permanent when it phases back in (Oubliette: "Tap that creature as it phases in"). */
    val tapOnPhaseIn: Boolean = false,
    /** The source's own printed ability phases this in, so its leaving alone doesn't (The Pandorica). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val returnsByAbility: Boolean = false,
    /**
     * When non-null, this permanent can't phase in until the lock is released (The Phasing of
     * Zhalfir, Teferi, Timeless Voyager). The untap step skips it while the lock is present.
     * Releasing the lock does not phase the permanent in — it phases in at its controller's next
     * untap step like any other. See [PhaseInLock] for when each kind is released.
     */
    val phaseInLock: PhaseInLock? = null,
    /** CR 702.26g — an indirectly phased attachment returns only with this host. */
    val indirectHost: EntityId? = null,
    /**
     * A plane forbids phasing in only while face up. Keep the source link for its departure
     * trigger, but allow the next untap to phase this in even if that trigger is countered.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val heldByPlane: Boolean = false,
) : Component

/** A window during which a [PhasedOutComponent]'s permanent can't phase in. */
@Serializable
sealed interface PhaseInLock {
    @Serializable
    @SerialName("UntilVisitRoll")
    data class UntilVisitRoll(override val controllerId: EntityId, val atMost: Int) : PhaseInLock

    /** The player whose effect created the lock. */
    val controllerId: EntityId

    /**
     * "Can't phase in for as long as [controllerId] controls [sourceId]" (The Phasing of
     * Zhalfir). `EndedDurationExpiryCheck` releases it one-way (CR 611.2b) the moment the source
     * leaves the battlefield or changes controller.
     */
    @Serializable
    @SerialName("WhileControlsSource")
    data class WhileControlsSource(
        val sourceId: EntityId,
        override val controllerId: EntityId
    ) : PhaseInLock

    /**
     * "Until the end of your next turn, it can't phase in" (Teferi, Timeless Voyager). Released at
     * the cleanup step of the first turn of [controllerId]'s at or after [expiresAfterTurn] — the
     * `Duration.EndOfYourNextTurn` floor-plus-controller window — or as soon as that player's turn
     * would have begun if they left the game (CR 800.4m).
     */
    @Serializable
    @SerialName("UntilEndOfControllersNextTurn")
    data class UntilEndOfControllersNextTurn(
        override val controllerId: EntityId,
        val expiresAfterTurn: Int
    ) : PhaseInLock
}

/**
 * Marks a permanent as having been cast from its controller's hand.
 * Added when a creature spell resolves from the stack after being cast from hand.
 * Used by cards like Phage the Untouchable to check how a creature entered the battlefield.
 */
@Serializable
data object CastFromHandComponent : Component

/**
 * Marks a permanent that entered the battlefield by resolving as a cast spell, from whatever zone
 * it was cast — including the command zone, which has no zone-specific marker. "If you cast it" /
 * "if it wasn't cast" (Preston, the Vanisher) read this rather than OR-ing the per-zone markers.
 *
 * [castBy] is the player who cast it, who needn't be the player it entered under: the spell may
 * have changed control on the stack (Commandeer). Null only in states saved before it was recorded.
 */
@Serializable
data class WasCastComponent(
    val castBy: EntityId? = null,
    /** The keyword whose alternative cost was paid, for enters triggers such as "if it emerged". */
    val castUsing: Keyword? = null,
    /** What was sacrificed to cast it, for "the sacrificed creature's toughness" (Adipose Offspring). */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sacrificed: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList()
) : Component

/**
 * Marks a permanent as having been cast from a graveyard (e.g., flashback, encore,
 * or ongoing permission to cast from graveyard). Added when a spell resolves with
 * castFromZone == GRAVEYARD. Used by triggers that care whether an entering creature
 * was cast from a graveyard (e.g., Twilight Diviner).
 */
@Serializable
data object CastFromGraveyardComponent : Component

/**
 * Marks a permanent as having been cast from a library (e.g. an ongoing "you may cast … from
 * the top of your library" permission). Added when a spell resolves with castFromZone == LIBRARY.
 * Read by "if you cast it from your library" conditions. A permission's own "if you cast a spell
 * this way" is its `castThisWayRider`, frozen onto the spell, not this mark.
 */
@Serializable
data object CastFromLibraryComponent : Component

/**
 * Marks a permanent that entered the battlefield directly from [zone] — any way other than
 * resolving as a spell: a reanimation (graveyard), a blink or "put an exiled card onto the
 * battlefield" effect (exile), a "put it onto the battlefield" search or reveal (library), a
 * "put it from your hand" effect (hand), or a land played from any of those zones. Added in the
 * battlefield-entry paths ([com.wingedsheep.engine.handlers.effects.ZoneTransitionService] and the
 * land-play handler); a resolving permanent spell carries its cast-origin marker
 * ([CastFromGraveyardComponent], [CastFromExileComponent], [CastFromLibraryComponent],
 * [CastFromHandComponent]) instead. Read by the "if it entered from [zone] or was cast from [zone]"
 * conditions — Twilight Diviner, Extraordinary Journey, Fblthp, the Lost.
 */
@Serializable
data class EnteredFromZoneComponent(val zone: com.wingedsheep.sdk.core.Zone) : Component

/**
 * Marks a permanent as having been cast from exile — an impulse-draw permission, a plotted or
 * foretold card, an adventurer's permanent half, a linked-exile grant. Added when a spell resolves
 * with castFromZone == EXILE. The exile twin of [CastFromGraveyardComponent]; used by triggers that
 * care whether an entering creature was cast from exile (Extraordinary Journey).
 */
@Serializable
data object CastFromExileComponent : Component

/**
 * Marks a permanent as having been cast for its warp cost.
 * Added when a warped spell resolves from the stack.
 * At the beginning of the next end step, this permanent is exiled.
 * The warp loop continues from exile — the card can be re-cast for its warp cost.
 */
@Serializable
data object WarpedComponent : Component

/**
 * Marks a permanent as having been cast for its dash cost (CR 702.109a).
 * Added when a dashed spell resolves from the stack. While present: the permanent has haste
 * (StateProjector grants it live off this marker — see the "Dash" seeding there — rather than
 * via a stored floating effect, since a floating effect keyed to this entity id would risk
 * outliving the marker if the same id is later reused for a fresh cast) and a delayed trigger
 * returns it to its owner's hand at the beginning of the next end step. Stripped by
 * ZoneMovementUtils whenever the permanent leaves the battlefield — CR 702.109a's haste and
 * return-to-hand are each scoped to "while this permanent is on the battlefield" / "the
 * permanent this spell becomes", so a card recast normally later starts marker-free.
 */
@Serializable
data object DashedComponent : Component

/**
 * Marks a permanent whose blitz cost was paid (CR 702.152a). Added when a blitzed spell resolves.
 * While present, the permanent has haste (StateProjector seeds it off this marker, like
 * [DashedComponent]) and the synthesized [com.wingedsheep.sdk.scripting.Blitz.diesDrawAbility]
 * (TriggerAbilityResolver; frozen onto the exit snapshot as `wasBlitzed` so the dies trigger can look
 * back, CR 603.10a). Both are abilities of the permanent, so "loses all abilities" switches them off.
 * A delayed trigger created on entry sacrifices it at the beginning of the next end step. Stripped by
 * ZoneMovementUtils when the permanent leaves the battlefield (CR 400.7).
 */
@Serializable
data object BlitzedComponent : Component

/**
 * Marks a permanent as having been cast for its evoke cost.
 * Added when an evoked spell resolves from the stack.
 * TriggerDetector detects this on ETB and creates a "sacrifice self" delayed trigger.
 */
@Serializable
data object EvokedComponent : Component

/**
 * Marks a permanent as saddled (CR 702.171b). Added when a Saddle ability resolves.
 * "Saddled" is a marker designation with no inherent rules meaning — Mount payoffs read it
 * via [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSaddled] to gate "while
 * saddled" triggers and "as long as it's saddled" statics.
 *
 * Transient: stays until end of turn (cleared in [CleanupPhaseManager.cleanupEndOfTurn]) or
 * until the permanent leaves the battlefield (a fresh entity has no battlefield components).
 * It is engine state, not a copiable value, so copy effects don't carry it.
 */
@Serializable
data object SaddledComponent : Component

/**
 * Marks a permanent as solved (CR 719.3b) — the designation a Case gains when its "To solve"
 * trigger resolves. Read via
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSolved] to gate the Case's
 * "Solved —" static, triggered, and activated abilities (CR 702.169).
 *
 * Sticky and one-way, unlike [SaddledComponent]: once set it survives cleanup and stays until the
 * permanent leaves the battlefield (a fresh entity has no battlefield components — stripped in
 * `ZoneMovementUtils.stripBattlefieldComponents`). There is no "unsolve". It is engine state and
 * not a copiable value, so a copy of a solved Case enters unsolved.
 */
@Serializable
data object SolvedComponent : Component

/**
 * Marks a permanent as renowned (CR 702.112b) — the designation a creature gains when its renown
 * trigger resolves. Read via
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsRenowned] to gate renown's own
 * intervening-`if` ("if it isn't renowned", negated) and the payoffs that read the designation
 * back ("as long as this creature is renowned", "if it's renowned").
 *
 * Sticky and one-way like [SolvedComponent], not transient like [SaddledComponent]: once set it
 * survives cleanup and stays until the permanent leaves the battlefield (a fresh entity has no
 * battlefield components — stripped in `ZoneMovementUtils.stripBattlefieldComponents`). There is
 * no "unrenown". CR 702.112b makes renowned neither an ability nor part of the permanent's
 * copiable values, so a copy of a renowned creature enters not renowned.
 */
@Serializable
data object RenownedComponent : Component

/**
 * Marks a permanent as monstrous (CR 701.37b) — the designation a permanent gains when a
 * monstrosity ability resolves on it. Read via
 * [com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsMonstrous] to gate monstrosity's own
 * "if this permanent isn't monstrous" and the "as long as this creature is monstrous" payoffs.
 *
 * Sticky like [RenownedComponent]: survives cleanup and stays until the permanent leaves the
 * battlefield (stripped in `ZoneMovementUtils.stripBattlefieldComponents`). Not a copiable value,
 * so a copy of a monstrous creature enters not monstrous.
 */
@Serializable
data object MonstrousComponent : Component

/**
 * Records the distinct creatures that have crewed (CR 702.122) or saddled (CR 702.171) this
 * permanent during the current turn — the creatures tapped to pay a Crew or Saddle cost on it.
 * A permanent is only ever a Vehicle (crew) or a Mount (saddle), so one set covers both keywords.
 *
 * Two payoff shapes read this, both source-relative (keyed off the ability's source permanent):
 *  - membership, via
 *    [com.wingedsheep.sdk.scripting.predicates.StatePredicate.CrewedOrSaddledSourceThisTurn], for
 *    "target/choose/return a creature that crewed/saddled it this turn" (Giant Beaver, Rambling
 *    Possum, The Gitrog, Calamity) — the target system already restricts those to live creatures.
 *  - count, via [com.wingedsheep.sdk.scripting.values.DynamicAmount.CreaturesThatCrewedOrSaddledThisTurn],
 *    for "for each creature that crewed it this turn" (Luxurious Locomotive). The recorded ids
 *    persist even after a contributor leaves the battlefield, so the count includes creatures no
 *    longer present as the ability resolves (per the Luxurious Locomotive ruling).
 *
 *  - gather, via [com.wingedsheep.sdk.scripting.effects.CardSource.CreaturesThatCrewedOrSaddledSource],
 *    for "exile each creature that crewed it this turn" (Golden Argosy, Fortune, Loyal Steed).
 *
 * Transient: the union across every crew/saddle activation this turn (saddle may be activated
 * repeatedly), cleared in [CleanupPhaseManager.cleanupEndOfTurn]. Last-known information: it is
 * deliberately *not* stripped when the permanent leaves the battlefield, so an attack trigger that
 * resolves after its Vehicle is gone still knows who crewed it. It is stripped when the card
 * re-enters the battlefield, because that is a new object that was never crewed (CR 400.7).
 */
@Serializable
data class CrewSaddleContributorsComponent(
    val creatureIds: Set<EntityId>,
    /**
     * How many times the *crew* ability has been activated on this permanent this turn. Used to
     * enforce a "Crew N. Activate only once each turn." cap (Luxurious Locomotive). Saddle
     * activations don't increment it. Reset with the rest of the component at end of turn.
     */
    val crewActivations: Int = 0,
    /**
     * How many of this permanent's crew abilities have *resolved* this turn — the Vehicle
     * "becomes crewed" on each resolution (CR 702.122e). Backs the "becomes crewed for the first
     * time each turn" rider; reset with the rest of the component at end of turn.
     */
    val crewResolutions: Int = 0
) : Component

/**
 * Marks a permanent as having been cast for its impending cost (CR 702.176a).
 * The "isn't a creature" static and the end-step time-counter trigger both gate on
 * impending-cost-paid AND has-time-counter, so this marker survives for as long as
 * the permanent stays on the battlefield even after the last time counter is gone.
 */
@Serializable
data object CastForImpendingComponent : Component

/**
 * Marks a permanent that returned to the battlefield via its Enduring triggered ability
 * (Duskmourn Glimmer cycle). The card's [com.wingedsheep.sdk.scripting.ConditionalStaticAbility]
 * — a [com.wingedsheep.sdk.scripting.TransformPermanent] gated on
 * [com.wingedsheep.sdk.scripting.conditions.SourceReturnedAsEnchantment] — reads this marker to
 * make the returned permanent an enchantment with no other card types or subtypes
 * ("It's an enchantment. It's not a creature."). The original creature instance has no marker.
 *
 * A fresh entity is created on each battlefield entry, so this transient marker never leaks
 * onto a later copy; it persists for as long as the returned permanent stays on the battlefield.
 */
@Serializable
data object EnduringReturnComponent : Component

/**
 * Marks a creature permanent as prepared (Secrets of Strixhaven, [com.wingedsheep.sdk.model.CardLayout.PREPARE]).
 *
 * A creature with a prepare spell becomes prepared as it enters (per the "This creature enters
 * prepared" keyword). When it becomes prepared, its controller creates a copy of the card's
 * prepare spell ([com.wingedsheep.sdk.model.CardDefinition.cardFaces] index 0) in exile and may
 * cast that copy (paying its cost). [exileCopyId] links to that exiled copy so it can be removed
 * if the permanent stops being prepared or leaves the battlefield, and casting the copy removes
 * this component (the creature stops being prepared).
 *
 * Transient engine state, not a copiable value (a copy of a prepared creature is not prepared).
 * Stripped when the permanent leaves the battlefield
 * ([com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.stripBattlefieldComponents]), so a
 * returning card can become prepared again; the linked exile copy is removed by
 * [com.wingedsheep.engine.mechanics.sba.zone.PhantomCardCopiesCheck] once the source has left.
 */
@Serializable
data class PreparedComponent(
    val exileCopyId: EntityId
) : Component

/**
 * Marks an exiled card as the prepare-spell copy of a prepared permanent (Secrets of Strixhaven).
 *
 * [sourceId] is the prepared permanent on the battlefield. This copy is cast as the card's prepare
 * spell — face index 0 of [com.wingedsheep.sdk.model.CardDefinition.cardFaces] — so the cast-from-exile
 * enumerator emits the cast with `faceIndex = 0` and the prepare spell's cost/targets. Per the
 * rulings, this copy persists in exile (it is not removed by the "copies in non-stack zones cease to
 * exist" state-based action) for as long as the source is on the battlefield and prepared.
 */
@Serializable
data class PreparedSpellCopyComponent(
    val sourceId: EntityId
) : Component

/**
 * Marks an exiled card as suspended (CR 702.62). The marker — not the card's printed
 * abilities — is what the engine keys on, so an arbitrary card with no printed suspend can
 * be suspended (e.g. Taigam, Master Opportunist exiles the spell you cast and grants it
 * suspend). While present on an exiled card, [com.wingedsheep.engine.event.TriggerAbilityResolver]
 * grants it [com.wingedsheep.sdk.scripting.Suspend.exileAbilities] — the owner's-upkeep
 * countdown that removes a time counter, and the trigger that plays the card for free when the
 * last is gone.
 *
 * Stripped when the card leaves exile by a non-cast path and when it leaves the battlefield.
 */
@Serializable
data object SuspendedComponent : Component

/**
 * Marks an exiled card as a Paradigm spell (Secrets of Strixhaven). Attached as a Paradigm spell
 * lands in exile on its own resolution. While present on an exiled card,
 * [com.wingedsheep.engine.event.TriggerAbilityResolver] grants it
 * [com.wingedsheep.sdk.scripting.Paradigm.recastAbility] — the precombat-main trigger that lets the
 * owner cast a free *copy* of the card each turn. The marker's presence is the gate: a Lesson exiled
 * by some other effect (graveyard hate, opponent removal) carries no marker and so never recurs.
 *
 * Stripped when the card leaves exile by a non-cast path and when it leaves the battlefield.
 */
@Serializable
data object ParadigmComponent : Component

/**
 * Cipher (CR 702.99b): this exiled card is encoded on [creatureId]. [cardObject] is the card's own
 * object as it entered exile, so the encoding ends the moment the card leaves exile — even if it
 * later comes back to exile under the same entity id, it is a new object (CR 400.7) and the stale
 * marker no longer matches. The creature leaving the battlefield ends it through the grant store:
 * its granted cipher trigger is dropped with the creature's other object grants.
 *
 * Written by the spell-resolution path when a cipher spell finishes resolving with a chosen
 * creature ([com.wingedsheep.engine.state.components.stack.CipherEncodeChoiceComponent]); read by
 * [com.wingedsheep.engine.mechanics.durations.GrantDurationGate] for
 * [com.wingedsheep.sdk.scripting.Duration.WhileSourceEncodedOnAffected].
 */
@Serializable
data class EncodedOnComponent(
    val creatureId: EntityId,
    val cardObject: com.wingedsheep.engine.state.ObjectRef
) : Component

/**
 * Records the mana colors spent to cast this permanent.
 * Used by mana-spent-gated trigger conditions (e.g., "if {W}{W} was spent to cast it").
 * Stripped when the permanent leaves the battlefield.
 */
@Serializable
data class CastRecordComponent(
    val whiteSpent: Int = 0,
    val blueSpent: Int = 0,
    val blackSpent: Int = 0,
    val redSpent: Int = 0,
    val greenSpent: Int = 0,
    val colorlessSpent: Int = 0,
    /**
     * Producing-source subtype → count of mana carrying that subtype spent to cast this permanent.
     * Snapshotted from [com.wingedsheep.engine.state.components.stack.SpellOnStackComponent.manaSpentBySubtype]
     * when the spell resolved, so an enters-the-battlefield payoff (Bat Colony's "a Bat for each mana
     * from a Cave spent to cast it") can read it after the spell object is gone. See [ManaSpentReader].
     */
    val manaSpentBySubtype: Map<com.wingedsheep.sdk.core.Subtype, Int> = emptyMap(),
    /** Producing-source card type → count of mana carrying it spent to cast this permanent. */
    val manaSpentByCardType: Map<com.wingedsheep.sdk.core.CardType, Int> = emptyMap(),
    /** Mana from snow sources spent to cast this permanent ("{S} spent", CR 107.4h). */
    val snowSpent: Int = 0
) : Component

/**
 * Marks a permanent so that if it would leave the battlefield, it is exiled instead.
 * Used by Kheru Lich Lord, Whip of Erebos, Sneak Attack, and similar reanimation effects.
 */
@Serializable
data object ExileOnLeaveBattlefieldComponent : Component

/**
 * Records that this permanent entered the battlefield via a tracked ability of a
 * specific source permanent. Used to satisfy "if it wasn't put onto the battlefield
 * with this ability" anti-loop clauses (e.g., Kodama of the East Tree).
 *
 * Set by `MoveCollectionEffect` when the executor is configured to tag the move with
 * the resolving ability's source. Read by [com.wingedsheep.sdk.scripting.conditions.Condition.TriggeringEntityWasNotPutByThisSource]
 * at trigger-evaluation time. The component is cleared on every subsequent move to the
 * battlefield (so a permanent that left and re-entered via a different path starts
 * clean).
 */
@Serializable
data class EnteredViaAbilityComponent(val sourceId: EntityId) : Component

/**
 * Tracks the current level of a Class enchantment (Rule 716).
 * Added when a Class enters the battlefield (starts at level 1).
 * Level advances when the player pays the level-up cost.
 */
@Serializable
data class ClassLevelComponent(
    val currentLevel: Int = 1
) : Component {
    fun withLevelUp(): ClassLevelComponent = copy(currentLevel = currentLevel + 1)
}

/**
 * Tracks Saga state: which chapters have already triggered.
 * Added when a Saga enters the battlefield.
 */
@Serializable
data class SagaComponent(
    val triggeredChapters: Set<Int> = emptySet()
) : Component {
    fun withChapterTriggered(chapter: Int): SagaComponent =
        copy(triggeredChapters = triggeredChapters + chapter)
}

/**
 * Tracks creature types "noted" by a permanent — the set of types this permanent's effects
 * have recorded so far. Generic enough to serve any "note a creature type for this <permanent>"
 * card: Long List of the Ents (LTR Saga that notes a different type each chapter), conspiracy-
 * like remembered-type cards, and any future "remembered name / type" tracking.
 *
 * Lives on the source permanent's container, so multiple noting permanents on the same battlefield
 * keep independent sets. The component is implicitly cleared when the permanent leaves play: per
 * CR 400.7, a permanent that moves zones becomes a new object with no memory of its previous
 * existence, so the component vanishes with the old entity and no LTB handler is needed.
 *
 * Created on demand by the [com.wingedsheep.engine.handlers.continuations] resumer for
 * `NoteCreatureTypeEffect`; consumers read it via `state.getEntity(sourceId)?.get<NotedCreatureTypesComponent>()`
 * to enumerate which types are already noted (for dedup in the choice UI).
 */
@Serializable
data class NotedCreatureTypesComponent(
    val types: Set<String> = emptySet(),
    /**
     * The player who made these notes secretly, or null when they are public information.
     *
     * Set by `NoteCreatureTypeEffect(secret = true)` — the hidden-agenda shape (CR 702.106a-b)
     * applied to a permanent: A Killer Among Us's "Then secretly choose Human, Merfolk, or Goblin".
     * Two things key off it and nothing else does:
     *  - the client view shows the noted types only to this player (`ClientStateTransformer`); and
     *  - only this player can pay [com.wingedsheep.sdk.scripting.costs.CostAtom.RevealNotedCreatureType],
     *    so a player who gains control of the permanent can't activate an ability that reveals a
     *    choice they never saw.
     *
     * Paying that cost publishes the note by clearing this field; the types themselves don't move.
     * It holds the *chooser*, not the controller, exactly because those two can come apart.
     */
    val secretTo: EntityId? = null
) : Component {
    fun withAdded(type: String): NotedCreatureTypesComponent =
        copy(types = types + type)

    /** Whether [playerId] may see these notes — everyone, unless they were made secretly. */
    fun isVisibleTo(playerId: EntityId): Boolean = secretTo == null || secretTo == playerId
}

/**
 * The keyword a counter of this kind gives the object it is on (CR 122.1b), as the projected keyword
 * string; null for a kind that gives none. A decayed counter gives Decayed (CR 702.147a), whose
 * "can't block" half the projection reads off the keyword like any other source of it.
 */
val CounterType.grantedKeyword: String?
    get() = KEYWORD_COUNTER_MAP[this] ?: name.takeIf { it.startsWith("HEXPROOF_FROM_") }

private val KEYWORD_COUNTER_MAP = mapOf(
    CounterType.FLYING to Keyword.FLYING.name,
    CounterType.FIRST_STRIKE to Keyword.FIRST_STRIKE.name,
    CounterType.DOUBLE_STRIKE to Keyword.DOUBLE_STRIKE.name,
    CounterType.VIGILANCE to Keyword.VIGILANCE.name,
    CounterType.LIFELINK to Keyword.LIFELINK.name,
    CounterType.INDESTRUCTIBLE to Keyword.INDESTRUCTIBLE.name,
    CounterType.DEATHTOUCH to Keyword.DEATHTOUCH.name,
    CounterType.TRAMPLE to Keyword.TRAMPLE.name,
    CounterType.HEXPROOF to Keyword.HEXPROOF.name,
    CounterType.REACH to Keyword.REACH.name,
    CounterType.HASTE to Keyword.HASTE.name,
    CounterType.MENACE to Keyword.MENACE.name,
    CounterType.EXALTED to Keyword.EXALTED.name,
    CounterType.SHADOW to Keyword.SHADOW.name,
    CounterType.DECAYED to Keyword.DECAYED.name
)

/**
 * Counters on a permanent.
 */
@Serializable
data class CountersComponent(
    val counters: Map<CounterType, Int> = emptyMap(),
    /** When the latest counter of each kind that gives a keyword was put on (CR 613.7c). */
    val timestamps: Map<CounterType, Long> = emptyMap()
) : Component {
    fun getCount(type: CounterType): Int = counters[type] ?: 0

    /** A stat counter modifies a creature card in other zones as well as on the battlefield. */
    fun statDelta(isPower: Boolean): Int = counters.entries.sumOf { (type, count) ->
        val delta = type.ptDelta
        if (delta == null) 0 else count * (if (isPower) delta.first else delta.second)
    }

    /**
     * [at] is the timestamp of a counter that gives a keyword, which it shares with the others of its
     * kind (CR 613.7c). Put counters on through [com.wingedsheep.engine.state.GameState.addCounters],
     * which supplies it; without one, they count as having been there as long as the permanent.
     */
    fun withAdded(type: CounterType, amount: Int, at: Long? = null): CountersComponent {
        val current = getCount(type)
        // Saturating add: doubling a near-billion-counter permanent must clamp, never wrap to a
        // negative `Int` (which would corrupt state silently). See GameLimits.
        return CountersComponent(
            counters + (type to com.wingedsheep.engine.core.GameLimits.addClamped(current, amount)),
            if (at == null || type.grantedKeyword == null) timestamps else timestamps + (type to at)
        )
    }

    fun withRemoved(type: CounterType, amount: Int): CountersComponent {
        val current = getCount(type)
        val newCount = (current - amount).coerceAtLeast(0)
        return if (newCount == 0) {
            CountersComponent(counters - type, timestamps - type)
        } else {
            copy(counters = counters + (type to newCount))
        }
    }

    /**
     * Set counters to a specific value.
     * Used for planeswalkers entering the battlefield with starting loyalty.
     */
    fun withCounters(type: CounterType, amount: Int): CountersComponent {
        return if (amount <= 0) {
            CountersComponent(counters - type, timestamps - type)
        } else {
            copy(counters = counters + (type to amount))
        }
    }
}

/**
 * The player designated as this battle's protector (CR 310.9).
 *
 * A battle's protector — not its controller — is the defending player for every rule and effect
 * that refers to one while the battle is being attacked (CR 310.9d), may never attack it, and is
 * the only player who may block creatures attacking it (CR 310.9b/c).
 *
 * Assigned and repaired as a state-based action by
 * [com.wingedsheep.engine.mechanics.sba.permanent.BattleProtectorCheck] (CR 704.5x/y), and read
 * through [com.wingedsheep.engine.mechanics.battle.Battles.protectorOf]. Absent until that check
 * runs, and on any non-battle permanent.
 */
@Serializable
data class ProtectorComponent(
    val playerId: EntityId
) : Component

/**
 * A Siege whose last defense counter was just removed *outside* the stack — i.e. by damage
 * (CR 310.6), the one path that empties a battle without a resolving spell or ability.
 *
 * This is the "has triggered but has not yet been put on the stack" window of CR 704.5v. Combat
 * damage is applied and state-based actions run *within the same engine action*, before the turn's
 * trigger-detection pass gets to see the damage events — so without this marker
 * [com.wingedsheep.engine.mechanics.sba.permanent.BattleDefenseCheck] would bin a Siege killed in
 * combat a moment before its own defeat trigger (CR 310.12b) could exile it, and the back face
 * would never be cast. Damage dealt by a *resolving* spell needs no marker: triggers from that
 * resolution are already detected before the next SBA pass.
 *
 * The marker lasts until the Settler's trigger-detection pass: `BattleDefenseCheck` reads it but
 * never clears it (an SBA pass can loop several times inside the combat damage step), and the
 * Settler removes it once triggers are queued ([com.wingedsheep.engine.mechanics.battle.Battles.disarmDefeatTriggers]).
 * From then on the queued defeat trigger is what spares the Siege; if none materialised (the
 * permanent stopped being a Siege) the next check puts the battle into its owner's graveyard. A Siege
 * that never had a defense counter is never marked, which is what makes the "you won't exile it or
 * cast the other face" ruling fall out.
 */
@Serializable
data object DefeatTriggerArmedComponent : Component

/**
 * Damage marked on a creature (cleared at cleanup).
 */
@Serializable
data class DamageComponent(
    val amount: Int,
    val deathtouchDamageReceived: Boolean = false,
    // Keep the common single hit allocation-free beyond the damage component itself. The
    // breakdown belongs to marked damage: healing clears it while turn damage history remains.
    val singleSource: ObjectRef? = null,
    val multipleSources: List<Pair<ObjectRef?, Int>> = emptyList()
) : Component {
    fun mark(source: ObjectRef?, points: Int, deathtouch: Boolean): DamageComponent {
        val touched = deathtouchDamageReceived || deathtouch
        if (amount == 0 || (multipleSources.isEmpty() && source != null && source == singleSource)) {
            return DamageComponent(amount + points, touched, source)
        }
        val marks = multipleSources.ifEmpty { listOf(singleSource to amount) }
        val updated = if (source != null && marks.any { it.first == source }) {
            marks.map { if (it.first == source) source to (it.second + points) else it }
        } else marks + (source to points)
        return DamageComponent(amount + points, touched, multipleSources = updated)
    }

    fun mostFromOneSource(): Int = multipleSources.maxOfOrNull { it.second } ?: amount
}

/**
 * Aura/Equipment attachment.
 */
@Serializable
data class AttachedToComponent(
    val targetId: EntityId
) : Component

/**
 * A permanent that has just transformed into a face with
 * [com.wingedsheep.sdk.scripting.AttachToPlayerAsTransforms] ("As this permanent transforms into
 * Curse of Leeches, attach it to a player") and is waiting for its controller to choose that player.
 * The choice belongs to the transform itself (CR 712.20), so it is made before anything else can see
 * the Aura unattached: at the end of the untap step for a day/night transform, or by the first
 * state-based action pass otherwise — both through
 * `com.wingedsheep.engine.handlers.effects.permanent.attachments.TransformAttachToPlayer`. The CR
 * 704.5m check leaves an Aura carrying it alone. Set and cleared by `flipDfcInPlace`; stripped when
 * the permanent leaves the battlefield.
 */
@Serializable
data object PendingTransformAttachComponent : Component

/**
 * A permanent that has just transformed into a face with
 * [com.wingedsheep.sdk.scripting.BecomesCopyAsTransforms] ("As this creature transforms into Olag,
 * Ludevic's Hubris, it becomes a copy of a creature card exiled with it …") and is waiting for the
 * copy to be made. The copy belongs to the transform itself (CR 712.20); it is made by the first
 * state-based action pass after the flip, through
 * `com.wingedsheep.engine.handlers.effects.permanent.types.TransformCopy`. Set and cleared by
 * `flipDfcInPlace`; stripped when the permanent leaves the battlefield.
 */
@Serializable
data object PendingTransformCopyComponent : Component

/**
 * The enchant ability an Aura *gained* in place of its printed one — "it loses 'enchant creature
 * card in a graveyard' and gains 'enchant creature put onto the battlefield with this Aura'"
 * (Animate Dead), set by `EnchantPutOntoBattlefieldEffect`. While present it is the Aura's whole
 * enchant restriction (CR 303.4c): the Aura may enchant only one of [hosts] — each pinned to the
 * object it was when it was put onto the battlefield, so one that leaves and returns is a new object
 * it can't enchant (CR 400.7) — and only while that object matches [filter]. The printed
 * `auraTarget` is no longer consulted. A battlefield-scoped characteristic of this object, so it is
 * stripped when the Aura leaves the battlefield.
 *
 * [hosts] null is an enchant ability naming no particular objects — "It's an Aura enchantment with
 * enchant Forest you control" (`PutOntoBattlefieldAsAuraEffect`, Harold and Bob): any permanent
 * matching [filter] may be enchanted.
 */
@Serializable
data class GainedEnchantRestrictionComponent(
    val filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
    val hosts: Set<com.wingedsheep.engine.state.ObjectRef>? = null,
    val endCost: com.wingedsheep.sdk.core.ManaCost? = null,
    val retypeEffects: Set<EntityId> = emptySet(),
    val lostAbility: com.wingedsheep.sdk.scripting.AbilityId? = null
) : Component

/**
 * Tracks what is attached to this permanent.
 */
@Serializable
data class AttachmentsComponent(
    val attachedIds: List<EntityId>
) : Component

/**
 * Transient marker placed on an Aura/Equipment whose host left the battlefield (CR 400.7 new
 * object; 704.5m sends the Aura to the graveyard, 704.5n unattaches the Equipment).
 *
 * The host object the attachment was attached to ceased to exist the moment it left, so the
 * attachment must become unattached (Equipment) or be put into the graveyard (Aura) — even when a
 * blink returns a *same-id* object (e.g. Meneldor, Swift Savior exiling and returning a creature):
 * the returning permanent is a new object, so the old attachment is no longer legal.
 *
 * This marker exists because the unattached-permanents state-based action keys off the host's
 * EntityId, which `ZoneTransitionService.moveToZone` reuses across a zone round-trip — leaving the
 * SBA unable to tell that the host left and came back. It is set at leave-time (so it does NOT
 * disturb the live `aurasByTarget` index that `AttachmentTriggerDetector` reads for ATTACHED-binding
 * "when equipped creature dies/leaves" triggers like Forebears Blade, which is why the attachment
 * itself must not be cleared eagerly) and consumed by [UnattachedAurasCheck], which runs after
 * triggers are detected. [stripBattlefieldComponents] clears it so a returning object never carries
 * a stale marker.
 */
@Serializable
data class AttachmentHostLeftComponent(
    val lastKnownHostId: EntityId,
    /** The host as it last existed, so the attachment can name it once it has left too (CR 608.2h). */
    val hostSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
) : Component

/**
 * The [EntitySnapshot] captured when this entity most recently left the battlefield, carried on
 * the card entity itself so resolution-time reads that outlive the permanent — "Destroy target
 * creature. Its controller creates two Map tokens." — can use last-known information (CR 608.2h:
 * an effect that needs information from an object it moved out of the expected zone uses the
 * object's last known information).
 *
 * Set by [ZoneTransitionService.moveToZone] on every battlefield exit (the same snapshot that
 * rides on [com.wingedsheep.engine.core.ZoneChangeEvent.lastKnown]) and stripped again on the
 * entity's next zone change — a later move makes a new object (CR 400.7), so the old battlefield
 * incarnation's information must not leak past it. While the component is present, controller
 * reads fall back to [EntitySnapshot.controllerId] before the owner, so a Threaten-stolen
 * permanent destroyed by an effect credits its controller-at-death, not its owner.
 */
@Serializable
data class LastKnownPermanentComponent(
    val snapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot
) : Component

/**
 * Permanent entered the battlefield this turn.
 */
@Serializable
data object EnteredThisTurnComponent : Component

/**
 * The turn ([turn] = `GameState.turnNumber`) this permanent entered the battlefield, for entries
 * before the current turn. `TurnManager.startTurn` stamps it from [EnteredThisTurnComponent] as each
 * turn ends — so every entry path that sets the marker is covered — and it is stripped when the
 * permanent leaves the battlefield (CR 400.7). Read through
 * `PermanentEntryTracker.enteredOnTurn`, which answers the current turn from the marker. Backs
 * `StatePredicate.EnteredSinceYourLastTurnEnded` (Premature Burial).
 */
@Serializable
data class EnteredOnTurnComponent(val turn: Int) : Component

/**
 * Permanent was exerted (CR 701.43a) — it won't untap during its controller's next untap step.
 *
 * Unlike a stun counter (CR 122.1d), which is only consumed when it actually prevents an untap,
 * this marker is unconditionally cleared the next time its controller's untap step is processed
 * — whether or not the permanent was tapped at the time (2024-06-07 ruling: "If an exerted
 * permanent is already untapped during your next untap step ... exert's effect ... expires
 * without having done anything"). See [BeginningPhaseManager]'s untap-step handling, which both
 * skips untapping an exerted permanent and clears this marker every untap step regardless.
 * Exerting an already-exerted permanent again before the next untap step is a no-op (701.43b) —
 * `with(ExertedComponent)` on an already-exerted entity doesn't create a second marker to track.
 */
@Serializable
data object ExertedComponent : Component

/**
 * Permanent was exerted at some point this turn (CR 701.43a), by any means — an attack's exert
 * (CR 701.43d) or an activated ability's exert cost. Unlike [ExertedComponent], which lives until
 * its controller's next untap step, this is cleared at cleanup. Backs the "If this creature hasn't
 * been exerted this turn" gate of [com.wingedsheep.sdk.scripting.ExertAsItAttacks] (Combat Celebrant).
 */
@Serializable
data object ExertedThisTurnComponent : Component

/**
 * Stores replacement effects on a permanent (e.g., Daunting Defender's damage prevention).
 * These are static replacement effects that are continuously active while the permanent
 * is on the battlefield, as opposed to one-shot floating effect shields.
 */
@Serializable
data class ReplacementEffectSourceComponent(
    val replacementEffects: List<ReplacementEffect>
) : Component

/**
 * The permanent's layer-system timestamp (CR 613.7d): the continuous effects its static
 * abilities generate sort by it (CR 613.7a). Stamped on battlefield entry together with
 * [BattlefieldEntryTimestampComponent] and renewed by
 * [com.wingedsheep.engine.mechanics.layers.LayerTimestamps] when the permanent becomes attached,
 * turns face up or down, or transforms (CR 613.7e–g); stripped on leave. The two stay separate
 * because the entry stamp identifies the battlefield *object* (CR 400.7) and must not move on
 * those renewals. [com.wingedsheep.engine.mechanics.layers.StateProjector] falls back to the
 * current [com.wingedsheep.engine.state.GameState.timestamp] for a permanent that never went
 * through an entry (a test fixture placing it directly).
 */
@Serializable
data class TimestampComponent(
    val timestamp: Long
) : Component

/**
 * The value of [com.wingedsheep.engine.state.GameState.timestamp] when this permanent
 * entered the battlefield. Identifies the battlefield *object* (CR 400.7): entity ids
 * survive zone round-trips in this engine, so a delayed trigger that tracks a specific
 * permanent (CR 603.7c — e.g. warp's "exile it at the beginning of the next end step")
 * compares this stamp to detect that the entity left and returned as a new object.
 * Stamped by [com.wingedsheep.engine.handlers.effects.PermanentEntryTracker.record] on
 * every battlefield entry (which then ticks the global timestamp, so every entry stamp
 * is unique); stripped on leave. Sibling of [TimestampComponent] — see its note on why
 * the two aren't unified.
 *
 * [simultaneousEntryGroup] is the opaque group shared by every permanent that entered in the
 * same simultaneous event (a mass return or batch put-onto-battlefield); `null` for a lone entry.
 * The stamps still differ inside a group, so it is the only way to tell that those permanents
 * have been on the battlefield for the same amount of time (the world rule's tie, CR 704.5k).
 */
@Serializable
data class BattlefieldEntryTimestampComponent(
    val timestamp: Long,
    val simultaneousEntryGroup: String? = null
) : Component

/**
 * Tracks which activated abilities have been activated this turn.
 * Used for "Activate only once each turn" restrictions and planeswalker loyalty abilities (Rule 606.3).
 * Cleared at end of turn by TurnManager.
 */
@Serializable
data class AbilityActivatedThisTurnComponent(
    val abilityIds: Set<AbilityId> = emptySet(),
    val loyaltyActivationCount: Int = 0,
    /**
     * How many times each ability was activated this turn. Used by
     * [com.wingedsheep.sdk.scripting.ActivationRestriction.MaxPerTurn] (e.g. Phyrexian
     * Battleflies' "Activate no more than twice each turn"). Distinct from [abilityIds],
     * which only records whether an ability was activated at all (once-per-turn).
     */
    val activationCounts: Map<AbilityId, Int> = emptyMap(),
    /**
     * Whether *any* activated ability of this permanent was activated this turn, restricted or
     * not — the "planeswalker that was activated this turn" of Cut Short. Stamped on every
     * activation, unlike [abilityIds], which only records abilities whose restrictions need it.
     */
    val anyActivated: Boolean = false,
    /**
     * This planeswalker's own loyalty-activation allowance for the turn, raised by a one-shot
     * grant ("you may activate loyalty abilities of Kaito twice this turn rather than only once").
     * Not additive — a second grant of "twice" still means twice — and it lives on this
     * turn-scoped tracker, so it lapses at cleanup and when the permanent changes zones.
     */
    val loyaltyActivationLimit: Int = 1,
    /** Extra activations of one ability for one player. Each grant is additive. */
    val remainingLoyaltyUses: Map<EntityId, Map<AbilityId, Int>> = emptyMap(),
    val restrictedLoyaltyUsesSpent: Int = 0
) : Component {
    fun withAnyActivated(): AbilityActivatedThisTurnComponent =
        if (anyActivated) this else copy(anyActivated = true)

    fun withActivated(abilityId: AbilityId): AbilityActivatedThisTurnComponent =
        copy(
            abilityIds = abilityIds + abilityId,
            activationCounts = activationCounts + (abilityId to (activationCounts[abilityId] ?: 0) + 1)
        )

    fun hasActivated(abilityId: AbilityId): Boolean = abilityId in abilityIds

    /** Number of times [abilityId] has been activated this turn. */
    fun activationCount(abilityId: AbilityId): Int = activationCounts[abilityId] ?: 0

    private fun remainingUses(player: EntityId, ability: AbilityId): Int =
        remainingLoyaltyUses[player]?.get(ability) ?: 0

    fun withAdditionalUses(player: EntityId, ability: AbilityId, extra: Int): AbilityActivatedThisTurnComponent {
        val uses = remainingLoyaltyUses[player].orEmpty() + (ability to remainingUses(player, ability) + extra)
        return copy(remainingLoyaltyUses = remainingLoyaltyUses + (player to uses))
    }

    fun withLoyaltyActivated(player: EntityId, ability: AbilityId): AbilityActivatedThisTurnComponent {
        val updated = copy(loyaltyActivationCount = loyaltyActivationCount + 1)
        // Spend ability-specific permissions first, preserving the general allowance.
        return if (remainingUses(player, ability) == 0) updated else updated
            .withAdditionalUses(player, ability, -1)
            .copy(restrictedLoyaltyUsesSpent = restrictedLoyaltyUsesSpent + 1)
    }

    /** Raise this permanent's per-turn loyalty allowance to at least [limit] (never lowers it). */
    fun withLoyaltyActivationLimitAtLeast(limit: Int): AbilityActivatedThisTurnComponent =
        if (limit <= loyaltyActivationLimit) this else copy(loyaltyActivationLimit = limit)

    /**
     * The effective per-turn loyalty allowance: the larger of the controller-wide maximum
     * (Oath of Teferi) and this permanent's own [loyaltyActivationLimit] — the two don't stack,
     * each says "twice rather than only once" — plus the allowance's additive extra activations
     * (The Chain Veil), which do.
     */
    fun effectiveLoyaltyLimit(allowance: LoyaltyAllowance): Int =
        maxOf(allowance.maximum, loyaltyActivationLimit) + allowance.additional

    /** @return true if the loyalty activation limit has been reached under [allowance]. */
    fun hasReachedLoyaltyLimit(allowance: LoyaltyAllowance, player: EntityId, ability: AbilityId): Boolean =
        loyaltyActivationCount - restrictedLoyaltyUsesSpent >= effectiveLoyaltyLimit(allowance) &&
            remainingUses(player, ability) == 0
}

/**
 * The loyalty activations a controller's permissions allow one planeswalker this turn (CR 606.3):
 * [maximum] is the largest "N times rather than only once" allowance (never summed), [additional]
 * the sum of "one more time" grants (The Chain Veil) added on top of it.
 */
data class LoyaltyAllowance(val maximum: Int = 1, val additional: Int = 0)

/**
 * Tracks which activated abilities have been activated ever (not cleared at end of turn).
 * Used for "Activate only once" restrictions (e.g., Thought Shucker).
 * NOT cleared at end of turn — persists for the permanent's lifetime.
 */
@Serializable
data class AbilityActivatedEverComponent(
    val abilityIds: Set<AbilityId> = emptySet(),
    /**
     * How many times each ability has been activated over this object's lifetime. A plain `Once`
     * restriction only needs the yes/no [abilityIds] answer, but a permission that *raises* the
     * limit rather than waiving it —
     * [com.wingedsheep.sdk.scripting.ExtraOnceOnlyActivations] with a non-null
     * `extraActivations`, i.e. Wonder Man's "can be activated an additional time" — has to compare
     * against a count. The this-turn sibling above carries the same pair for the same reason.
     */
    val activationCounts: Map<AbilityId, Int> = emptyMap()
) : Component {
    fun withActivated(abilityId: AbilityId): AbilityActivatedEverComponent =
        copy(
            abilityIds = abilityIds + abilityId,
            activationCounts = activationCounts + (abilityId to activationCount(abilityId) + 1)
        )

    fun hasActivated(abilityId: AbilityId): Boolean = abilityId in abilityIds

    /**
     * Number of times [abilityId] has been activated over this object's lifetime. Falls back to
     * [abilityIds] membership so a state serialized before [activationCounts] existed still reports
     * at least one activation for an ability it recorded.
     *
     * That fallback is load-bearing, not a dead branch: live `GameState` is persisted whole (see
     * `RedisGameRepository` / `PersistentGameSession.gameState`), so a game in flight across the
     * deploy that added [activationCounts] is restored with the map empty and only [abilityIds]
     * populated. Without the fallback every already-spent once-only ability in that game would
     * re-arm itself. The this-turn sibling above needs no such fallback because its memory is
     * cleared at end of turn, so a restored old state self-heals within one turn — which is why
     * only this component carries it.
     */
    fun activationCount(abilityId: AbilityId): Int =
        activationCounts[abilityId] ?: if (abilityId in abilityIds) 1 else 0
}

/**
 * Tracks which modes of a modal effect this permanent has already chosen, for
 * "choose one that hasn't been chosen" effects (e.g., Gandalf the Grey). Keyed by
 * the original mode index in the source's [com.wingedsheep.sdk.scripting.effects.ModalEffect].
 *
 * NOT cleared at end of turn — the memory persists for as long as the permanent
 * remains the same object on the battlefield (it resets when the permanent leaves
 * and returns as a new object).
 */
@Serializable
data class ChosenModesEverComponent(
    val modeIndices: Set<Int> = emptySet()
) : Component {
    fun withChosen(modeIndex: Int): ChosenModesEverComponent =
        copy(modeIndices = modeIndices + modeIndex)

    fun hasChosen(modeIndex: Int): Boolean = modeIndex in modeIndices
}

/**
 * Tracks which modes of a modal effect this permanent has already chosen **this turn**, for
 * "choose one that hasn't been chosen this turn" effects (e.g., Breeches, Eager Pillager).
 * Keyed by the original mode index in the source's
 * [com.wingedsheep.sdk.scripting.effects.ModalEffect].
 *
 * The turn-scoped sibling of [ChosenModesEverComponent]: cleared at end of turn by
 * CleanupPhaseManager, so every mode becomes available again next turn. Keyed to the source
 * object, so two copies of the same source track their chosen modes independently.
 */
@Serializable
data class ChosenModesThisTurnComponent(
    val modeIndices: Set<Int> = emptySet()
) : Component {
    fun withChosen(modeIndex: Int): ChosenModesThisTurnComponent =
        copy(modeIndices = modeIndices + modeIndex)

    fun hasChosen(modeIndex: Int): Boolean = modeIndex in modeIndices
}

/**
 * Counts how many times each capped triggered ability has fired this turn, for the per-turn trigger
 * caps — "This ability triggers only once each turn" (Scavenger's Talent, `oncePerTurn`) and "…only
 * twice each turn" (Nadu, Winged Wisdom, `triggersPerTurn`).
 * Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data class TriggeredAbilityFiredThisTurnComponent(
    val counts: Map<AbilityId, Int> = emptyMap()
) : Component {
    fun withFired(abilityId: AbilityId): TriggeredAbilityFiredThisTurnComponent =
        copy(counts = counts + (abilityId to timesFired(abilityId) + 1))

    fun timesFired(abilityId: AbilityId): Int = counts[abilityId] ?: 0
}

/**
 * Stored on the player who took the action (CR 603.2h). Pending triggers still share that
 * player's use after the source leaves, even when a new permanent occupies the same card slot.
 */
@Serializable
data class TriggeredAbilityEffectAppliedThisTurnComponent(
    val uses: Set<Pair<ObjectRef, AbilityId>> = emptySet()
) : Component {
    fun withApplied(source: ObjectRef, abilityId: AbilityId): TriggeredAbilityEffectAppliedThisTurnComponent =
        copy(uses = uses + (source to abilityId))

    fun hasApplied(source: ObjectRef, abilityId: AbilityId): Boolean = (source to abilityId) in uses
}

/**
 * Tracks which triggered abilities have fired over this permanent's lifetime on the battlefield,
 * for "This ability triggers only once" restrictions (e.g. Acrobatic Cheerleader).
 * Unlike [TriggeredAbilityFiredThisTurnComponent] this is NOT cleared at end of turn — it persists
 * for as long as the permanent stays on the battlefield. It lives on the entity, so it is dropped
 * automatically when the permanent leaves (the permanent re-enters as a new game object, which
 * triggers afresh).
 */
@Serializable
data class TriggeredAbilityFiredEverComponent(
    val abilityIds: Set<AbilityId> = emptySet()
) : Component {
    fun withFired(abilityId: AbilityId): TriggeredAbilityFiredEverComponent =
        copy(abilityIds = abilityIds + abilityId)

    fun hasFired(abilityId: AbilityId): Boolean = abilityId in abilityIds
}

/**
 * Tracks how many times abilities on this permanent have resolved this turn.
 * Used for cards like Harvestrite Host: "if this is the second time this ability has resolved this turn."
 * Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data class AbilityResolutionCountThisTurnComponent(
    val count: Int = 0
) : Component {
    fun incremented(): AbilityResolutionCountThisTurnComponent = copy(count = count + 1)
}

/**
 * Marks an attachment source that has already offered its token creation replacement
 * this turn. Used by ReplaceTokenCreationWithCopy (Mirrormind Crown,
 * Moonlit Meditation) to enforce "first time each turn".
 * Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data object TokenReplacementOfferedThisTurnComponent : Component

/**
 * Tracks which controllers have targeted this permanent with spells or abilities this turn.
 * Used for Valiant triggers: "for the first time each turn".
 * Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data class TargetedByControllerThisTurnComponent(
    val controllerIds: Set<EntityId> = emptySet()
) : Component {
    fun withController(controllerId: EntityId): TargetedByControllerThisTurnComponent =
        copy(controllerIds = controllerIds + controllerId)

    fun hasBeenTargetedBy(controllerId: EntityId): Boolean = controllerId in controllerIds
}

/**
 * Marks a permanent that has had one or more counters put on it already this turn.
 * Used for "the first time counters have been put on that creature this turn" intervening-if
 * triggers (e.g. Stalwart Successor). Set the first time any counter lands on the permanent
 * (see DamageUtils.markCounterPlacedOnCreature), read to compute the per-event "first this turn"
 * flag, and cleared at end of turn by CleanupPhaseManager.
 *
 * Mere *presence* answers "did anything land here this turn"; the two sets narrow that by the two
 * axes printed cards actually use. Beast, Erudite Aerialist wants both — "as long as you've put one
 * or more **+1/+1** counters on Beast this turn" is scoped to a counter kind *and* to a placer.
 * Both are recorded at placement time, so they survive the counters later being removed.
 */
@Serializable
data class ReceivedCountersThisTurnComponent(
    /**
     * Counter types placed here this turn, by anyone. Non-empty whenever this component exists:
     * every placement records a kind, which is what lets the any-kind reading of
     * `StatePredicate.ReceivedCounterThisTurn` be `counterTypes.isNotEmpty()` instead of a separate
     * marker-presence test that the by-controller axis could not mirror.
     */
    val counterTypes: Set<CounterType> = emptySet(),
    /**
     * The subset of [counterTypes] placed by this permanent's own controller (as of the placement).
     * "You've put …" reads this; "counters would be put …" reads [counterTypes].
     */
    val typesFromController: Set<CounterType> = emptySet()
) : Component {
    fun with(counterType: CounterType, byController: Boolean): ReceivedCountersThisTurnComponent {
        return copy(
            counterTypes = counterTypes + counterType,
            typesFromController =
                if (byController) typesFromController + counterType else typesFromController
        )
    }
}

/**
 * Tracks which creatures this entity dealt damage to this turn.
 * Used for triggers like Soul Collector: "Whenever a creature dealt damage by Soul Collector this turn dies..."
 * Cleared at end of turn by TurnManager.
 */
@Serializable
data class DamageDealtToCreaturesThisTurnComponent(
    val creatureIds: Set<EntityId> = emptySet()
) : Component {
    fun withCreature(creatureId: EntityId): DamageDealtToCreaturesThisTurnComponent =
        copy(creatureIds = creatureIds + creatureId)
}

/**
 * Last-known snapshot of a source that dealt damage to the bearer this turn — captured at the
 * moment the damage was dealt (CR 608.2i / 603.10a). Holds just what a look-back source filter
 * needs ("dealt damage by a Spider you controlled", "a Giant, Wizard, or spell you controlled dealt
 * damage to it this turn"): the source's controller, card types, subtypes and name as they were
 * when it dealt the damage. Stored on the *damaged* creature or planeswalker so it survives a
 * source that died in the same combat.
 *
 * [sourceId] names the damaging object itself, so a "dealt damage by this creature" trigger on a
 * source that left the battlefield alongside its victim can still look back and find it (CR 603.10a).
 */
@Serializable
data class DamageSourceLki(
    val sourceControllerId: EntityId,
    val sourceId: EntityId? = null,
    val sourceSubtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
    val sourceWasCreature: Boolean = true,
    /**
     * The source's card types when it dealt the damage — for a resolving spell, the types it has on
     * the stack, so "a spell you controlled" (`InstantOrSorcery.youControl()`, the house reading of a
     * spell that deals damage) can be asked of the record (Aegar, the Freezing Flame).
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceCardTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceColors: Set<String> = emptySet(),
    /** The source's name when it dealt the damage; null for a nameless (face-down) source. */
    val sourceName: String? = null,
    /**
     * Whether the source was legendary when it dealt the damage — "dealt combat damage by a legendary
     * creature this turn" (Blitzball) asks it of a player's combat-damage-source record.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceWasLegendary: Boolean = false,
    /**
     * Total damage this source dealt to the bearer this turn — summed across hits by
     * [DamagedBySourcesThisTurnComponent.adding], read by `DynamicAmount.LastKnownDamageDealtToSource`.
     */
    val amount: Int = 0,
    /**
     * The rules object [sourceId] was when it dealt the damage (CR 400.7). A creature that left the
     * battlefield and came back is a new object, so "a creature dealt damage by *that creature*"
     * (Touch of Moonglove's delayed trigger) counts only the hits this object dealt.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sourceObject: com.wingedsheep.engine.state.ObjectRef? = null,
) {
    /** Was this damage dealt by [entityId] — and, when [obj] is known, by that very object? */
    fun dealtBy(entityId: EntityId, obj: com.wingedsheep.engine.state.ObjectRef?): Boolean =
        sourceId == entityId && (obj == null || sourceObject == null || sourceObject == obj)

    /**
     * Does this source, as it stood when it dealt the damage, match [filter]? "You" is [youId]. The
     * snapshot holds only controller, creature-ness, instant/sorcery-ness, legendary-ness, subtypes and name, so a
     * filter asking for anything else fails closed rather than matching every source. [filterSourceId]
     * is the permanent whose ability asks, and [filterSource] the object it was then, when that is known.
     */
    fun matches(
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        youId: EntityId,
        state: com.wingedsheep.engine.state.GameState,
        filterSourceId: EntityId? = null,
        filterSource: com.wingedsheep.engine.state.ObjectRef? = null,
    ): Boolean {
        for (predicate in filter.statePredicates) {
            // Commander designation stays with the card through zone changes (CR 903.3).
            // Use the controller in the damage record, even after a change of control.
            if (predicate == com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsCommander) {
                if (sourceId == null || state.getEntity(sourceId)
                        ?.has<com.wingedsheep.engine.state.components.identity.CommanderComponent>() != true) return false
                continue
            }
            // "By this creature": the object whose ability asks, even once it has left the battlefield.
            if (predicate == com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSource) {
                if (filterSourceId == null || !dealtBy(filterSourceId, filterSource ?: state.objectRef(filterSourceId))) return false
                continue
            }
            // "By enchanted creature" identifies the current host, even for hits before the
            // Aura was attached. Compare object references to exclude earlier battlefield visits.
            if (predicate != com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsAttachedToBySource) return false
            val host = state.getEntity(filterSourceId ?: return false)?.get<AttachedToComponent>()?.targetId ?: return false
            if (!dealtBy(host, state.objectRef(host))) return false
        }
        if (filter.anyOf.isNotEmpty() && filter.anyOf.none { matches(it, youId, state, filterSourceId, filterSource) }) return false
        if (!filter.cardPredicates.all(::matchesCard)) return false
        return when (filter.controllerPredicate) {
            null -> true
            com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByYou -> sourceControllerId == youId
            com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent -> state.areOpponents(sourceControllerId, youId)
            else -> false
        }
    }

    private fun matchesCard(predicate: com.wingedsheep.sdk.scripting.predicates.CardPredicate): Boolean = when (predicate) {
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsCreature -> sourceWasCreature
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsLegendary -> sourceWasLegendary
        is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasColor -> predicate.color.name in sourceColors
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsInstant ->
            com.wingedsheep.sdk.core.CardType.INSTANT in sourceCardTypes
        com.wingedsheep.sdk.scripting.predicates.CardPredicate.IsSorcery ->
            com.wingedsheep.sdk.core.CardType.SORCERY in sourceCardTypes
        is com.wingedsheep.sdk.scripting.predicates.CardPredicate.Or -> predicate.predicates.any(::matchesCard)
        // `or` wraps a multi-predicate branch (Creature.withSubtype(...)) in an And.
        is com.wingedsheep.sdk.scripting.predicates.CardPredicate.And -> predicate.predicates.all(::matchesCard)
        is com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtype -> predicate.subtype in sourceSubtypes
        is com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEquals ->
            com.wingedsheep.engine.mechanics.ObjectNames.share(predicate.name, sourceName)
        else -> false
    }
}

/**
 * Tracks the last-known snapshots of all sources that dealt damage to this creature or
 * planeswalker this turn. Read by observer death triggers of the form "whenever another creature dealt damage this turn by
 * [a source matching a filter] dies" (Shelob, Child of Ungoliant). Captured as last-known info on
 * the [com.wingedsheep.engine.core.ZoneChangeEvent] when the bearer leaves the battlefield, and
 * cleared at end of turn by [com.wingedsheep.engine.core.CleanupPhaseManager].
 */
@Serializable
data class DamagedBySourcesThisTurnComponent(
    val sources: Set<DamageSourceLki> = emptySet()
) : Component {
    /**
     * Record a hit. A source already on record (same snapshot, any amount) has [source]'s amount
     * added to its tally rather than gaining a second entry.
     */
    fun adding(source: DamageSourceLki): DamagedBySourcesThisTurnComponent {
        val key = source.copy(amount = 0)
        val existing = sources.firstOrNull { it.copy(amount = 0) == key }
            ?: return copy(sources = sources + source)
        return copy(sources = sources - existing + existing.copy(amount = existing.amount + source.amount))
    }

    /** Whether any recorded source matches [filter], "you" being [youId]. See [DamageSourceLki.matches]. */
    fun matchesAny(
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        youId: EntityId,
        state: com.wingedsheep.engine.state.GameState,
        filterSourceId: EntityId? = null,
    ): Boolean = sources.any { it.matches(filter, youId, state, filterSourceId) }
}

/**
 * Tracks damage dealt to this entity this turn, summed per source-controller player.
 * Used by Grothama-style LTB triggers: "each player draws cards equal to the damage
 * dealt to ~ this turn by sources they controlled." Captured as last-known info on
 * the [com.wingedsheep.engine.core.ZoneChangeEvent] when the bearer leaves the
 * battlefield. Cleared at end of turn by [com.wingedsheep.engine.core.CleanupPhaseManager].
 */
@Serializable
data class DamageDealtByPlayersThisTurnComponent(
    val perPlayer: Map<EntityId, Int> = emptyMap()
) : Component {
    fun adding(playerId: EntityId, amount: Int): DamageDealtByPlayersThisTurnComponent {
        if (amount <= 0) return this
        val current = perPlayer[playerId] ?: 0
        return copy(perPlayer = perPlayer + (playerId to (current + amount)))
    }
}

/**
 * Tracks which permanent types have been used for graveyard casting/playing this turn
 * from a permanent with MayPlayPermanentsFromGraveyard static ability (e.g., Muldrotha).
 * Stored on the Muldrotha entity itself so a new Muldrotha has a fresh set of permissions.
 * Cleared at end of turn by TurnManager.
 *
 * @property usedTypes Set of CardType names that have been used (e.g., "CREATURE", "ARTIFACT", "LAND")
 */
@Serializable
data class GraveyardPlayPermissionUsedComponent(
    val usedTypes: Set<String> = emptySet()
) : Component {
    fun withUsedType(typeName: String): GraveyardPlayPermissionUsedComponent =
        copy(usedTypes = usedTypes + typeName)

    fun hasUsedType(typeName: String): Boolean = typeName in usedTypes
}

/**
 * A marker component stamped on a permanent from one of its static abilities, carrying that
 * ability's "as long as …" gate. Almost all of these hand a *player-level* effect to the
 * permanent's controller — "you have shroud", "you can't lose the game", "opponents can't make you
 * sacrifice"; [CantBeTargetedByOpponentAbilitiesComponent] is the self-scoped exception.
 *
 * These grants are deliberately outside the Rule 613 layer system: they are stamped **once**, by
 * `StaticAbilityHandler` as the permanent enters, and readers later scan the battlefield for the
 * marker rather than re-deriving it each projection pass.
 *
 * That stamp-once design is exactly why [condition] exists. A grant written behind an "as long as
 * …" gate ([com.wingedsheep.sdk.scripting.ConditionalStaticAbility]) cannot be resolved at stamp
 * time — the gate flips later in the game — so the condition rides along on the marker and is
 * re-evaluated against current state on **every** read, via
 * [com.wingedsheep.engine.mechanics.ControllerGrants]. `null` means an unconditional grant.
 *
 * Two rules for anything implementing this interface:
 *  1. Stamp it through `StaticAbilityHandler.controllerGrant<A>()`, never a bare `any { it is A }`
 *     — a bare type check misses a `ConditionalStaticAbility` wrapper, and the ability then does
 *     nothing *at all* rather than switching on and off. That silent no-op is the bug this
 *     interface exists to make unrepresentable.
 *  2. Read it through [com.wingedsheep.engine.mechanics.ControllerGrants], never a bare
 *     `container.has<M>()` — the latter ignores the gate and leaves the grant permanently on.
 *
 * `ConditionalControllerGrantsTest` holds every implementor to both rules.
 */
interface ControllerGrantMarker {
    /** The "as long as …" gate this grant sits behind, or `null` when it is unconditional. */
    val condition: Condition?
}

/**
 * Marks a permanent as granting shroud to its controller.
 * Used for True Believer: "You have shroud."
 * When the permanent leaves the battlefield, the component goes with it — no cleanup needed.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker; read through
 * [com.wingedsheep.engine.mechanics.targeting.ControllerShroud].
 */
@Serializable
data class GrantsControllerShroudComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as granting hexproof to its controller.
 * Used for Shalai, Voice of Plenty: "You ... have hexproof."
 * Unlike shroud, the controller can still target themselves.
 * When the permanent leaves the battlefield, the component goes with it — no cleanup needed.
 *
 * [condition] is set when the grant is gated behind a
 * [com.wingedsheep.sdk.scripting.ConditionalStaticAbility] ("As long as Captain America has a
 * shield counter on him, you … have hexproof"). See [ControllerGrantMarker] for why it travels on
 * the marker; every reader goes through
 * [com.wingedsheep.engine.mechanics.targeting.ControllerHexproof].
 */
@Serializable
data class GrantsControllerHexproofComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as granting its controller player-level protection from one or more
 * [com.wingedsheep.sdk.scripting.ProtectionScope]s (Absolute Virtue:
 * "You have protection from each of your opponents.").
 *
 * Stamped from [com.wingedsheep.sdk.scripting.GrantProtectionToController] static abilities and
 * read by [com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules], which scans the
 * battlefield for permanents carrying this component under the queried player's control. When the
 * permanent leaves the battlefield the component goes with it — no cleanup needed.
 *
 * The gate is **per scope**, not per component: one permanent can carry several
 * `GrantProtectionToController` abilities and gate them independently ("you have protection from
 * red" unconditionally, "and from blue as long as you control an Island"). That is why this is a
 * list of [ProtectionGrant] rather than a [ControllerGrantMarker] with one condition — see that
 * interface for the stamp-once reasoning the gate exists to work around.
 */
@Serializable
data class GrantsControllerProtectionComponent(
    val grants: List<ProtectionGrant>
) : Component

/**
 * One player-level protection scope, together with the "as long as …" gate it sits behind
 * (`null` when unconditional). Evaluated on every read by
 * [com.wingedsheep.engine.mechanics.targeting.PlayerProtectionRules].
 */
@Serializable
data class ProtectionGrant(
    val scope: ProtectionScope,
    val condition: Condition? = null
)

/**
 * Marks a permanent as granting "spells and abilities your opponents control can't cause you to
 * sacrifice permanents" to its controller (Sigarda, Host of Herons; Tamiyo, Collector of Tales).
 *
 * Stamped from [com.wingedsheep.sdk.scripting.OpponentsCantCauseYouTo] naming
 * [com.wingedsheep.sdk.scripting.CompelledAction.SACRIFICE] and read by
 * [com.wingedsheep.engine.mechanics.CompelledActionImmunity], which every sacrifice site consults
 * before moving a permanent to the graveyard. When the permanent leaves the battlefield the
 * component goes with it — no cleanup needed.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker.
 */
@Serializable
data class GrantsSacrificeImmunityComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * The discard twin of [GrantsSacrificeImmunityComponent]: "spells and abilities your opponents
 * control can't cause you to discard cards" (Tamiyo, Collector of Tales). Stamped from
 * [com.wingedsheep.sdk.scripting.OpponentsCantCauseYouTo] naming
 * [com.wingedsheep.sdk.scripting.CompelledAction.DISCARD]; read by
 * [com.wingedsheep.engine.mechanics.CompelledActionImmunity] at every effect-driven discard.
 */
@Serializable
data class GrantsDiscardImmunityComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as granting "[affected] can't lose the game", relative to its controller —
 * `Player.You` for Lich's Mastery's "You can't lose the game", `Player.EachOpponent` for Abyssal
 * Persecutor's "your opponents can't lose the game".
 * When the permanent leaves the battlefield, the component goes with it — no cleanup needed.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker; read through
 * `playerCantLoseGame`, which also applies the CR 810.8a team reach.
 */
@Serializable
data class GrantsCantLoseGameComponent(
    override val condition: Condition? = null,
    val affected: Player = Player.You,
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as granting "[affected] can't win the game", relative to its controller —
 * `Player.EachOpponent` for Herald of Eternal Dawn's "your opponents can't win the game",
 * `Player.You` for Abyssal Persecutor's "you can't win the game".
 * Read by the win path ([com.wingedsheep.engine.handlers.effects.player.WinGameExecutor] via
 * [com.wingedsheep.engine.mechanics.sba.player.playerCantWinGame]): an effect that would make an
 * affected player win the game does nothing.
 * When the permanent leaves the battlefield, the component goes with it — no cleanup needed.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker.
 */
@Serializable
// Keeps the serial name of GrantsOpponentsCantWinGameComponent it was renamed from, so a game saved
// before the rename still loads.
@SerialName("com.wingedsheep.engine.state.components.battlefield.GrantsOpponentsCantWinGameComponent")
data class GrantsCantWinGameComponent(
    override val condition: Condition? = null,
    val affected: Player = Player.EachOpponent,
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as granting "you don't lose the game for having 0 or less life" to its
 * controller — the narrow sibling of [GrantsCantLoseGameComponent]. Read only by the 704.5a
 * life-loss state-based action (Marina Vendrell's Grimoire); poison / empty-library / effect
 * losses are unaffected. Leaves with the permanent — no cleanup needed.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker.
 */
@Serializable
data class GrantsCantLoseGameFromLifeComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as making damage be dealt as though its source had [keyword]
 * ([com.wingedsheep.sdk.scripting.DamageAsThoughSourceHad]): to its controller only
 * ([recipients] YOU, Phyrexian Unlife) or to everything (ALL, Everlasting Torment). Read through
 * [com.wingedsheep.engine.handlers.effects.DamageUtils.dealtDamageAsThough] by the damage results
 * to players and creatures. Leaves with the permanent.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker.
 */
@Serializable
data class GrantsDamageAsThoughSourceHadComponent(
    val keyword: com.wingedsheep.sdk.core.Keyword,
    val recipients: com.wingedsheep.sdk.scripting.AsThoughDamageRecipients,
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent whose static ability forbids every player from paying life as a cost of casting
 * a spell or activating an ability — [com.wingedsheep.sdk.scripting.PlayersCantPayLifeForCosts]
 * (Karn's Sylex). Read through [com.wingedsheep.engine.state.GameState.canPayLife] with a
 * [com.wingedsheep.engine.state.LifePaymentPurpose]; leaves with the permanent, and is ignored
 * while the permanent has lost its abilities.
 *
 * Unconditional by construction: the reader sits on `GameState`, which can't evaluate a
 * condition, so `StaticAbilityHandler` stamps only the bare ability.
 */
@Serializable
data class ForbidsLifePaymentForCostsComponent(
    val excludeManaAbilities: Boolean = false
) : Component

/**
 * Marks a permanent whose static abilities forbid players to search libraries —
 * [com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries] (Stranglehold, Ashiok, Dream Render).
 * Read through [com.wingedsheep.engine.handlers.effects.library.LibrarySearchRestrictions]; leaves
 * with the permanent, and is ignored while the permanent has lost its abilities.
 *
 * Unconditional by construction, as [ForbidsLifePaymentForCostsComponent] is: `StaticAbilityHandler`
 * stamps only the bare abilities.
 */
@Serializable
data class ForbidsLibrarySearchComponent(
    val prohibitions: List<com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries>
) : Component

/**
 * Marks a permanent whose static abilities forbid players to get counters —
 * [com.wingedsheep.sdk.scripting.PlayersCantGetCounters] (Solemnity). Read through
 * [com.wingedsheep.engine.state.GameState.cantGetCounters]; leaves with the permanent, and is
 * ignored while the permanent has lost its abilities.
 *
 * Unconditional by construction, as [ForbidsLibrarySearchComponent] is: `StaticAbilityHandler`
 * stamps only the bare abilities.
 */
@Serializable
data class ForbidsPlayerCountersComponent(
    val prohibitions: List<com.wingedsheep.sdk.scripting.PlayersCantGetCounters>
) : Component

/**
 * Marks a permanent whose static abilities forbid players to lose life —
 * [com.wingedsheep.sdk.scripting.PlayersCantLoseLife] (Platinum Emperion). Read through
 * [com.wingedsheep.engine.state.GameState.isLifeLossLocked]; leaves with the permanent, and is
 * ignored while the permanent has lost its abilities. Unconditional by construction, as
 * [ForbidsPlayerCountersComponent] is.
 */
@Serializable
data class ForbidsLifeLossComponent(
    val prohibitions: List<com.wingedsheep.sdk.scripting.PlayersCantLoseLife>
) : Component

/**
 * Marks a permanent whose static abilities take over its controller's opponents' library searches —
 * [com.wingedsheep.sdk.scripting.ControlOpponentsLibrarySearches] (Opposition Agent). Read through
 * [com.wingedsheep.engine.handlers.effects.library.LibrarySearchControl]; leaves with the permanent,
 * and is ignored while the permanent has lost its abilities.
 */
@Serializable
data object ControlsOpponentsLibrarySearchesComponent : Component

/**
 * Marks a permanent whose static abilities raise its controller's devotion to each color and each
 * combination of colors by [amount] — [com.wingedsheep.sdk.scripting.ModifyDevotion] (Altar of the
 * Pantheon). Read where devotion is counted (`DynamicAmountEvaluator`, `DynamicAmount.DevotionTo`);
 * leaves with the permanent and is ignored while it is face down. Losing its abilities doesn't stop
 * it: the Altar's ruling (2020-01-24) keeps the bonus, as it applies before any ability-removing effect.
 */
@Serializable
data class IncreasesDevotionComponent(val amount: Int) : Component

/**
 * Marks a permanent as granting the Station-using-toughness effect to creatures its
 * controller controls. When a creature with this component's controller taps for a
 * Station ability and its toughness > power, it contributes toughness instead of power.
 *
 * Created by [StaticAbilityHandler] from [StationUsingToughness] static abilities.
 *
 * See [ControllerGrantMarker] for why [condition] travels on the marker.
 */
@Serializable
data class GrantsStationUsingToughnessComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as unable to be targeted by abilities opponents control.
 * Unlike hexproof, spells can still target this permanent.
 * Used for Shanna, Sisay's Legacy: "Shanna can't be the target of abilities your opponents control."
 *
 * The self-scoped outlier among [ControllerGrantMarker]s — the effect lands on this permanent
 * rather than on its controller. It implements the interface anyway because the hazard is
 * identical: stamped once on entry, so a gated form has to carry its condition here and be read
 * through [com.wingedsheep.engine.mechanics.ControllerGrants.isActive] rather than a bare
 * `has<…>()`. Readers pass this permanent's own id, not its controller's.
 */
@Serializable
data class CantBeTargetedByOpponentAbilitiesComponent(
    override val condition: Condition? = null
) : Component, ControllerGrantMarker

/**
 * Marks a permanent as granting "can't be blocked" to the creatures [affects] resolves to, while
 * their **projected** power (if [checkPower]) or toughness (if [checkToughness]) is at most
 * [maxValue]. Tetsuko Umezawa, Fugitive grants it to its controller's creatures on either stat;
 * Stature, Size Shifter grants it only to itself and only on power.
 *
 * Read by StateProjector's post-layer pass, which runs after every P/T layer so the gate sees final
 * stats rather than printed ones. [affects] is the [AffectsFilter] that
 * `StaticAbilityHandler.convertGroupFilter` produced from the ability's `GroupFilter`, so the pass
 * can reuse the layer system's own resolver rather than hand-rolling a controller comparison.
 */
@Serializable
data class CantBeBlockedWhilePropertyAtMostComponent(
    val maxValue: Int,
    val checkPower: Boolean,
    val checkToughness: Boolean,
    val affects: AffectsFilter
) : Component

/**
 * Marks a permanent as suppressing hexproof for permanents matching any of [filters] and for the
 * players any of [players] names, and shroud for permanents matching any of [shroudFilters].
 *
 * Stores one filter (and at most one player reference) per [SuppressTargetingKeywordForGroup] static
 * ability on the permanent so multiple such abilities stack correctly. Each is evaluated with the
 * permanent's controller as the "you" context.
 *
 * Created by [StaticAbilityHandler] from [SuppressTargetingKeywordForGroup] static abilities.
 */
@Serializable
data class SuppressesHexproofForGroupComponent(
    val filters: List<GroupFilter>,
    val players: List<com.wingedsheep.sdk.scripting.references.Player> = emptyList(),
    val shroudFilters: List<GroupFilter> = emptyList()
) : Component

/**
 * Marks a permanent as suppressing ward triggers for creatures matching any of [filters].
 *
 * Stores one filter per [SuppressWardForGroup] static ability on the permanent so
 * multiple such abilities stack correctly. Each filter is evaluated with the permanent's
 * controller as the "you" context.
 *
 * Created by [StaticAbilityHandler] from [SuppressWardForGroup] static abilities.
 */
@Serializable
data class SuppressesWardForGroupComponent(
    val filters: List<GroupFilter>
) : Component

/**
 * Tracks entity IDs of cards exiled by this permanent, so they can be
 * returned when the permanent leaves the battlefield.
 *
 * Used for Day of the Dragons-style effects where exiled cards are linked
 * to a specific source permanent.
 *
 * Not stripped by [stripBattlefieldComponents] — intentionally persists when
 * the permanent moves zones so LTB triggers can still read it.
 */
@Serializable
data class LinkedExileComponent(
    val exiledIds: List<EntityId> = emptyList()
) : Component

/**
 * The single card the source permanent most recently *chose* out of its [LinkedExileComponent] pile
 * — the "last chosen card" of a choose-from-your-exile mechanic (Koh, the Face Stealer: "Pay 1 life:
 * Choose a creature card exiled with Koh"). Stamped by
 * [com.wingedsheep.engine.handlers.effects.linkedexile.RecordChosenLinkedExileExecutor] and read by a
 * [com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard] static ability to grant the
 * source that card's activated and triggered abilities. Re-choosing replaces [chosenId], live-swapping
 * which abilities the source has.
 *
 * Not stripped on zone change; harmless if it lingers, since the granting static only reads it while
 * the source is on the battlefield and the chosen card is still in exile.
 */
@Serializable
data class ChosenLinkedExileComponent(
    val chosenId: EntityId
) : Component

/**
 * State-preserving exile bookkeeping for "exile a creature, note its counters, re-attach its
 * Auras on return" effects (Tawnos's Coffin). Stored on the *source* permanent alongside its
 * [LinkedExileComponent] (which holds the principal + Aura entity ids).
 *
 * - [principalId] is the exiled creature card — the permanent the noted counters are restored to
 *   and that the exiled Auras re-attach to on return.
 * - [notedCounters] is the kind→count snapshot of the counters that were on that creature at exile
 *   time (CR: "Note the number and kind of counters that were on that creature").
 *
 * Persists across the source's own zone change (like [LinkedExileComponent]) so the return can
 * fire from a leaves-the-battlefield trigger as well as an untap trigger.
 */
@Serializable
data class NotedExileComponent(
    val principalId: EntityId,
    val notedCounters: Map<CounterType, Int> = emptyMap()
) : Component

/**
 * Cards exiled to pay the Craft activation cost that put this permanent onto the battlefield
 * (CR 702.167c). Attached fresh by
 * [com.wingedsheep.engine.handlers.effects.permanent.types.ReturnSelfFromExileTransformedExecutor]
 * when the Craft ability resolves; read by the `DynamicAmount.CraftedMaterialsTotalPower`
 * evaluator on the back face.
 *
 * Stripped on battlefield exit by `ZoneMovementUtils.stripBattlefieldComponents` and on
 * battlefield entry by `ZoneTransitionService.applyBattlefieldEntry` — Rule 400.7 makes any
 * re-entering object a new object with no memory of its prior existence, so a Mastercraft
 * Raptor that subsequently leaves and returns by some other means (blink, reanimate) starts
 * fresh with no crafted materials. The craft-return effect explicitly re-attaches the
 * component on its specific entry path, after the entry strip has run.
 */
@Serializable
data class CraftedFromExiledComponent(
    val exiledIds: List<EntityId> = emptyList()
) : Component

/**
 * Marks a permanent or player as having been dealt damage this turn, recording which kinds —
 * [combat], [noncombat] or both — so `StatePredicate.WasDealtDamageThisTurn(damageType)` answers
 * every window from one marker. Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data class WasDealtDamageThisTurnComponent(
    val combat: Boolean = false,
    val noncombat: Boolean = false
) : Component {
    fun matches(damageType: DamageType): Boolean = when (damageType) {
        DamageType.Any -> combat || noncombat
        DamageType.Combat -> combat
        DamageType.NonCombat -> noncombat
    }

    companion object {
        /** [container] with the marker set, adding [isCombatDamage]'s kind to any already recorded. */
        fun markedOn(container: ComponentContainer, isCombatDamage: Boolean): ComponentContainer {
            val existing = container.get<WasDealtDamageThisTurnComponent>() ?: WasDealtDamageThisTurnComponent()
            return container.with(
                if (isCombatDamage) existing.copy(combat = true) else existing.copy(noncombat = true)
            )
        }
    }
}

/**
 * Damage dealt to this permanent for the rest of the turn can't be prevented, and can't be dealt to
 * another permanent or player instead — Whippoorwill's "Damage that would be dealt to that creature
 * this turn can't be prevented or dealt instead to another permanent or player."
 *
 * The *per-recipient* counterpart of `GameState.damageCantBePreventedThisTurn`, which is global
 * (Fear, Fire, Foes!). Read by `DamageUtils.isDamagePreventionDisabled(state, recipientId)` and by
 * the `RedirectDamage` finder, so it shuts off both halves of the printed clause. Cleared at end of
 * turn by `CleanupPhaseManager`.
 *
 * Deliberately a marker on the *recipient* rather than a replacement effect: "can't be prevented" is
 * a rules modification (CR 615.9), not itself a replacement, so it has to be consulted where
 * prevention is applied rather than competing in the replacement-effect gather.
 */
@Serializable
data object DamageUnpreventableThisTurnComponent : Component

/**
 * Marks a permanent as having dealt damage, and records the turn it last did so.
 *
 * One marker answers both windows of `StatePredicate.HasDealtDamage`: its presence means "has dealt
 * damage since entering the battlefield" (`thisTurnOnly = false`, the `SourceHasDealtDamage`
 * condition), and [lastDealtDamageTurn] `== state.turnNumber` means "dealt damage this turn"
 * (`thisTurnOnly = true`). Keeping them on one component is what makes the per-turn window safe: a
 * damage path physically cannot record the lifetime fact without recording the turn as well.
 *
 * NOT cleared at end of turn, and deliberately so — the per-turn window expires on its own once
 * [GameState.turnNumber] moves past the stamp, with no cleanup wiring to forget. It IS stripped when
 * the permanent changes zones (`ZoneMovementUtils`), because what comes back is a new object with no
 * memory of dealing damage (CR 400.7).
 *
 * [lastDealtDamageTurn] has no default: every stamp site must name the turn it is recording.
 *
 * [lastDealtCombatDamageTurn] is the same record narrowed to combat damage (to any recipient), for
 * `HasDealtDamage(combatOnly = true)` — Ruric Thar, Magecrusher's "as long as they haven't dealt
 * combat damage yet". Null means this object has never dealt combat damage. It survives a later
 * noncombat stamp (the one stamp site carries it forward), and it goes with the marker on a zone
 * change. Its default exists only so a serialized state from before the field reads back.
 *
 * [toCreature] and [toPlayer] are the same pair of stamps narrowed to one kind of recipient, for
 * `HasDealtDamage(recipient = …)` — "if equipped creature didn't deal combat damage to a creature this
 * turn" (Thirsting Axe), "has dealt combat damage to a player". Null means this object has never
 * dealt damage to that kind of recipient. Damage to a planeswalker or battle that isn't a creature
 * stamps only the any-recipient pair. They are written at the same stamp site, from the recipient the
 * damage actually landed on, so they can't drift from the any-recipient pair.
 */
@Serializable
data class HasDealtDamageComponent(
    val lastDealtDamageTurn: Int,
    val lastDealtCombatDamageTurn: Int? = null,
    val toCreature: DamageTurnStamp? = null,
    val toPlayer: DamageTurnStamp? = null
) : Component {
    /** The stamp pair for [kind]; the any-recipient pair is always present. */
    fun stampFor(kind: DamageRecipientKind): DamageTurnStamp? = when (kind) {
        DamageRecipientKind.Any -> DamageTurnStamp(lastDealtDamageTurn, lastDealtCombatDamageTurn)
        DamageRecipientKind.Creature -> toCreature
        DamageRecipientKind.Player -> toPlayer
    }
}

/**
 * The marker after its object deals damage on [turn] to a recipient of [recipient] kind (null: a
 * planeswalker or battle that isn't a creature, which only the any-recipient pair records). Every
 * damage path stamps through this one function, so no pair can be written without the others; the
 * combat stamps carry forward across later noncombat damage. Called on null for a first stamp.
 */
fun HasDealtDamageComponent?.stamped(
    turn: Int,
    isCombatDamage: Boolean,
    recipient: DamageRecipientKind?
): HasDealtDamageComponent = HasDealtDamageComponent(
    lastDealtDamageTurn = turn,
    lastDealtCombatDamageTurn = if (isCombatDamage) turn else this?.lastDealtCombatDamageTurn,
    toCreature = if (recipient == DamageRecipientKind.Creature) this?.toCreature.stamped(turn, isCombatDamage) else this?.toCreature,
    toPlayer = if (recipient == DamageRecipientKind.Player) this?.toPlayer.stamped(turn, isCombatDamage) else this?.toPlayer
)

/**
 * One recipient kind's damage history on a [HasDealtDamageComponent]: the turn of the most recent
 * damage of any kind ([lastTurn]) and of the most recent combat damage ([lastCombatTurn], null if
 * none). The combat stamp survives later noncombat damage.
 */
@Serializable
data class DamageTurnStamp(
    val lastTurn: Int,
    val lastCombatTurn: Int? = null
)

private fun DamageTurnStamp?.stamped(turn: Int, isCombatDamage: Boolean): DamageTurnStamp =
    DamageTurnStamp(lastTurn = turn, lastCombatTurn = if (isCombatDamage) turn else this?.lastCombatTurn)

/** Actual damage total, scoped to a turn and object incarnation, including resolving spells. */
@Serializable
data class DamageDealtThisTurnComponent(
    val turnNumber: Int,
    val amount: Int,
    val sourceObject: com.wingedsheep.engine.state.ObjectRef
) : Component

/**
 * The players and planeswalkers this permanent has dealt damage to **this game**, each stamped with
 * the turn of the most recent damage — the memory behind The Fallen ("this creature deals 1 damage
 * to each opponent and planeswalker it has dealt damage to this game") and, through the stamp, behind
 * the per-turn readings "a creature that dealt damage to you this turn" (Reciprocate) and "target
 * player dealt damage by this creature this turn" (Wicked Akuba).
 *
 * One fact, two windows, the [HasDealtDamageComponent] shape: key presence answers "this game",
 * a stamp equal to the current turn answers "this turn", and nothing is cleared at end of turn —
 * a stale stamp simply stops matching once the turn number moves on.
 *
 * Unlike [DealtCombatDamageToPlayersThisTurnComponent] this is not a per-turn marker: it is never
 * cleared by `CleanupPhaseManager`. It has the [LastKnownPermanentComponent] lifetime instead: it
 * survives the permanent's move off the battlefield, so an ability that outlives its source still
 * knows whom the source damaged (CR 113.7a, CR 608.2h), and is dropped on the entity's next zone
 * change — a permanent that leaves and returns is a new object with no history (CR 400.7), which is
 * the printed behaviour: a Fallen that dies and is reanimated has dealt damage to nobody.
 *
 * Both combat and noncombat damage count, each with its own per-turn stamp as well, and it records
 * planeswalkers alongside players; the consumer filters to what the card asks for.
 *
 * [damageOnLastTurnByRecipient] carries the *amount* dealt to each recipient on its stamped turn —
 * "if it has dealt 10 or more damage to that player this turn" (Vessel of the All-Consuming). It
 * restarts from zero whenever the stamp moves to a new turn, so like the stamp it never needs
 * clearing.
 */
@Serializable
data class DealtDamageToThisGameComponent(
    val lastDamageTurnByRecipient: Map<EntityId, Int> = emptyMap(),
    val damageOnLastTurnByRecipient: Map<EntityId, Int> = emptyMap(),
    /**
     * The same turn stamp split by kind of damage, so the per-turn reading can ask for one kind —
     * "target player who was dealt combat damage by this creature this turn" (Hope of Ghirapur).
     * [lastDamageTurnByRecipient] stays the any-kind stamp the "this game" and amount readings use.
     */
    val lastCombatDamageTurnByRecipient: Map<EntityId, Int> = emptyMap(),
    val lastNoncombatDamageTurnByRecipient: Map<EntityId, Int> = emptyMap()
) : Component {
    val recipientIds: Set<EntityId> get() = lastDamageTurnByRecipient.keys

    /** Whether damage of [damageType] was dealt to [recipientId] during [turnNumber]. */
    fun dealtDamageToOnTurn(recipientId: EntityId, turnNumber: Int, damageType: DamageType = DamageType.Any): Boolean =
        when (damageType) {
            DamageType.Any -> lastDamageTurnByRecipient[recipientId] == turnNumber
            DamageType.Combat -> lastCombatDamageTurnByRecipient[recipientId] == turnNumber
            DamageType.NonCombat -> lastNoncombatDamageTurnByRecipient[recipientId] == turnNumber
        }

    /** Total damage dealt to [recipientId] during [turnNumber]; 0 when its stamp is another turn. */
    fun damageDealtToOnTurn(recipientId: EntityId, turnNumber: Int): Int =
        if (dealtDamageToOnTurn(recipientId, turnNumber)) damageOnLastTurnByRecipient[recipientId] ?: 0 else 0

    fun withDamageTo(
        recipientId: EntityId,
        turnNumber: Int,
        amount: Int,
        isCombatDamage: Boolean
    ): DealtDamageToThisGameComponent =
        copy(
            lastDamageTurnByRecipient = lastDamageTurnByRecipient + (recipientId to turnNumber),
            damageOnLastTurnByRecipient = damageOnLastTurnByRecipient +
                (recipientId to damageDealtToOnTurn(recipientId, turnNumber) + amount),
            lastCombatDamageTurnByRecipient = if (isCombatDamage) {
                lastCombatDamageTurnByRecipient + (recipientId to turnNumber)
            } else lastCombatDamageTurnByRecipient,
            lastNoncombatDamageTurnByRecipient = if (isCombatDamage) lastNoncombatDamageTurnByRecipient
            else lastNoncombatDamageTurnByRecipient + (recipientId to turnNumber)
        )
}

/**
 * A number the controller chose as this permanent entered the battlefield, kept for as long as the
 * permanent exists — Nameless Race's "pay any amount of life" and the characteristic-defining power
 * and toughness that read it back.
 *
 * A characteristic-defining ability needs this value during *projection*, long after the resolution
 * that chose it has gone, so it cannot live in the effect pipeline (`VariableReference` dies with
 * the resolution) and it must not be a counter (counters are visible, removable game state; this is
 * a fixed fact about how the permanent entered).
 *
 * Not cleared at cleanup — it is not a per-turn marker. Stripped on a zone change with the rest of
 * the battlefield state, because a permanent that leaves and returns is a new object that re-chooses
 * as it enters (CR 400.7).
 */
@Serializable
data class EnteredWithValueComponent(val value: Int) : Component

/**
 * Counts how many times a permanent has *become tapped* (CR 701.26a — a transition from untapped to
 * tapped, which is what emits a `TappedEvent`) during the turn named by [lastBecameTappedTurn].
 *
 * Written by [com.wingedsheep.engine.core.tap] on every tap transition, and read by the two halves
 * of Captain America, Living Legend's "if it's the first time that creature has become tapped this
 * turn" — which is a printed intervening "if" (CR 603.4) and therefore gets **two** checks:
 *
 *  - **When the trigger event occurs.** [com.wingedsheep.engine.core.tap] reads the counter *before*
 *    incrementing it to compute `TappedEvent.firstThisTurn`, which the event-pattern rider
 *    `EventPattern.TapEvent.firstTimeEachTurn` matches on. Per-*event*, so it stays exact even if a
 *    single game action taps the same permanent more than once.
 *  - **Again as the ability resolves.** `StatePredicate.BecameTappedOnlyOnceThisTurn` reads the
 *    counter live — "exactly once so far this turn". A creature untapped and re-tapped in response
 *    to the trigger reads 2 by then, so the ability correctly fizzles. A frozen event flag could not
 *    answer this: it would repeat the trigger-time answer and make CR 603.4's second check a no-op.
 *
 * Keeping the count (rather than a bare turn stamp) is what makes the second check possible at all,
 * and it is why both halves read one component instead of a marker plus a parallel tracker.
 *
 * Deliberately a turn *stamp* plus a count, not a cleared marker: the window expires on its own once
 * [com.wingedsheep.engine.state.GameState.turnNumber] moves past the stamp — a stale stamp reads as
 * zero taps this turn — so there is no `CleanupPhaseManager` entry to forget (the same reasoning as
 * [HasDealtDamageComponent]). It IS stripped when the permanent changes zones
 * (`ZoneMovementUtils`), because what comes back is a new object with no memory of having been
 * tapped (CR 400.7).
 *
 * A permanent that *enters the battlefield tapped* never became tapped, so it is never stamped here
 * — tapping it later that turn is correctly still its first time.
 *
 * Regeneration's tap (CR 701.19a — "its controller taps it") counts here like any other tap:
 * `ZoneMovementUtils.applyRegenerationReplacement` routes through [com.wingedsheep.engine.core.tap],
 * so a creature regenerated while untapped is counted and a later tap that turn correctly reads as
 * *not* its first.
 *
 * Neither field has a default: every write site must name the turn it is recording and the count it
 * is recording for that turn. Read it through
 * [com.wingedsheep.engine.core.becameTappedTimesThisTurn] rather than directly, so the
 * stale-stamp-means-zero rule is applied in one place.
 */
@Serializable
data class HasBecomeTappedComponent(
    val lastBecameTappedTurn: Int,
    val timesThisTurn: Int
) : Component

/**
 * Whether this permanent **entered the battlefield tapped** — frozen the first time its tap state
 * changes during this battlefield visit, so "whenever a permanent you control enters tapped"
 * (Amulet of Vigor) reads how it entered rather than how it is now.
 *
 * Every entry path sets [TappedComponent] directly as the permanent enters (taplands, "put onto
 * the battlefield tapped", tokens created tapped, an `OnEnterRun` "enters tapped" rider), and every
 * later change of tap state goes through the [com.wingedsheep.engine.core.tap] /
 * [com.wingedsheep.engine.core.untapOrConsumeStun] atoms. So the atoms stamp this component with the
 * tap state *just before* the first transition they make, which is exactly the entry state; until
 * then the live [TappedComponent] still is. Read it through
 * [com.wingedsheep.engine.core.enteredBattlefieldTapped], which applies that fallback. A permanent
 * that enters untapped and is tapped afterwards therefore did not enter tapped (Amulet of Vigor
 * ruling). Stripped as the permanent leaves the battlefield: what returns is a new object
 * (CR 400.7).
 */
@Serializable
data class EntryTapStateComponent(val enteredTapped: Boolean) : Component

/**
 * How many times this permanent has become untapped during this battlefield visit — the clock
 * behind "for as long as <source> remains tapped" (CR 611.2b). An activated ability records its
 * source's count as it goes on the stack; an effect it creates with a source-tapped
 * [com.wingedsheep.sdk.scripting.Duration] holds only while the count still matches, so a source
 * that untaps before the ability resolves leaves the effect inert even if it is tapped again by
 * then (Entrancing Lyre ruling). Absent means zero. Bumped only by the
 * [com.wingedsheep.engine.core.untapOrConsumeStun] atom; stripped as the permanent leaves the
 * battlefield, since what returns is a new object (CR 400.7).
 */
@Serializable
data class UntapCountComponent(val count: Int) : Component

/**
 * Records which players this creature dealt combat damage to *this turn*.
 * Cleared at end of turn by CleanupPhaseManager. Used by
 * StatePredicate.DealtCombatDamageToSourceControllerThisTurn — i.e. "a creature that
 * dealt combat damage to you this turn" edicts (Witch-king of Angmar).
 */
@Serializable
data class DealtCombatDamageToPlayersThisTurnComponent(
    val playerIds: Set<EntityId> = emptySet()
) : Component

/**
 * Tracks the turn number when a card was put into the graveyard.
 * Used by effects like Garna, the Bloodflame to return creature cards
 * that were put into the graveyard this turn.
 * Set automatically by GameState.addToZone when zone is GRAVEYARD.
 */
@Serializable
data class GraveyardEntryTurnComponent(
    val turnNumber: Int
) : Component

/**
 * Tracks the turn number when a card was put into exile.
 * Used by effects like Maralen, Fae Ascendant whose static ability is gated to
 * "cards exiled with this permanent this turn". Set automatically by
 * GameState.addToZone when zone is EXILE.
 */
@Serializable
data class ExileEntryTurnComponent(
    val turnNumber: Int
) : Component

/**
 * Marks a permanent as having had its [com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile]
 * permission used this turn. Used to enforce the `oncePerTurn` flag on that static ability
 * (e.g., Maralen, Fae Ascendant). Cleared at end of turn by CleanupPhaseManager.
 *
 * Stamped by **both** play paths out of a linked-exile pile — `CastSpellHandler` for a cast and
 * `PlayLandHandler` for a land play — because the allowance belongs to the permanent rather than
 * to a kind of play: Hauken's Insight reads "Once during each of your turns, you may play a land
 * **or** cast a spell from among the cards exiled with this permanent". One marker is what makes
 * the "or" exclusive.
 *
 * The same marker spends a [com.wingedsheep.sdk.scripting.MayPlayCardsFromExile] `oncePerTurn`
 * allowance (Evelyn, the Covetous) — the filter-defined sibling of the linked-exile grant, whose
 * allowance likewise belongs to the granting permanent. No card carries both kinds of grant.
 */
@Serializable
data object MayCastFromLinkedExileUsedThisTurnComponent : Component

/**
 * Marks a permanent as having had its
 * [com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost] permission used this turn. Used to
 * enforce the `oncePerTurn` flag on that static ability (e.g., Zaffai and the Tempests). Cleared
 * at end of turn by CleanupPhaseManager.
 */
@Serializable
data object MayCastWithoutPayingCostUsedThisTurnComponent : Component

/**
 * Marks a permanent as having had its
 * [com.wingedsheep.sdk.scripting.MayCastFromGraveyard] permission used this turn. Enforces the
 * `oncePerTurn` flag on that static ability (Gisa and Geralf's "once during each of your turns,
 * you may cast a Zombie creature spell from your graveyard"). Stored on the granting permanent, so
 * a second copy of the granter carries its own allowance and a granter that leaves and returns
 * comes back as a fresh object with an unused one. Cleared at end of turn by CleanupPhaseManager.
 */
@Serializable
data object MayCastFromGraveyardUsedThisTurnComponent : Component

/**
 * Counts uses of a permanent's limited [com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary]
 * permission during the current turn. The count is stored on the granting permanent so each object
 * has its own allowance; leaving and returning creates a fresh object without this component.
 */
@Serializable
data class CastFromTopOfLibraryUsesThisTurnComponent(
    val uses: Int = 1,
    /** The card played with the latest use, for the permission's own "when you do" (The Fourth Doctor). */
    val lastPlayed: EntityId? = null
) : Component

/**
 * The permanents this permanent devoured as it entered (CR 702.82b: "the number of creatures the
 * permanent devoured" is the number sacrificed this way), each as it last existed on the
 * battlefield — read by [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.DevouredCount]
 * for Marrow Chomper's "you gain 2 life for each creature it devoured", and through its filter for
 * Voracious Dragon's "twice the number of Goblins it devoured". Absent means it devoured nothing.
 *
 * A fact about this object only: stripped when it leaves the battlefield and re-enters as a new
 * object (CR 400.7), but re-attached off the battlefield as last-known information so an enters
 * trigger that resolves after its source died still reads the count (CR 608.2h).
 */
@Serializable
data class DevouredComponent(
    val devoured: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>,
) : Component {
    val count: Int get() = devoured.size
}

/** The most recent payment survives charge removal and is scoped to this permanent's visit. */
@Serializable
data class NotedManaComponent(
    val source: ObjectRef,
    val payment: com.wingedsheep.engine.mechanics.mana.SpentMana,
    val linkedCard: ObjectRef?
) : Component
