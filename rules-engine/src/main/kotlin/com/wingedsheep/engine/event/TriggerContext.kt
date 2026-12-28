package com.wingedsheep.engine.event

import com.wingedsheep.engine.state.components.stack.withHostDeparture
import com.wingedsheep.engine.core.AbilityActivatedEvent
import com.wingedsheep.engine.core.AbilityTriggeredEvent
import com.wingedsheep.engine.core.AttackersDeclaredEvent
import com.wingedsheep.engine.core.BecomesTargetEvent
import com.wingedsheep.engine.core.BlockersDeclaredEvent
import com.wingedsheep.engine.core.CardCycledEvent
import com.wingedsheep.engine.core.CardRevealedFromDrawEvent
import com.wingedsheep.engine.core.CardsDiscardedEvent
import com.wingedsheep.engine.core.CardsDrawnEvent
import com.wingedsheep.engine.core.ControlChangedEvent
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.core.LifeChangedEvent
import com.wingedsheep.engine.core.SpellCastEvent
import com.wingedsheep.engine.core.TappedEvent
import com.wingedsheep.engine.core.TurnFaceUpEvent
import com.wingedsheep.engine.core.UntappedEvent
import com.wingedsheep.engine.core.PhasedInEvent
import com.wingedsheep.engine.core.PhasedOutEvent
import com.wingedsheep.engine.core.ZoneChangeEvent
import com.wingedsheep.engine.state.components.stack.EntitySnapshot
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Supertype
import com.wingedsheep.sdk.core.TypeLine
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId

/**
 * Context information about what caused a trigger — the one record of trigger facts.
 *
 * **Rule: a new trigger fact is one field here; carriers hold this whole record.** The fact is
 * produced in [fromEvent] (or by [TriggerDetector] when it needs game state), and read where it
 * matters through `EffectContext.triggerContext`. Nothing in between copies it field by field:
 * [PendingTrigger], the target-selection frames
 * ([com.wingedsheep.engine.core.TriggeredAbilityContinuation],
 * [com.wingedsheep.engine.core.TriggerDamageDistributionContinuation]), the stack object
 * ([com.wingedsheep.engine.state.components.stack.TriggeredAbilityOnStackComponent]), the
 * resolving [com.wingedsheep.engine.handlers.EffectContext] and a reflexive trigger's
 * [com.wingedsheep.engine.core.ReflexiveAbilityTriggeredEvent] all carry this object as-is.
 * `TriggerContextCarrierInvariantTest` fails if a carrier grows a per-fact `trigger*` field again.
 *
 * Persisted games written before the record existed carried the facts as flat fields on those
 * carriers; `GameStateSerializer` lifts them into this record on read.
 */
@kotlinx.serialization.Serializable
data class TriggerContext(
    val triggeringEntityId: EntityId? = null,
    val triggeringOrigin: com.wingedsheep.engine.state.ObjectRef? = null,
    val triggeringObject: com.wingedsheep.engine.state.ObjectRef? = null,
    /** Departure-time characteristics of the captured triggering battlefield object, even after a blink. */
    val triggeringLastKnownSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /** Battlefield visit of the entity whose entry or departure caused this trigger. */
    val triggeringBattlefieldTimestamp: Long? = null,
    val triggeringPlayerId: EntityId? = null,
    val damageAmount: Int? = null,
    /**
     * For a prevention rider: the damage that reached the prevention, before it prevented any —
     * read by `WOULD_BE_DAMAGE_AMOUNT` (falls back to [damageAmount] when unset).
     */
    val wouldBeDamageAmount: Int? = null,
    /** Final result captured for a die-roll observer, independent of later rolls. */
    val dieResult: Int? = null,
    /** Every final result of the roll instruction behind a one-or-more-dice trigger. */
    val dieResults: List<Int> = emptyList(),
    val step: Step? = null,
    val xValue: Int? = null,
    /**
     * Optional additional-cost choices on this trigger's own source spell, captured on its
     * self-cast path. Each offered slot records whether it was declared, including false. Null
     * means there is no self-cast snapshot. Unrelated entry choices are not part of this record.
     * Remains authoritative if the spell leaves the stack or the same card is cast again.
     */
    val selfCastCostChoices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, Boolean>? = null,
    /** Named cost branches and repeated optional-payment counts, frozen for the source's own cast/entry triggers. */
    val selfCastAdditionalCostChoices: Map<com.wingedsheep.sdk.scripting.ChoiceSlot, Int>? = null,
    /**
     * The "as you cast this spell" captures (CR 601.2i) of this trigger's own source, frozen as its
     * enters trigger is detected. The permanent's cast-choices bag is stripped if it leaves in
     * response (CR 400.7), but the intervening "if" is rechecked on resolution (CR 603.4) and how
     * the spell was cast is fixed — Orator of Ojutai bounced in response still draws.
     */
    val selfCastTimeValues: Map<String, Int>? = null,
    /** Actual payment of this trigger's own source spell; zero payment is distinct from no snapshot. */
    val selfCastManaSpent: com.wingedsheep.engine.state.components.battlefield.CastRecordComponent? = null,
    /** The payment a `keywordCostPaid` trigger watched, for `ManaPayment.KEYWORD_COST`. */
    val keywordCostManaSpent: com.wingedsheep.engine.mechanics.mana.SpentMana? = null,
    /** Last known +1/+1 counter count when the source left the battlefield */
    val counterCount: Int? = null,
    /** Last known total counter count (all types) when the source left the battlefield */
    val totalCounterCount: Int? = null,
    /** Last known -1/-1 counter count when the source left the battlefield */
    val minusOneMinusOneCounterCount: Int? = null,
    /** The spell or ability entity that targeted a permanent (for ward triggers) */
    val targetingSourceEntityId: EntityId? = null,
    /**
     * Controller of the spell or ability that caused the triggering event, when the event stamps
     * it directly (a discard: `CardsDiscardedEvent.causeControllerId`). `Player.ControllerOfCause`
     * reads this when there is no [targetingSourceEntityId] to look the controller up from.
     */
    val causeControllerId: EntityId? = null,
    /**
     * What caused this trigger, for the CR 603.3b meta-triggers (Firebender Ascension, Strict
     * Proctor). Pinned when a trigger pauses for its targets so the resumed placement still stamps
     * it on the `AbilityTriggeredEvent`; null everywhere else (direct placement passes it itself).
     */
    val abilityTriggerCause: com.wingedsheep.sdk.scripting.AbilityTriggerCause? = null,
    /** The object that dealt the triggering damage (`EffectTarget.DamageSource`); null outside damage triggers. */
    val damageSourceId: EntityId? = null,
    /**
     * What was dealt the triggering damage (`EffectTarget.DamageRecipient`) — a permanent, or the
     * player when the damage went to one; null outside damage triggers.
     */
    val damageRecipientId: EntityId? = null,
    /**
     * The damage source's controller at the instant the triggering damage was dealt (CR 603.10),
     * read off the event's `sourceLastKnown`. "That creature's controller" (Backfire) still names
     * a player once the source has left the battlefield before resolution — a token that died to
     * the same combat damage has ceased to exist by then. Null when the event carries no snapshot.
     */
    val damageSourceControllerId: EntityId? = null,
    /** The damage source as it was when it dealt the damage; what `EntityMatches(DamageSource, …)` reads once it's gone. */
    val damageSourceSnapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot? = null,
    /**
     * The damaged permanent's controller at the instant the triggering damage was dealt (CR 603.10),
     * read off the event's `targetLastKnown` — the recipient counterpart of [damageSourceControllerId].
     * "That creature's controller" (Greatbow Doyen) still names a player once the damaged creature
     * has died to that damage, including a token that has ceased to exist or a stolen creature now
     * in its owner's graveyard. Null when the recipient is a player or the event carries no snapshot.
     */
    val damageRecipientControllerId: EntityId? = null,
    /** Last known power when the triggering entity left the battlefield (for dies/leaves triggers) */
    val lastKnownPower: Int? = null,
    /** Last known toughness when the triggering entity left the battlefield (for dies/leaves triggers) */
    val lastKnownToughness: Int? = null,
    /**
     * Total last-known power of the creatures that died in the batch that fired a
     * `CreaturesYouControlDiedEvent` trigger (CR 603.2c / 603.10) — summed over the deaths that
     * match the trigger's filter, captured at detection time. Read via
     * [com.wingedsheep.sdk.scripting.values.ContextPropertyKey.DIED_BATCH_TOTAL_POWER] by "the
     * total power of those creatures" batch payoffs (The Skullspore Nexus). Null for non-batch
     * triggers. Populated by [TriggerDetector], not [fromEvent].
     */
    val diedBatchTotalPower: Int? = null,
    /**
     * Last-known **projected** subtypes when the triggering entity left the battlefield (CR 603.10),
     * so continuous-effect-granted types count and not just printed ones. Read, with
     * [lastKnownCardTypes], by [com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWas] as an
     * intervening-if on dies/leaves triggers (Infernal Vessel's "if it wasn't a Demon"
     * self-recursion guard) — see [lastKnownTypeLineSnapshot]. Null when the trigger's source never
     * left the battlefield.
     */
    val lastKnownSubtypes: Set<String>? = null,
    /**
     * Last-known **projected** card types when the triggering entity left the battlefield
     * (CR 603.10), so a type set by a continuous effect counts and not just the printed one. Read by
     * [com.wingedsheep.sdk.scripting.conditions.TriggeringEntityWas] as an intervening-if on
     * dies/leaves triggers (Tom, Bert, and William's "if they were a creature" self-recursion
     * guard — the second death is of the artifact they came back as). The card-type sibling of
     * [lastKnownSubtypes]. Null when the trigger's source never left the battlefield.
     */
    val lastKnownCardTypes: Set<String>? = null,
    /**
     * Last-known **projected** supertypes (basic, legendary, snow, ...) when the triggering entity
     * left the battlefield — the supertype sibling of [lastKnownCardTypes], so
     * [lastKnownTypeLineSnapshot] answers "a basic land" / "a legendary permanent" rather than
     * reading a departed basic land as nonbasic. Null when it had none or never left.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val lastKnownSupertypes: Set<String>? = null,
    /**
     * Last-known counter map (kind → count) when the triggering source left
     * the battlefield. Used by triggers that move every counter onto another permanent
     * (e.g., Essence Channeler's "put its counters on target creature you control").
     * Null when the trigger's source never left the battlefield (or had no counters).
     */
    val lastKnownCounters: Map<CounterType, Int>? = null,
    /** Only the counters placed in the triggering event, before any subsequent changes. */
    val placedCounters: Map<CounterType, Int> = emptyMap(),
    /**
     * Per-player damage dealt to the triggering source this turn, captured at LTB time.
     * Read by LTB effects like Grothama's "each player draws X cards where X is the damage
     * dealt to ~ this turn by sources they controlled."
     */
    val lastKnownDamageDealtByPlayers: Map<EntityId, Int>? = null,
    /**
     * Every source that dealt damage to the triggering source this turn, each frozen as it dealt
     * the damage and carrying its summed amount, captured at LTB time. Read by
     * `DynamicAmount.LastKnownDamageDealtToSource` ("by other sources named Blazing Effigy").
     */
    val lastKnownDamageSources: Set<com.wingedsheep.engine.state.components.battlefield.DamageSourceLki>? = null,
    /**
     * Creatures that were blocking, or blocked by, the triggering source when it left the
     * battlefield (CR 509 combat pairing), captured as last-known information. Read by
     * "destroy all creatures blocking or blocked by it" (Abu Ja'far). Null when the trigger's
     * source never left combat.
     */
    val lastKnownBlockingOrBlockedByIds: List<EntityId>? = null,
    /**
     * The Auras/Equipment attached to the triggering permanent as it last existed on the
     * battlefield (CR 608.2h), frozen off [ZoneChangeEvent.lastKnown]. By resolution of a dies /
     * leaves trigger the attachment links are gone (the host left and the SBA unattached them), so
     * `CardSource.AttachedTo(EffectTarget.TriggeringEntity, …)` reads this instead — "attach all
     * Equipment attached to that creature" (Rhuk, Hexgold Nabber). `null` when nothing was attached
     * or the trigger was not a battlefield exit.
     */
    val lastKnownAttachmentIds: List<EntityId>? = null,
    /**
     * For SpellCastEvent triggers — number of mode picks the cast spell recorded. `null`
     * when the trigger was not driven by a spell cast. Read by
     * `ContextPropertyKey.MODES_CHOSEN_ON_TRIGGERING_SPELL` so abilities like Riku of
     * Many Paths can scale by "the number of times you chose a mode for that spell."
     */
    val modesChosenCount: Int? = null,
    /**
     * For SpellCastEvent triggers — total mana spent to cast the triggering spell. `null` when
     * the trigger was not driven by a spell cast. Read by
     * `ContextPropertyKey.MANA_SPENT_ON_TRIGGERING_SPELL` so abilities like Aberrant Manawurm
     * and Expressive Firedancer can scale by "the amount of mana spent to cast that spell."
     */
    val manaSpentOnTriggeringSpell: Int? = null,
    /**
     * For SpellCastEvent triggers — number of distinct colors of mana spent to cast the
     * triggering spell (0–5). `null` when the trigger was not driven by a spell cast. Read by
     * `ContextPropertyKey.COLORS_SPENT_ON_TRIGGERING_SPELL` so abilities like Magmablood Archaic
     * can scale by "for each color of mana spent to cast that spell."
     */
    val colorsSpentOnTriggeringSpell: Int? = null,
    /**
     * For SpellCastEvent triggers — mana value (CR 202.3, its {X} counted per 202.3e) of the triggering spell. `null` when
     * the trigger was not driven by a spell cast. Read by
     * `ContextPropertyKey.TRIGGERING_SPELL_MANA_VALUE` so abilities like Kellan, the Kid can
     * gate "a permanent spell with equal or lesser mana value."
     */
    val manaValueOfTriggeringSpell: Int? = null,
    /**
     * For SpellCastEvent triggers — how many times the triggering spell was kicked, frozen at
     * cast. `null` when unkicked or not driven by a spell cast. Read by
     * `ContextPropertyKey.TIMES_TRIGGERING_SPELL_WAS_KICKED` (Rumbling Aftershocks).
     */
    val timesTriggeringSpellWasKicked: Int? = null,
    /**
     * For SpellCastEvent triggers — the value chosen for `{X}` on the triggering spell (CR 601.2b).
     * `null` when the trigger was not driven by a spell cast or the spell had no {X}. Read by
     * `ContextPropertyKey.X_VALUE_OF_TRIGGERING_SPELL` so abilities like Geometer's Arthropod can
     * scale by "the top X cards of your library."
     */
    val xValueOfTriggeringSpell: Int? = null,
    /**
     * The name the triggering spell was cast with, blank if it had none (face down). "The same name
     * as that spell" still means this once the spell has left the stack and its card shows another
     * face (CR 608.2h).
     */
    val triggeringSpellName: String? = null,
    /**
     * Power of the creature the trigger's source (an Aura/Equipment) was attached to, captured
     * when the trigger fired. Carried as last-known information (CR 608.2h) so that an
     * "enchanted creature deals damage equal to its power" ability still uses the right power
     * if the creature — and the aura — leave before the ability resolves. Null for non-attached
     * sources. Populated by [TriggerDetector], not [fromEvent] (which has no game state).
     */
    val enchantedCreatureLastKnownPower: Int? = null,
    /**
     * Number of cards actually looked at by the scry that caused this trigger to fire. Read
     * by `ContextPropertyKey.TRIGGER_SCRY_COUNT` so "Whenever you scry, ... for each card
     * looked at" payoffs (Celeborn the Wise, Elrond Master of Healing) scale correctly.
     * `null` when the trigger was not driven by a scry.
     */
    val scryCount: Int? = null,
    /** Cards chosen for the bottom during the triggering scry; null for other events. */
    val scryBottomCount: Int? = null,
    /**
     * Whether the clashing player this trigger is about **won** the clash that fired it
     * (CR 701.30d). Read by [com.wingedsheep.sdk.scripting.conditions.YouWonTheClash] so a
     * "Whenever you clash, …. If you won, …" rider (Entangling Trap, Rebellion of the Flamekin)
     * can gate part of its effect on the outcome — the clash is over by the time the ability
     * resolves, so the result can only travel as trigger context. `null` when the trigger was not
     * driven by a clash.
     */
    val clashWon: Boolean? = null,
    /**
     * Number of cards discarded in the batch that caused this trigger to fire (CR 603.2c). Read
     * by `ContextPropertyKey.TRIGGER_DISCARD_COUNT` so "Whenever you discard one or more cards,
     * ... that much" payoffs (Magmakin Artillerist) scale with the batch. `null` when the trigger
     * was not driven by a discard.
     */
    val discardedCardCount: Int? = null,
    /**
     * The discover value N (mana-value threshold) of the discover that fired this trigger (CR
     * 701.57). Read by `ContextPropertyKey.TRIGGER_DISCOVER_VALUE` so "discover again for the same
     * value" payoffs (Curator of Sun's Creation) reuse it. `null` when the trigger was not driven
     * by a discover.
     */
    val discoverValue: Int? = null,
    /**
     * The amount of mana the mana ability that fired this trigger produced. Read by
     * `ContextPropertyKey.TRIGGER_MANA_PRODUCED` (Tyvar the Bellicose). `null` for any other trigger.
     */
    val manaProduced: Int? = null,
    /**
     * Damage past lethal dealt to the trigger's creature recipient (CR 120.4a). Captured
     * from `DamageDealtEvent.excessAmount` so payoffs like Fall of Cair Andros — "amass
     * Orcs X, where X is the excess damage" — can read it via
     * `ContextPropertyKey.TRIGGER_EXCESS_DAMAGE_AMOUNT`. `null` for non-damage triggers.
     */
    val excessDamageAmount: Int? = null,
    /**
     * The damage recipient creature's toughness at the instant the triggering damage was dealt
     * (CR 603.10 last-known information). Carried from [DamageDealtEvent.targetToughnessAtDamage]
     * so "damage equal to that creature's toughness" payoffs (Taii Wakeen, Perfect Shot) can read
     * it via `ContextPropertyKey.TRIGGER_RECIPIENT_TOUGHNESS` even after the creature died from the
     * same damage. `null` for non-creature recipients.
     */
    val recipientToughnessAtDamage: Int? = null,
    /**
     * The entities a batch trigger captured as "the ones that caused it to fire" — e.g. every
     * matching permanent in a [com.wingedsheep.sdk.scripting.EventPattern.PermanentsEnteredEvent]
     * batch. Seeded into the resolving ability's pipeline under
     * [com.wingedsheep.engine.handlers.PipelineState.TRIGGER_CAPTURED_COLLECTION] so a
     * `ForEachInCollectionEffect` payoff ("for each of them, create a tapped copy of it" —
     * Kambal, Profiteering Mayor) can iterate them. `null` / empty for triggers that capture a
     * single entity via [triggeringEntityId] instead.
     */
    val capturedEntityIds: List<EntityId>? = null,
    /**
     * The rules-object identity (CR 400.7) each battlefield permanent in [capturedEntityIds] had when
     * the trigger fired, for captures that must stop naming a permanent once it leaves — "one of
     * those creatures" (Godsend's block partners). A permanent that left and came back keeps its
     * entity id but is a new object, so [withoutDepartedCaptures] drops it from the captured
     * collection at resolution. Null when the capture tracks no identity.
     */
    val capturedObjects: List<com.wingedsheep.engine.state.ObjectRef>? = null,
    /**
     * The players a "deal combat damage to one or more players" batch trigger hit, seeded into the
     * resolving ability's pipeline under
     * [com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_DAMAGED_PLAYERS] — "the number
     * of opponents dealt damage this way" (Hordewing Skaab). Null for every other trigger.
     */
    val damagedPlayerIds: List<EntityId>? = null,
    /**
     * Copiable values (CR 707.2) of the permanents in [capturedEntityIds], frozen when the trigger
     * fired. A "create a token that's a copy of that permanent" payoff falls back to them when the
     * captured permanent has left before resolution and its own departure snapshot is gone — a
     * token that ceased to exist (CR 704.5d) — so it is still copied as it last existed (CR 608.2h;
     * Vesuvan Duplimancy). A delayed trigger also hands over the departed objects it froze when it
     * was scheduled ([DelayedTriggeredAbility.capturedEntitySnapshots] — Ochre Jelly's "a copy of
     * it"). Null when the trigger captured nothing copyable.
     */
    val capturedEntitySnapshots: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot>? = null,
    /**
     * For a "whenever [player] attack(s) with …" firing ([com.wingedsheep.sdk.scripting.EventPattern.YouAttackEvent])
     * or an observer's "whenever a creature attacks",
     * whom each captured attacker was declared attacking — a player, planeswalker or battle id —
     * frozen as the trigger fired so a creature removed from combat in response still counts.
     * Read by [com.wingedsheep.sdk.scripting.conditions.TriggeringAttackersAttackedPlayer]
     * (Firemane Commando). Null for every other trigger.
     */
    val capturedAttackerDefenders: Map<EntityId, EntityId>? = null,
    /** Power at first departure of each declared attacker since this trigger fired. */
    val departedAttackerPower: Map<EntityId, Int> = emptyMap(),
    /**
     * For [com.wingedsheep.engine.core.PermanentAttachedEvent] /
     * [com.wingedsheep.engine.core.PermanentUnattachedEvent] triggers — the permanent the triggering
     * attachment (Aura/Equipment) became attached to, or came off of. Resolved by
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.AttachedToTriggeringPermanent] so a
     * "becomes (un)attached" payoff can act on the host (Eriette gains control of it; Assimilation
     * Aegis makes it a copy; Stitcher's Graft sacrifices it). `null` for non-attachment triggers.
     */
    val attachedToEntityId: EntityId? = null,
    /**
     * For [com.wingedsheep.engine.core.PermanentUnattachedEvent] triggers only — the host the
     * attachment came *off*. Deliberately separate from [attachedToEntityId]: an unattach payoff
     * must not read the live `AttachedToComponent`, because by resolution it is either gone or
     * already re-pointed at a different host (equipping the Graft away from a creature attaches it
     * elsewhere in the same action). Resolves
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.AttachedToTriggeringPermanent] in that
     * case, and leaves the attach case on its live read (CR 611.2b). `null` otherwise.
     */
    val unattachedFromEntityId: EntityId? = null,
    val unattachedFromObject: com.wingedsheep.engine.state.ObjectRef? = null,
    /**
     * For an attachment's own "enters" trigger — the permanent it entered attached to, frozen at
     * trigger time. Resolves
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.AttachedToTriggeringPermanent] for "when
     * this Aura enters attached to a creature, … that creature" (Infinite Reflection): if the Aura
     * is moved to another creature before the trigger resolves, "that creature" is still the first
     * one (the card's ruling). `null` otherwise.
     */
    val enteredAttachedToEntityId: EntityId? = null,
    /**
     * For a battlefield-departure trigger — the creature the departing permanent chose as it
     * entered, frozen off the leave event's last-known snapshot. Resolves
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ChosenCreature] for the departed
     * source's own leaves trigger ("sacrifice the chosen creature" — Tyrannical Pitlord), whose
     * live choice went with the old object (CR 400.7). `null` otherwise.
     */
    val lastKnownChosenCreature: com.wingedsheep.engine.state.components.battlefield.ChoiceValue.EntityChoice? = null,
    /**
     * For a [com.wingedsheep.engine.core.PermanentTappedForManaEvent] trigger — the colors of the mana
     * the land produced (empty for colorless). Read by
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.SharesColorWithTriggeringMana] for
     * "if that creature shares a color with the mana that land produced" (C.A.M.P.). `null` for
     * every other trigger.
     */
    val producedManaColors: Set<com.wingedsheep.sdk.core.Color>? = null,
    /**
     * For a reflexive trigger (CR 603.12) — last-known snapshots of the permanents the resolving
     * ability had sacrificed, by its cost or by its own instructions, when "when you do" fired. The
     * reflexive ability resolves from a fresh context on the far side of a stack round-trip, so
     * this is what lets its [com.wingedsheep.sdk.scripting.targets.EffectTarget.SacrificedAsCost]
     * still name "that Aura" — and copy it from its frozen copiable values, even a token that has
     * ceased to exist (Three Dog, Galaxy News DJ). Empty for every other trigger.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sacrificedPermanents: List<com.wingedsheep.engine.state.components.stack.EntitySnapshot> = emptyList(),
    /** Exploit associated with this particular departure (CR 702.110b), if any. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val exploiterId: EntityId? = null,
) {
    /**
     * The triggering permanent's last-known type line ([lastKnownSupertypes], [lastKnownCardTypes]
     * and [lastKnownSubtypes], all projected at departure — CR 603.10) as an [EntitySnapshot] the
     * snapshot filter matcher can read. It carries nothing else, so a predicate on any other characteristic is unknown
     * there. Null when the trigger's source never left the battlefield.
     */
    fun lastKnownTypeLineSnapshot(): EntitySnapshot? {
        val entityId = triggeringEntityId ?: return null
        val cardTypes = lastKnownCardTypes ?: return null
        val subtypes = lastKnownSubtypes.orEmpty()
        return EntitySnapshot(
            entityId = entityId,
            subtypes = subtypes,
            supertypes = lastKnownSupertypes.orEmpty(),
            typeLine = TypeLine(
                supertypes = lastKnownSupertypes.orEmpty().mapNotNullTo(mutableSetOf()) { name ->
                    Supertype.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                },
                cardTypes = cardTypes.mapNotNullTo(mutableSetOf()) { name ->
                    CardType.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                },
                subtypes = subtypes.mapTo(mutableSetOf()) { Subtype(it) },
            ),
        )
    }

    companion object {
        fun fromEvent(event: com.wingedsheep.engine.core.GameEvent): TriggerContext {
            return when (event) {
                is com.wingedsheep.engine.core.EnlistedEvent -> TriggerContext(
                    triggeringEntityId = event.enlistedId,
                    triggeringPlayerId = event.controllerId,
                )
                is ZoneChangeEvent -> fromZoneChangeEvent(event)
                is DamageDealtEvent -> fromDamageDealtEvent(event)
                is com.wingedsheep.engine.core.DamagePreventedEvent -> TriggerContext(
                    // The prevented source — so "deal that much to that source's controller" resolves
                    // via EffectTarget.ControllerOfTriggeringEntity, and damageAmount feeds PREVENTED_DAMAGE_AMOUNT.
                    triggeringEntityId = event.sourceId,
                    triggeringPlayerId = event.sourceControllerId,
                    damageAmount = event.amount
                )
                // A land play (CR 305.1): the land played this way is "it" and the player who
                // played it is "that player", so an intervening-"if" over the triggering object
                // (Cemetery Gatekeeper's "if it shares a card type with the exiled card") and a
                // Player.TriggeringPlayer payoff both resolve. Without this branch the land-play
                // trigger fires with an empty context and every such reference reads null.
                is com.wingedsheep.engine.core.LandPlayedEvent -> TriggerContext(
                    triggeringEntityId = event.cardId,
                    triggeringPlayerId = event.controllerId
                )
                is com.wingedsheep.engine.core.CardPlayedFromPermissionEvent -> TriggerContext(
                    // The card played this way; the player who played it. The rider's source
                    // (e.g. Fires of Mount Doom) is carried separately on the delayed trigger.
                    triggeringEntityId = event.cardId,
                    triggeringPlayerId = event.controllerId
                )
                is com.wingedsheep.engine.core.CountersAddedEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    triggeringPlayerId = event.placedBy,
                    placedCounters = mapOf(event.counterType to event.amount),
                    counterCount = event.amount
                )
                // The permanent the counters left, and how many left it — the mirror of the
                // placement context, so a "counters removed" payoff can read "that permanent" and
                // "that many".
                is com.wingedsheep.engine.core.CountersRemovedEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    counterCount = event.amount
                )
                is SpellCastEvent -> fromSpellCastEvent(event)
                // A copy is a spell too (CR 707.10): "that spell" is the copy, cast by no one but
                // controlled by the player who copied it. No mana was spent on it.
                is com.wingedsheep.engine.core.SpellCopiedEvent -> fromSpellCopiedEvent(event)
                // A cycling draw's cycled card is "the cycled card" a `DrawEvent.cyclingOf` trigger refers to.
                is CardsDrawnEvent -> TriggerContext(triggeringPlayerId = event.playerId, triggeringEntityId = event.cycledCardId)
                // A player losing the game: the loser is both the triggering player (so
                // Player.TriggeringPlayer / a TriggeringPlayerIs condition resolves to them) and
                // the triggering entity (players are entities). Shinryu, Transcendent Rival reads
                // this to gate "when the chosen player loses the game, you win the game".
                is com.wingedsheep.engine.core.PlayerLostEvent -> TriggerContext(
                    triggeringEntityId = event.playerId,
                    triggeringPlayerId = event.playerId
                )
                // Clash (CR 701.30): the clashing player this event is about is the triggering
                // player, so "whenever you clash" resolves "you" to that participant even when
                // the opponent's spell started the clash.
                is com.wingedsheep.engine.core.ClashedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    // The event is emitted once per clashing player and carries that player's own
                    // outcome, so "if you won" is this flag verbatim (CR 701.30d).
                    clashWon = event.won
                )
                // The countered spell is the triggering object; the counterer is the triggering player.
                is com.wingedsheep.engine.core.SpellCounteredEvent -> TriggerContext(
                    triggeringPlayerId = event.countererId,
                    triggeringEntityId = event.spellEntityId
                )
                is com.wingedsheep.engine.core.ScriedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    scryCount = event.count,
                    scryBottomCount = event.bottomCount
                )
                // Surveil reuses the "cards looked at" count slot (TRIGGER_SCRY_COUNT) — the
                // field is the number of cards looked at, common to scry and surveil.
                is com.wingedsheep.engine.core.ProliferatedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                is com.wingedsheep.engine.core.DilemmaFacedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                is com.wingedsheep.engine.core.SurveiledEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    scryCount = event.count
                )
                // Discover (CR 701.57): carries the discover value N so "discover again for the
                // same value" (Curator of Sun's Creation) can reuse it via TRIGGER_DISCOVER_VALUE.
                is com.wingedsheep.engine.core.DiscoveredEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    discoverValue = event.value
                )
                // Collect evidence (CR 701.57): the collecting player is the triggering player, so
                // "whenever you collect evidence" resolves "you" correctly for an opponent's
                // collection against a ward cost.
                is com.wingedsheep.engine.core.EvidenceCollectedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                // Forage (CR 701.59a): the foraging player is the triggering player, for the same
                // reason — a forage paid as an opponent's cost must resolve "you" as that opponent.
                is com.wingedsheep.engine.core.ForagedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                // Foretell (CR 702.143a): the foretelling player is the triggering player; the
                // foretold card stays hidden, so it isn't the triggering entity.
                is com.wingedsheep.engine.core.ForetoldEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                // Investigate (CR 701.16a): the investigating player is the triggering player.
                is com.wingedsheep.engine.core.InvestigatedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                // Solve a Case (CR 719.3a): the solving player is the triggering player, and the
                // solved Case itself is the triggering entity — so a payoff can name either.
                is com.wingedsheep.engine.core.CaseSolvedEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    triggeringPlayerId = event.controllerId
                )
                // Renown (CR 702.112b): the renowned creature is the triggering entity and its
                // controller the triggering player, so "when this creature becomes renowned"
                // (Relic Seeker) and "whenever a creature you control becomes renowned" (Valeron
                // Wardens) can each name what they need.
                is com.wingedsheep.engine.core.BecameRenownedEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    triggeringPlayerId = event.controllerId
                )
                // A keyword's cost was paid: the permanent is "it", and the player whose ability asked
                // for the payment the triggering player.
                is com.wingedsheep.engine.core.KeywordCostPaidEvent -> TriggerContext(
                    triggeringEntityId = event.permanentId,
                    triggeringPlayerId = event.controllerId,
                    keywordCostManaSpent = event.manaSpent
                )
                // Fight (CR 701.14): the fighter is "it" and its controller the triggering player.
                is com.wingedsheep.engine.core.CreatureFoughtEvent -> TriggerContext(
                    triggeringEntityId = event.creatureId,
                    triggeringPlayerId = event.controllerId
                )
                // Monstrosity (CR 701.37b): same shape as renown, plus the "monstrosity X" value
                // its triggers read as their own X (CR 701.37c — Hydra Broodmaster).
                is com.wingedsheep.engine.core.BecameMonstrousEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    triggeringPlayerId = event.controllerId,
                    xValue = event.xValue
                )
                // Manifest dread (CR 701.60): the cards put into the graveyard this way are
                // carried as capturedEntityIds, seeded into the resolving trigger's pipeline under
                // TRIGGER_CAPTURED_COLLECTION so "a card you put into your graveyard this way"
                // payoffs (Paranormal Analyst) can move it out. Empty when the library held fewer
                // than two cards (the trigger still fires per CR 701.60b).
                is com.wingedsheep.engine.core.ManifestedDreadEvent -> fromManifestedDreadEvent(event)
                // The batch size feeds TRIGGER_DISCARD_COUNT ("that much") — one event per
                // discard, however many cards it contained (CR 603.2c).
                is CardsDiscardedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    discardedCardCount = event.cardIds.size,
                    causeControllerId = event.causeControllerId
                )
                // Paths that don't expand a mill per card (granted/global observers) see the whole
                // instruction's cards; TriggerMatcher.millTriggerContexts is the per-card form.
                is com.wingedsheep.engine.core.CardsMilledEvent -> TriggerContext(
                    capturedEntityIds = event.cardIds,
                    triggeringPlayerId = event.ownerIds.distinct().singleOrNull()
                )
                is CardRevealedFromDrawEvent -> TriggerContext(
                    triggeringEntityId = event.cardEntityId,
                    triggeringPlayerId = event.playerId
                )
                // xValue carries the X announced for an `{X}` cycling cost (CR 107.3a) so a
                // "when you cycle this card" trigger can read it as DynamicAmount.XValue —
                // Webstrike Elite's "with mana value X", Valor's Flagship's "create X tokens".
                is CardCycledEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    xValue = event.xValue
                )
                is com.wingedsheep.engine.core.CrewOrSaddleContributionEvent -> TriggerContext(
                    triggeringEntityId = event.permanentId,
                    triggeringPlayerId = event.controllerId
                )
                // The attacking player is the triggering player, so "that opponent loses 3 life"
                // (Tomik, Wielder of Law) resolves off a declare-attackers trigger. Before this the
                // context was empty and `Player.TriggeringPlayer` silently evaluated to null here.
                is AttackersDeclaredEvent -> TriggerContext(
                    triggeringPlayerId = event.attackingPlayerId
                )
                is BlockersDeclaredEvent, is com.wingedsheep.engine.core.BlocksCreatedEvent -> TriggerContext()
                is com.wingedsheep.engine.core.RemovedFromCombatEvent -> TriggerContext(triggeringEntityId = event.entityId)
                is com.wingedsheep.engine.core.AttackDefenderChangedEvent -> TriggerContext(triggeringEntityId = event.attackerId)
                is TappedEvent -> TriggerContext(triggeringEntityId = event.entityId)
                is UntappedEvent -> TriggerContext(triggeringEntityId = event.entityId)
                is com.wingedsheep.engine.core.PermanentTappedForManaEvent -> TriggerContext(
                    triggeringEntityId = event.permanentId,
                    triggeringPlayerId = event.tapperId,
                    producedManaColors = event.producedColors,
                    // The permanent tapped, not the card it has since become (CR 400.7).
                    triggeringObject = event.lastKnown?.objectRef,
                    triggeringLastKnownSnapshot = event.lastKnown,
                )
                is com.wingedsheep.engine.core.ManaAbilityResolvedEvent -> TriggerContext(
                    triggeringEntityId = event.sourceId,
                    triggeringPlayerId = event.playerId,
                    manaProduced = event.amount
                )
                is PhasedOutEvent -> TriggerContext(triggeringEntityId = event.entityId)
                is PhasedInEvent -> TriggerContext(triggeringEntityId = event.entityId)
                is LifeChangedEvent -> TriggerContext(
                    triggeringEntityId = event.playerId,
                    triggeringPlayerId = event.playerId,
                    damageAmount = when {
                        event.reason == com.wingedsheep.engine.core.LifeChangeReason.LIFE_GAIN ->
                            event.newLife - event.oldLife
                        event.oldLife > event.newLife ->
                            event.oldLife - event.newLife
                        else -> null
                    }
                )
                is com.wingedsheep.engine.core.MutatedEvent -> TriggerContext(
                    triggeringEntityId = event.permanentId,
                    triggeringPlayerId = event.controllerId,
                )
                is TurnFaceUpEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    triggeringPlayerId = event.controllerId,
                    xValue = event.xValue
                )
                is com.wingedsheep.engine.core.TransformedEvent -> TriggerContext(
                    triggeringEntityId = event.entityId,
                    triggeringPlayerId = event.controllerId
                )
                is ControlChangedEvent -> TriggerContext(
                    triggeringEntityId = event.permanentId,
                    triggeringPlayerId = event.newControllerId
                )
                is com.wingedsheep.engine.core.PermanentAttachedEvent -> TriggerContext(
                    // The attachment is the triggering entity; the host it attached to is carried
                    // for EffectTarget.AttachedToTriggeringPermanent.
                    triggeringEntityId = event.attachmentId,
                    triggeringPlayerId = event.controllerId,
                    attachedToEntityId = event.attachedToId
                )
                is com.wingedsheep.engine.core.PermanentUnattachedEvent -> TriggerContext(
                    // Mirror of the attach case: the attachment triggers, and the host it came off
                    // rides along as "that permanent" (Stitcher's Graft sacrifices it).
                    triggeringEntityId = event.attachmentId,
                    triggeringPlayerId = event.controllerId,
                    unattachedFromEntityId = event.attachedToId,
                    unattachedFromObject = event.formerHost
                )
                is BecomesTargetEvent -> fromBecomesTargetEvent(event)
                is com.wingedsheep.engine.core.VariantDeckEvent -> TriggerContext(
                    triggeringEntityId = event.cardId, triggeringPlayerId = event.playerId
                )
                // "That player" is the one who just took the designation.
                is com.wingedsheep.engine.core.MonarchChangedEvent -> TriggerContext(
                    triggeringPlayerId = event.newMonarchId
                )
                is com.wingedsheep.engine.core.InitiativeTakenEvent -> TriggerContext(
                    triggeringPlayerId = event.newHolderId
                )
                is com.wingedsheep.engine.core.PlayerActionTakenEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                // A library search (CR 701.23): the searcher is "that player", so a payoff on
                // "whenever an opponent searches their library, that player …" (Ob Nixilis,
                // Unshackled) resolves Player.TriggeringPlayer to them.
                is com.wingedsheep.engine.core.LibrarySearchedEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId
                )
                is com.wingedsheep.engine.core.LibraryShuffledEvent -> TriggerContext(
                    // "…deals 2 damage to that player" — the shuffler is the triggering player.
                    triggeringPlayerId = event.playerId,
                    causeControllerId = event.causeControllerId
                )
                is com.wingedsheep.engine.core.TargetsChosenEvent -> TriggerContext(
                    triggeringEntityId = event.stackObjectId,
                    triggeringPlayerId = event.chooserId
                )
                is AbilityActivatedEvent -> TriggerContext(
                    damageAmount = event.lifePaid,
                    // The ability's stack entity — copy effects target it (Ertha Jo's
                    // CopyTargetSpellOrAbility(TriggeringEntity)). "That artifact's controller"
                    // reads resolve THROUGH it: ControllerOfTriggeringEntity falls through the
                    // ActivatedAbilityOnStackComponent to the source permanent's controller.
                    // A non-{T} mana ability never reaches the stack (abilityEntityId == null),
                    // so fall back to the source permanent directly (Haunting Wind).
                    triggeringEntityId = event.abilityEntityId ?: event.sourceId,
                    triggeringPlayerId = event.controllerId
                )
                is com.wingedsheep.engine.core.AbilityResolvedEvent -> TriggerContext(
                    triggeringEntityId = event.mentoredCreatureId,
                    triggeringPlayerId = event.controllerId
                )
                is AbilityTriggeredEvent -> TriggerContext(
                    triggeringEntityId = event.abilityEntityId,
                    triggeringPlayerId = event.controllerId
                )
                is com.wingedsheep.engine.core.StickerPlacedEvent -> TriggerContext(
                    triggeringEntityId = event.recipient, triggeringPlayerId = event.playerId,
                )
                is com.wingedsheep.engine.core.CoinFlipEvent -> TriggerContext(triggeringPlayerId = event.playerId)
                is com.wingedsheep.engine.core.DieRolledEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    dieResult = event.result,
                )
                is com.wingedsheep.engine.core.DiceRolledEvent -> TriggerContext(
                    triggeringPlayerId = event.playerId,
                    dieResults = event.results,
                )
                // "that Saga" — the Saga whose chapter resolved, read through its battlefield
                // snapshot once CR 714.4 has sacrificed it (Narci, Fable Singer).
                is com.wingedsheep.engine.core.SagaChapterResolvedEvent -> TriggerContext(
                    triggeringEntityId = event.sagaId,
                    triggeringLastKnownSnapshot = event.sagaSnapshot,
                    triggeringPlayerId = event.controllerId,
                )
                else -> TriggerContext()
            }
        }

        // Branches of [fromEvent], kept out of its body so it stays below HotSpot's 8000-byte limit for JIT
        // compilation (see MethodSizeTest).

        /** The public zones an ability can follow a moved card into (CR 400.7e). */
        private val FOLLOWED_ZONES = setOf(Zone.BATTLEFIELD, Zone.GRAVEYARD, Zone.EXILE, Zone.STACK, Zone.COMMAND)

        private fun fromZoneChangeEvent(
            event: ZoneChangeEvent,
        ): TriggerContext {
            return fromSnapshot(event.entityId, event.lastKnown).copy(
                triggeringOrigin = if (event.toZone == Zone.BATTLEFIELD) event.newObject else event.oldObject,
                triggeringObject = if (event.toZone in FOLLOWED_ZONES) event.newObject else event.oldObject,
                triggeringBattlefieldTimestamp = event.lastKnown?.battlefieldEntryTimestamp
                    ?: event.enteredBattlefieldTimestamp,
                // The player associated with a zone change is the object's controller as it
                // changed zones — its last-known controller when leaving the battlefield (CR
                // 603.10/608.2h last-known information; differs from the owner for stolen
                // permanents), falling back to the owner for non-battlefield origins. This is
                // what "that creature's controller" / "they" mean in a dies/leaves trigger, so
                // Player.TriggeringPlayer resolves to the dying creature's controller rather than
                // (previously) falling through to the dead creature's entity id.
                // An entry instead asks who put the object there. That player need not own or
                // control the permanent (for example, returning another player's exiled card).
                triggeringPlayerId = event.putOntoBattlefieldBy ?: event.lastKnown?.controllerId ?: event.ownerId,
                xValue = event.xValue,
            )
        }

        /**
         * A departed permanent as the triggering object, read from its last-known snapshot alone:
         * "enchanted creature" for an Aura that followed its host in a later batch, when the host's
         * own zone-change event is no longer at hand. Its "that player" is its last controller, and
         * "that card" is the object it became in the public zone it left for. Once that card has
         * moved again, the reference stays on the departed permanent and names nothing (CR 400.7).
         */
        fun ofDepartedPermanent(
            snapshot: com.wingedsheep.engine.state.components.stack.EntitySnapshot,
            state: com.wingedsheep.engine.state.GameState,
        ): TriggerContext =
            fromSnapshot(snapshot.entityId, snapshot).copy(
                triggeringOrigin = snapshot.objectRef,
                triggeringObject = snapshot.objectRef?.let { departed ->
                    if (snapshot.leftTo in FOLLOWED_ZONES && state.successorZone(departed) != null) {
                        state.objectRef(snapshot.entityId)
                    } else departed
                },
                triggeringBattlefieldTimestamp = snapshot.battlefieldEntryTimestamp,
                triggeringPlayerId = snapshot.controllerId ?: snapshot.ownerId,
            )

        /** The last-known facts of a triggering object, shared by every departure-shaped context. */
        private fun fromSnapshot(
            entityId: EntityId,
            lastKnown: com.wingedsheep.engine.state.components.stack.EntitySnapshot?,
        ): TriggerContext = TriggerContext(
            triggeringEntityId = entityId,
            triggeringLastKnownSnapshot = lastKnown,
            counterCount = lastKnown?.plusOnePlusOneCounters?.takeIf { it > 0 },
            totalCounterCount = lastKnown?.totalCounters?.takeIf { it > 0 },
            minusOneMinusOneCounterCount = lastKnown?.minusOneMinusOneCounters?.takeIf { it > 0 },
            lastKnownPower = lastKnown?.power,
            lastKnownToughness = lastKnown?.toughness,
            lastKnownSubtypes = lastKnown?.subtypes?.takeIf { it.isNotEmpty() },
            lastKnownCardTypes = lastKnown?.typeLine?.cardTypes
                ?.mapTo(mutableSetOf()) { it.name }?.takeIf { it.isNotEmpty() },
            lastKnownSupertypes = lastKnown?.typeLine?.supertypes
                ?.mapTo(mutableSetOf()) { it.name }?.takeIf { it.isNotEmpty() },
            lastKnownCounters = lastKnown?.counters?.takeIf { it.isNotEmpty() },
            lastKnownDamageDealtByPlayers =
                lastKnown?.damageDealtByPlayers?.takeIf { it.isNotEmpty() },
            lastKnownDamageSources = lastKnown?.damageSources?.takeIf { it.isNotEmpty() },
            lastKnownBlockingOrBlockedByIds =
                lastKnown?.blockingOrBlockedByIds?.takeIf { it.isNotEmpty() },
            lastKnownAttachmentIds = lastKnown?.attachmentIds?.takeIf { it.isNotEmpty() },
            lastKnownChosenCreature = lastKnown?.chosenCreature,
        )

        private fun fromDamageDealtEvent(
            event: DamageDealtEvent,
        ): TriggerContext {
            return TriggerContext(
                triggeringEntityId = event.targetId,
                damageSourceId = event.sourceId,
                damageRecipientId = event.targetId,
                damageSourceControllerId = event.sourceLastKnown?.controllerId,
                damageSourceSnapshot = event.sourceLastKnown,
                damageRecipientControllerId = event.targetLastKnown?.controllerId,
                triggeringPlayerId = event.targetLastKnown?.controllerId,
                damageAmount = event.amount,
                excessDamageAmount = event.excessAmount.takeIf { it > 0 },
                recipientToughnessAtDamage = event.targetToughnessAtDamage
            )
        }

        private fun fromSpellCastEvent(
            event: SpellCastEvent,
        ): TriggerContext {
            return TriggerContext(
                triggeringEntityId = event.spellEntityId,
                triggeringPlayerId = event.casterId,
                modesChosenCount = event.chosenModesCount.takeIf { it > 0 },
                manaSpentOnTriggeringSpell = event.totalManaSpent.takeIf { it > 0 },
                colorsSpentOnTriggeringSpell = event.distinctColorsSpent.takeIf { it > 0 },
                timesTriggeringSpellWasKicked = event.timesKicked.takeIf { it > 0 },
                manaValueOfTriggeringSpell = event.manaValue.takeIf { it > 0 },
                xValueOfTriggeringSpell = event.xValue,
                triggeringSpellName = event.spellName
            )
        }

        private fun fromSpellCopiedEvent(
            event: com.wingedsheep.engine.core.SpellCopiedEvent,
        ): TriggerContext {
            return TriggerContext(
                triggeringEntityId = event.copyEntityId,
                triggeringPlayerId = event.controllerId,
                manaValueOfTriggeringSpell = event.manaValue.takeIf { it > 0 }
            )
        }

        private fun fromManifestedDreadEvent(
            event: com.wingedsheep.engine.core.ManifestedDreadEvent,
        ): TriggerContext {
            return TriggerContext(
                triggeringPlayerId = event.playerId,
                capturedEntityIds = event.graveyardCardIds.takeIf { it.isNotEmpty() }
            )
        }

        private fun fromBecomesTargetEvent(
            event: BecomesTargetEvent,
        ): TriggerContext {
            return TriggerContext(
                triggeringEntityId = event.targetEntityId,
                // A player target is the triggering player. For an object target, “that player”
                // refers to the controller of the targeting spell or ability at the event.
                triggeringPlayerId = if (event.targetIsPlayer) event.targetEntityId else event.controllerId,
                targetingSourceEntityId = event.sourceEntityId
            )
        }
    }
}

/** The pipeline collections a triggered ability's own firing seeds ([triggerStoredCollections]). */
internal val TRIGGER_SCOPED_COLLECTIONS: Set<String> = setOf(
    com.wingedsheep.engine.handlers.PipelineState.TRIGGER_CAPTURED_COLLECTION,
    com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_DAMAGED_PLAYERS
)

/**
 * The named collections a triggered ability sees — when its targets are chosen (CR 603.3d), when
 * they are re-checked on resolution, and as it resolves: the batch its trigger captured under
 * [com.wingedsheep.engine.handlers.PipelineState.TRIGGER_CAPTURED_COLLECTION], plus whatever a
 * reflexive trigger's action half carried across the stack (CR 603.12). One builder, so "up to X
 * target creatures, where X is the number of nonland cards milled this way" (The Wise Mothman)
 * reads the same X at every stage.
 */
internal fun triggerStoredCollections(
    triggerContext: TriggerContext?,
    carried: com.wingedsheep.engine.handlers.PipelineState?
): Map<String, List<EntityId>> =
    (triggerContext?.capturedEntityIds?.takeIf { it.isNotEmpty() }
        ?.let { mapOf(com.wingedsheep.engine.handlers.PipelineState.TRIGGER_CAPTURED_COLLECTION to it) }
        ?: emptyMap()) +
        (triggerContext?.damagedPlayerIds
            ?.let { mapOf(com.wingedsheep.sdk.scripting.effects.IterationSpace.TRIGGER_DAMAGED_PLAYERS to it) }
            ?: emptyMap()) +
        (carried?.storedCollections ?: emptyMap())

/**
 * Drops from the resolving trigger's captured collection every permanent whose
 * [TriggerContext.capturedObjects] identity is no longer current — it left the battlefield (and
 * perhaps came back as a new object under the same entity id, CR 400.7) after the trigger fired.
 * A no-op for triggers that captured no identities.
 */
internal fun com.wingedsheep.engine.handlers.EffectContext.withoutDepartedCaptures(
    state: com.wingedsheep.engine.state.GameState,
    triggerContext: TriggerContext?,
): com.wingedsheep.engine.handlers.EffectContext {
    val refs = triggerContext?.capturedObjects?.takeIf { it.isNotEmpty() } ?: return this
    val key = com.wingedsheep.engine.handlers.PipelineState.TRIGGER_CAPTURED_COLLECTION
    val captured = pipeline.storedCollections[key] ?: return this
    val departed = refs.filterNot { state.isCurrentObject(it) }.mapTo(HashSet()) { it.entityId }
    if (departed.isEmpty()) return this
    return copy(pipeline = pipeline.copy(storedCollections = pipeline.storedCollections + (key to captured - departed)))
}

/**
 * Drops from a resolving delayed trigger's carried collections every object that changed zones after
 * it triggered: the ability doesn't affect one that is no longer where it was expected (CR 603.7c).
 * Its intervening "if" and its effect both read what is left.
 */
internal fun com.wingedsheep.engine.handlers.EffectContext.withoutDepartedCarries(
    state: com.wingedsheep.engine.state.GameState,
    carried: com.wingedsheep.engine.handlers.PipelineState?,
): com.wingedsheep.engine.handlers.EffectContext {
    val departed = carried?.carriedObjects.orEmpty()
        .filterNot { objectReferences.isCurrent(it, state) }.mapTo(HashSet()) { it.entityId }
    if (carried == null || departed.isEmpty()) return this
    return copy(pipeline = pipeline.copy(storedCollections = pipeline.storedCollections.mapValues { (name, ids) ->
        if (name in carried.storedCollections) ids - departed else ids
    }))
}

/** Carries [departed] onto the triggering attachment's own snapshot when that was its last host. */
internal fun TriggerContext.withHostDeparture(
    departed: com.wingedsheep.engine.state.components.stack.EntitySnapshot,
): TriggerContext {
    val snapshot = triggeringLastKnownSnapshot ?: return this
    val updated = snapshot.withHostDeparture(departed)
    return if (updated === snapshot) this else copy(triggeringLastKnownSnapshot = updated)
}
