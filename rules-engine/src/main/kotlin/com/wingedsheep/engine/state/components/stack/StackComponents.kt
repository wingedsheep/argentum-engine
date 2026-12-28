package com.wingedsheep.engine.state.components.stack

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.wingedsheep.sdk.dsl.sneak

/**
 * Marks an entity as a spell on the stack.
 */
@Serializable
data class SpellOnStackComponent(
    /**
     * The spell's controller: the player who cast it, the player who put a copy on the stack, or —
     * after a "gain control of target spell" effect (Invert Polarity) — the player who took it.
     */
    val casterId: EntityId,
    /**
     * The player who cast this spell, recorded once another player gains control of it (null while
     * [casterId] is still the caster). "If you cast it" names the caster, not whoever took the
     * spell: read it through [castBy].
     */
    val originalCasterId: EntityId? = null,
    val xValue: Int? = null,  // For X spells
    /**
     * Which optional-additional-cost mechanic this spell was cast with (kicker/multikicker/
     * offspring → [ChoiceSlot.KICKED], bargain → [ChoiceSlot.BARGAINED]), or null when none was
     * declared. Carried onto the resolving permanent's cast-choices bag by `StackResolver`.
     */
    val declaredCostSlot: ChoiceSlot? = null,
    /**
     * How many granted sticker kickers were paid. They make the spell kicked for everything that looks
     * at it (CR 702.33h) without setting [declaredCostSlot], which would turn on its own kicker's text.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val stickerKicks: Int = 0,
    /** Explicit branches of named additional-cost choices; retained independently of payment. */
    val additionalCostChoices: Map<ChoiceSlot, Int> = emptyMap(),
    val wasBlightPaid: Boolean = false,  // For BlightOrPay additional cost — true if blight path was taken
    val wasWaterbendPaid: Boolean = false,  // For optional spell waterbend additional cost (Avatar) — true if "you may waterbend {N}" was paid; readable via WaterbendWasPaid
    /**
     * Extra counters owed to the permanent this spell becomes, placed as it enters (CR 122.6) so
     * counter-placement replacements see them then. Bought with the optional "pay any amount of
     * mana" additional cost of an `AdditionalManaForEntryCounters` static (Chorus of the Conclave),
     * or put on the spell while it's on the stack by a counter effect — "that creature enters with
     * an additional +1/+1 counter on it" (Runadi, Jade Orb of Dragonkind), or at payment time by a
     * `ManaSpellRider.EntersWithCountersWhenSpent` (Guildmages' Forum). Fixed when owed, so the
     * counters arrive even if whatever granted them has left the battlefield before the spell
     * resolves. Not copied (CR 707.2): a copy of the spell owes nothing.
     */
    val additionalEntryCounters: List<AdditionalEntryCounters> = emptyList(),
    /**
     * Keywords the permanent this spell becomes gains, each for its own duration: frozen at payment
     * time by a `ManaSpellRider.GrantsKeywordWhenSpent` (Hall of the Bandit Lord's "it gains haste",
     * Carnelian Orb of Dragonkind's "until end of turn"), or while on the stack by a
     * `GrantKeywordToSpellEffect` (Tyvar Kell's emblem; CR 400.7a). Granted as the
     * permanent enters; kept here on the stack object rather than as a floating effect so a spell
     * that never resolves carries nothing into its next zone (CR 400.7).
     */
    val entryKeywordGrants: List<EntryKeywordGrant> = emptyList(),
    /**
     * An effect made this stack object uncounterable — "target spell can't be countered" (Vexing
     * Shusher, `MakeSpellUncounterableEffect`), or the mana spent on it did (Cavern of Souls). Kept on the stack object rather than the card so it
     * ends when the spell leaves the stack (CR 400.7): a spell bounced to hand and recast is
     * counterable again. Not copied (CR 707.2): a copy of the spell is unprotected.
     */
    val grantedCantBeCountered: Boolean = false,
    /**
     * Self-scoped (`selfOnly`) "enters with counters" replacement effects the permanent this spell becomes has
     * gained while it was on the stack — Bloodlord of Vaasgoth's "whenever you cast a Vampire
     * creature spell, it gains bloodthirst 3" (`GrantReplacementEffect` aimed at the spell). Effects
     * of triggered abilities that change a permanent spell continue to apply to the permanent it
     * becomes (CR 400.7a), so each one is applied as that permanent's own enters-with replacement,
     * its condition judged as it enters. Kept on the stack object so a spell that never resolves
     * carries nothing onward; not copied (CR 707.2).
     */
    val entryReplacementGrants: List<com.wingedsheep.sdk.scripting.ReplacementEffect> = emptyList(),
    /**
     * The opponent promised this spell's gift additional cost (CR 702.174a), or null when the gift
     * wasn't promised. A resolving permanent carries the fact onward in its cast-choices bag
     * (ChoiceSlot.GIFT_PROMISED + ChoiceSlot.OPPONENT) so its gift trigger and
     * "if the gift was(n't) promised" riders can read it — see StackResolver.
     */
    val giftRecipient: EntityId? = null,
    /** The opponent who chose the mode, recorded by the casting continuation. */
    val modeChooserId: EntityId? = null,
    /**
     * Card-definition names of the cards revealed from hand and **spliced** onto this spell
     * (CR 702.47a), in the order their text was added. Each one's `spellEffect` is executed after the
     * main spell's own effects when the spell resolves (CR 702.47b), with its own slice of the spell's
     * resolution-validated target slots — the tail of the flat list, in this order (CR 608.2b).
     *
     * Names rather than entity ids: the spliced card never leaves hand, so what the spell gained is
     * its *text*, not a reference to the object — and the spell must keep resolving that text even if
     * the card is later discarded or exiled. The spliced text lives here, on the stack object, which
     * is exactly why "the spell loses any splice changes once it leaves the stack" (CR 702.47e) needs
     * no cleanup code.
     */
    val splicedCardNames: List<String> = emptyList(),
    /**
     * Targets chosen for each spliced card's own text (CR 702.47d), aligned 1:1 with
     * [splicedCardNames]. Sliced out of the flat cast-time target list, whose requirements are the
     * main spell's followed by each spliced card's — so the main spell's effects still see only their
     * own targets and a spliced card's `ContextTarget(0)` means its own first target.
     */
    val splicedTargetsOrdered: List<List<ChosenTarget>> = emptyList(),
    val chosenModes: List<Int> = emptyList(),  // For modal spells (700.2). Ordered; same index may repeat when allowRepeat.
    val modeTargetsOrdered: List<List<ChosenTarget>> = emptyList(),  // Per-mode chosen targets, aligned 1:1 with chosenModes
    val modeTargetRequirements: Map<Int, List<TargetRequirement>> = emptyMap(),  // Per-mode TargetRequirements for 608.2b re-validation at resolution
    val modeDamageDistribution: Map<Int, Map<EntityId, Int>> = emptyMap(),  // Per-mode DividedDamageEffect allocations (future)
    /** Snapshots of permanents sacrificed as additional cost (Rule 113.7a — last known info). */
    val sacrificedPermanents: List<EntitySnapshot> = emptyList(),
    val castFaceDown: Boolean = false,  // For morph - creature enters face-down
    /**
     * The face-down spell was cast through a permission carrying Illusionary Mask's rider, so the
     * permanent it becomes gets [com.wingedsheep.engine.state.components.identity.TurnsFaceUpInsteadComponent].
     */
    val turnsFaceUpInstead: Boolean = false,
    val damageDistribution: Map<EntityId, Int>? = null,  // For DividedDamageEffect - pre-chosen damage allocation
    val chosenCreatureType: String? = null,  // For spells that choose a creature type during casting (e.g., Aphetto Dredging)
    val exiledCardCount: Int = 0,  // For variable exile additional costs (e.g., Chill Haunting)
    val additionalCostBlightAmount: Int = 0,  // For variable blight additional costs (e.g., Soul Immolation)
    val additionalCostPayXLifeAmount: Int? = null,  // For pay-X-life additional costs (e.g., Vicious Rivalry); non-null (incl. 0) marks the spell and is coalesced into xValue at resolution
    val castFromZone: Zone? = null,  // Zone the spell was cast from (e.g., HAND for normal casting)
    /**
     * This spell's position in the turn's cast order, counting every player's spells (1-indexed —
     * the storm count plus one), stamped as the cast is recorded (CR 601.2i). Null for a copy that
     * wasn't cast (CR 707.10). A spell can't outlive the turn it was cast in on the stack (a step
     * ends only once the stack is empty), so the number never goes stale. Read by
     * `StatePredicate.WasCast(nthSpellThisTurn)` — Second Guess.
     */
    val castOrdinalThisTurn: Int? = null,
    /** Sacrifice scheduled by the timing permission actually used to cast this permanent. */
    val flashSacrificeAtStep: Step? = null,
    /**
     * Which alternative casting cost paid for this spell (CR 118.9), or null for a normal cast.
     * The individual `was*` flags below drive *rules* behaviour (warp exiles, evoke sacrifices,
     * cleave swaps the effect); this records the player's declared choice as such so the client
     * view can say how the spell was cast without a flag per mechanic — see
     * [com.wingedsheep.engine.view.CastProvenance]. Disturb, flashback, harmonize, emerge and
     * miracle have no `was*` flag at all, which is exactly why the stack could not describe them.
     * Rules read it too: flashback's exile, escape's "escaped" mark, and the card's own
     * alternative cost (`Conditions.SelfAlternativeCostWasPaid`). A free cast records none.
     */
    val alternativeCost: com.wingedsheep.engine.core.AlternativeCostType? = null,
    val wasWarped: Boolean = false,  // For warp - permanent is exiled at end step
    val wasDashed: Boolean = false,  // For dash (CR 702.109) - permanent gains haste, returns to hand at next end step
    val wasBlitzed: Boolean = false,  // For blitz (CR 702.152) - permanent has haste + "dies: draw a card", sacrificed at next end step
    val wasEvoked: Boolean = false,  // For evoke - permanent is sacrificed on ETB
    val wasImpending: Boolean = false,  // For impending - permanent enters with time counters and isn't a creature until they're gone
    val wasOverloaded: Boolean = false,  // For overload (CR 702.96) - spell has no targets and resolves with its "each" variant
    val wasCleaved: Boolean = false,  // For cleave (CR 702.148) - spell resolves with its brackets-removed effect/target variant
    /** For sneak (CR 702.190) - permanent spell enters tapped and attacking; the flag is readable via SneakCostWasPaid. */
    val wasSneaked: Boolean = false,
    /**
     * For sneak (CR 702.190b): the player/planeswalker the returned unblocked attacker was
     * attacking. A permanent spell whose sneak cost was paid enters attacking this same
     * defender. Null when not cast for sneak. If the defender is no longer legal at
     * resolution, the resolver enters the creature not attacking (CR 506.3c) — no redirect.
     */
    val sneakAttackDefenderId: EntityId? = null,
    /** For web-slinging (CR 702.188) - the web-slinging cost was paid; readable via WebSlungCostWasPaid. */
    val wasWebSlung: Boolean = false,
    /**
     * For web-slinging (CR 702.188 / 118.9c): the mana value of the tapped creature returned to pay
     * the web-slinging cost, captured before it left the battlefield. Stamped onto the resolving
     * permanent under [com.wingedsheep.sdk.scripting.ChoiceSlot.WEB_SLUNG_RETURNED_MV] so a rider
     * like Scarlet Spider, Ben Reilly can enter with that many +1/+1 counters. 0 when not web-slung.
     */
    val webSlungReturnedManaValue: Int = 0,
    /** For mayhem (CR 702.187) — the mayhem cost was paid; readable via MayhemCostWasPaid. */
    val wasMayhem: Boolean = false,
    val beheldCards: List<EntityId> = emptyList(),  // Cards chosen via Behold (stored in pipeline as named collection)
    /**
     * The creatures that convoked this spell (CR 702.51c), each with the battlefield-entry stamp it
     * had when tapped, in tap order. Carried onto the resolving permanent's cast-choices bag under
     * [ChoiceSlot.CONVOKED_CREATURES]. Empty when convoke paid nothing.
     */
    val convokedCreatures: Map<EntityId, Long> = emptyMap(),
    /**
     * The cards exiled from the graveyard to pay this spell's delve (CR 702.66a), each with the
     * object generation it had in exile, in exile order. Carried onto the resolving permanent's
     * cast-choices bag under [ChoiceSlot.DELVED_CARDS] — "a creature card with flying was exiled
     * with this creature's delve ability" (Soulflayer). Empty when delve paid nothing.
     */
    val delvedCards: Map<EntityId, Long> = emptyMap(),
    /** Track the exiled objects so an escaped permanent links only those still in exile. */
    val escapedWith: Map<EntityId, Long> = emptyMap(),
    /**
     * Last-known information (CR 113.7a) for each convoker in [convokedCreatures] that has left the
     * battlefield since it convoked this spell, stamped by `ZoneTransitionService` at the moment it
     * left. "Each creature that convoked this spell connives" (Lethal Scheme) still has a departed
     * convoker connive, and which object that was and who controlled it are read from here
     * (CR 701.50b). Empty while every convoker is still the object that convoked it.
     */
    val convokedLastKnown: Map<EntityId, EntitySnapshot> = emptyMap(),
    /**
     * Entity ids of cards discarded to pay this spell's additional discard cost
     * (`Costs.additional.DiscardCards(...)`). Read at resolution via
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.DiscardedAsCost] so a condition can
     * test the discarded card (now in the graveyard) — e.g. Grab the Prize's "if the discarded
     * card wasn't a land card". Empty when the spell carried no discard cost.
     */
    val discardedAsCostCards: List<EntityId> = emptyList(),
    /**
     * Cards revealed from hand to pay this spell's additional reveal cost
     * (`Costs.additional.RevealFromHand(...)`), each captured with its in-hand characteristics as
     * the cost was paid. Read at resolution via
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.RevealedAsCost] — Titan's Presence's
     * "the revealed card's power". Empty when the spell carried no reveal cost.
     */
    val revealedAsCostSnapshots: List<EntitySnapshot> = emptyList(),
    /**
     * Cards put from exile into a graveyard to pay this spell's additional cost
     * (`Costs.additional.PutFromExileIntoGraveyard(...)`), read at resolution via
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.PutIntoGraveyardAsCost].
     */
    val putIntoGraveyardAsCostSnapshots: List<EntitySnapshot> = emptyList(),
    /**
     * Entity ids of the cards exiled to pay this spell's additional exile cost
     * (`Costs.additional.ExileCards(...)`), recorded at payment time (CR 601.2h). The spell
     * counterpart of [ActivatedAbilityOnStackComponent.exiledAsCostCards] — read at resolution by
     * `CardSource.ExiledAsCost` and by `Conditions.ExiledAsCostHadSubtype` (Soul Exchange's "if
     * the exiled creature was a Thrull"). Empty when the spell carried no exile cost.
     */
    val exiledAsCostCards: List<EntityId> = emptyList(),
    /**
     * Last-known-info snapshots (Rule 113.7a) for the entries of [exiledAsCostCards] exiled **from
     * the battlefield**, captured before the zone change — a permanent exiled as a cost may be a
     * token that ceases to exist, or may have held its subtype only through a continuous effect.
     * Empty for exile costs paid from any other zone, where the exiled card is still a real object
     * whose printed characteristics answer the question.
     */
    val exiledAsCostSnapshots: List<EntitySnapshot> = emptyList(),
    /**
     * Permanents tapped to pay this spell's additional cost (`CostAtom.TapPermanents`, or a
     * variable tap cost), recorded at payment time (CR 601.2h). The spell counterpart of
     * [ActivatedAbilityOnStackComponent.tappedPermanents] — read at resolution by
     * `EffectTarget.TappedAsCost` (Swallow Whole's "the creature tapped to pay this spell's
     * additional cost"). Convoke taps are not costs of this kind; they live in [convokedCreatures].
     */
    val tappedPermanents: List<EntityId> = emptyList(),
    /**
     * Last-known-info snapshots (Rule 113.7a) for entities chosen at cost-pay time
     * that may later leave the battlefield before the spell resolves. Populated
     * when an [com.wingedsheep.sdk.scripting.AdditionalCost.ChooseEntity] step
     * has `captureSnapshot = true` — freezes the chosen entity's projected
     * power / toughness / subtypes / controller so downstream effects (e.g.
     * `DynamicAmount.EntityProperty(EffectTarget.PipelineTarget(…), …)`)
     * can read "values as they last existed on the battlefield" at resolution.
     */
    val chosenEntitySnapshots: List<EntitySnapshot> = emptyList(),
    val manaSpentWhite: Int = 0,  // Mana colors spent for mana-spent-gated triggers
    val manaSpentBlue: Int = 0,
    val manaSpentBlack: Int = 0,
    val manaSpentRed: Int = 0,
    val manaSpentGreen: Int = 0,
    val manaSpentColorless: Int = 0,
    /**
     * Producing-source subtype → count of mana carrying that subtype spent to cast this spell.
     * Read at resolution (and after it resolves onto the battlefield, via [ManaSpentReader]) by
     * `DynamicAmount.ManaSpentFromSubtype` — e.g. Bat Colony's "a 1/1 Bat for each mana from a Cave
     * spent to cast it". Empty when no tagged mana was spent. See
     * [com.wingedsheep.engine.state.components.player.ManaPoolComponent.manaBySubtype].
     */
    val manaSpentBySubtype: Map<com.wingedsheep.sdk.core.Subtype, Int> = emptyMap(),
    /**
     * Producing-source card type → count of mana from sources of that type spent to cast this
     * spell (Inga and Esika's "three or more mana from creatures"). Read via [ManaSpentReader].
     */
    val manaSpentByCardType: Map<com.wingedsheep.sdk.core.CardType, Int> = emptyMap(),
    /**
     * Mana from snow sources spent to cast this spell — the "{S} spent" of CR 107.4h. Read via
     * [ManaSpentReader] by `DynamicAmount.SnowManaSpent` (Berg Strider's "if {S} was spent").
     */
    val manaSpentSnow: Int = 0,
    /**
     * The colors of the snow mana in [manaSpentSnow] (colorless snow mana adds none). Read via
     * [ManaSpentReader] by `SpellCastPredicate.PaidWithSnowManaOfItsColors` (Boreal Outrider).
     */
    val manaSpentSnowColors: Set<Color> = emptySet(),
    /**
     * Per-color mana spent on the `{X}` portion of this spell, for a color-restricted X
     * (e.g. Soul Burn's "spend only black and/or red mana on X"). Read at resolution via
     * `DynamicAmount.ManaSpentOnX`. Empty when X was unrestricted or the spell has no X.
     */
    val manaSpentOnXByColor: Map<Color, Int> = emptyMap(),
    /**
     * Phyrexian mana symbols in this spell's cost the caster paid with life (CR 107.4f). Read at
     * resolution by compleated (CR 702.150a): the planeswalker enters with two fewer loyalty
     * counters per symbol. Zero for a spell that wasn't cast (a copy).
     */
    val phyrexianLifePips: Int = 0,
    /**
     * For split-layout cards (CR 709), the index of the face that was cast into
     * [com.wingedsheep.sdk.model.CardDefinition.cardFaces]. Threaded from
     * [com.wingedsheep.engine.core.CastSpell.faceIndex] so the resolution-time handler
     * can attach a [com.wingedsheep.engine.state.components.identity.RoomComponent] with
     * the correct face unlocked. `null` for normal single-face cards.
     */
    val faceIndex: Int? = null,
    /** The spell has both split halves; copied with the spell and cleared when it leaves the stack. */
    val castFused: Boolean = false,
    /**
     * The name of the one face this spell was cast as — a split half (CR 709.3b), an Adventure, an
     * Omen, a prepare spell — which is the only name it has on the stack. Null for a spell with its
     * card's own name, a fused one included. Copied with the spell; read through
     * [com.wingedsheep.engine.mechanics.ObjectNames.of].
     */
    val faceName: String? = null,
    /**
     * The "as you cast this spell" captures (CR 601.2i), by name, evaluated the moment this spell
     * finished being cast. Frozen here so the resolving effect reads the cast-time board via
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CapturedAtCast] (Lethal Exploit's "for
     * each modified creature you controlled as you cast this spell") or, for a 1/0 condition
     * capture, the `Conditions.CapturedAtCast(flag)` facade (Steer Clear's "if you
     * controlled a Mount as you cast this spell") even after the board has changed. Declared on the
     * card via the `captureAtCast` DSL. A copy (CR 707.10) wasn't cast, so it keeps only the
     * captures an announced division's pool reads (`AnnouncedDivision.poolCaptures`).
     */
    val castTimeValues: Map<String, Int> = emptyMap(),
    /** "Your next spell has …" keywords, effective for this stack object only. */
    val castKeywordGrants: Set<Keyword> = emptySet(),
) : Component {
    /** The player who cast this spell, whoever controls it now. Meaningless for a copy, which nobody cast. */
    val castBy: EntityId get() = originalCasterId ?: casterId
}

/**
 * [count] counters of [counterType] a resolving permanent spell enters with — bought as an additional
 * cost while casting, or put on the spell while it was on the stack (see
 * [SpellOnStackComponent.additionalEntryCounters]).
 */
@Serializable
data class AdditionalEntryCounters(
    val counterType: com.wingedsheep.sdk.core.CounterType,
    val count: Int
)

/**
 * Marks an entity as a triggered ability on the stack.
 */
@Serializable
data class TriggeredAbilityOnStackComponent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val effect: Effect,
    val description: String,
    /**
     * Definition-scoped identity of the ability that put this object on the stack, shared by every
     * copy of the same card and every future instance of it. Drives batch decisions and persistent
     * yields (see [com.wingedsheep.sdk.scripting.AbilityIdentity]). Null for synthesized sources
     * (e.g. spell copies on a fresh entity) that have no card definition behind them.
     */
    val abilityIdentity: com.wingedsheep.sdk.scripting.AbilityIdentity? = null,
    /** Optional human-readable description from `TriggeredAbility.descriptionOverride`,
     *  used when displaying the ability on the stack instead of the auto-generated effect text. */
    val descriptionOverride: String? = null,
    /**
     * Everything the trigger event said about why this ability fired (CR 603.2 / 603.10) — the
     * triggering entity and player, the damage amount, last-known power / counters / types, the
     * scry count, the clash outcome, the captured batch, … — carried whole. One record, not one
     * field per fact: a new trigger fact is a field on [com.wingedsheep.engine.event.TriggerContext]
     * and reaches resolution through here without touching this class. The last-known facts are
     * on the stack object (not just at detection) because CR 603.4's second check reads the same
     * intervening-"if" at resolution — Tom, Bert, and William's "if they were a creature" is the
     * worked example. Null for synthesized abilities (spell copies, chain copies) that no event fired.
     */
    val triggerContext: com.wingedsheep.engine.event.TriggerContext? = null,
    /**
     * The resolving ability's own X: the trigger's X ([com.wingedsheep.engine.event.TriggerContext.xValue]
     * — an `{X}` cycling cost, a megamorph turn-up) or, failing that, the X computed for display as
     * the ability went on the stack. Kept apart from [triggerContext] because it is not purely a
     * trigger fact.
     */
    val xValue: Int? = null,
    val damageDistribution: Map<EntityId, Int>? = null,  // Division announced as it went on the stack (CR 603.3d) — damage for DividedDamageEffect, counters for DistributeCountersAmongTargetsEffect
    val copyIndex: Int? = null,    // Which copy number this is (1, 2, 3...) for storm/copy effects
    val copyTotal: Int? = null,    // Total number of copies being created
    /**
     * The permanent whose `GrantTriggeredAbility` static granted this triggered ability (an
     * Equipment/Aura granting the ability to the attached creature). Read at resolution into
     * [com.wingedsheep.engine.handlers.EffectContext.granterId] so the effect can reference its
     * granter (CR 201.5a) — e.g. Dire Blunderbuss's "sacrifice an artifact other than Dire
     * Blunderbuss". Null for the source's own printed abilities.
     */
    val granterId: EntityId? = null,
    // Modal fields — populated when this triggered ability is a copy of a modal spell (700.2g).
    // Copies inherit the original's chosen modes; targets either inherit too (StormCopy default)
    // or are re-chosen by the copy controller while modes stay fixed.
    val chosenModes: List<Int> = emptyList(),
    val modeTargetsOrdered: List<List<ChosenTarget>> = emptyList(),
    val modeTargetRequirements: Map<Int, List<TargetRequirement>> = emptyMap(),
    /** Bound requirements for each occurrence, when the same owner-distributed mode repeats. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val modeTargetRequirementsOrdered: List<List<TargetRequirement>> = emptyList(),
    val modeDamageDistribution: Map<Int, Map<EntityId, Int>> = emptyMap(),
    /** Set when this triggered ability is a Saga chapter ability; on resolution the engine emits a
     *  SagaChapterResolvedEvent so "final chapter of a Saga resolves" triggers (Tom Bombadil) can fire. */
    val sagaChapterInfo: com.wingedsheep.engine.event.SagaChapterInfo? = null,
    /**
     * Pipeline state carried from a `ReflexiveTriggerEffect`'s action half (e.g. `Amass`'s army
     * reference, a discard's resolved count) into this synthetic reflexive ability's resolution —
     * merged into the built `EffectContext.pipeline` since the reflexive ability builds a fresh
     * context across the stack round-trip (CR 603.12). Null for ordinary triggered abilities.
     */
    val carriedPipeline: com.wingedsheep.engine.handlers.PipelineState? = null,
    /**
     * The source permanent's [com.wingedsheep.engine.state.components.identity.DoubleFacedComponent]
     * face-change tally the moment this ability was put onto the stack — CR 701.28f's clock. If the
     * source has turned over since, an instruction in this ability to transform *it* is ignored.
     * Null when the source is not a double-faced permanent, and for synthesized abilities (copies,
     * reflexive triggers) that carry no restriction.
     */
    val sourceFaceChanges: Int? = null,
    /** Battlefield visit that created this trigger, retained across source zone changes. */
    val sourceBattlefieldTimestamp: Long? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment =
        com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    /**
     * The source's characteristics as it last existed on the battlefield, stamped by
     * [com.wingedsheep.engine.handlers.effects.ZoneTransitionService] at its first departure while
     * this ability is on the stack — the triggered twin of
     * [ActivatedAbilityOnStackComponent.lastKnownSourceSnapshot]. Value reads of
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.Self] and target revalidation use it once
     * the source has gone, which is what keeps them right for a token source swept by CR 704.5d or
     * a source that has blinked back as a new object: Mentor's "target attacking creature with
     * lesser power" compares against the mentor creature's last-known power. Null while the source
     * remains the same battlefield object.
     */
    val lastKnownSourceSnapshot: EntitySnapshot? = null,
    /**
     * The ability's intervening-"if" clause (CR 603.4), carried onto the stack object because the
     * ability itself is no longer reachable by the time this resolves — the trigger has been
     * detected, the source may have left the battlefield, and the granting static may be gone.
     *
     * [com.wingedsheep.engine.mechanics.stack.StackResolver] evaluates it as the last thing before
     * the effect runs; false removes the object from the stack with an `AbilityFizzledEvent`.
     * Null for every ability with no intervening-"if", and for a
     * [com.wingedsheep.sdk.scripting.TriggeredAbility.triggerRestriction], which CR 603.2 checks
     * only when the trigger would fire.
     */
    val interveningIf: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
    /**
     * This object is a backup ability (CR 702.165) — [com.wingedsheep.sdk.scripting.TriggeredAbility.isBackup],
     * carried onto the stack because a "becomes the target of a backup ability" trigger reads the
     * targeting object, and an ability on the stack has no card data to say what it is. A copy
     * keeps it ([com.wingedsheep.engine.handlers.effects.stack.CopyTargetTriggeredAbilityExecutor.cloneAbility]).
     */
    val isBackup: Boolean = false,
    /** Original state trigger's lifecycle identity (CR 603.8); null on copies and event triggers. */
    val stateTriggerAbilityId: AbilityId? = null,
    /** Concrete rules text captured when the trigger fired, independent of later source changes. */
    val resolvingTriggeredAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null
) : Component {
    val hasTargets: Boolean = false  // Will be updated based on effect
}

/**
 * Marks an entity as an activated ability on the stack.
 */
@Serializable
data class ActivatedAbilityOnStackComponent(
    val sourceId: EntityId,
    val sourceName: String,
    val controllerId: EntityId,
    val effect: Effect,
    /** Snapshots of permanents sacrificed as additional cost (Rule 113.7a — last known info). */
    val sacrificedPermanents: List<EntitySnapshot> = emptyList(),
    val xValue: Int? = null,
    /**
     * The mana spent on the activation's mana cost, by type, so the resolving ability can ask
     * what was spent on it (Illusionary Mask). Copies keep it: a copy's costs weren't paid, but an
     * effect that copies an ability copies the choices made for it, and this is what they read.
     */
    val manaSpent: com.wingedsheep.engine.mechanics.mana.SpentMana =
        com.wingedsheep.engine.mechanics.mana.SpentMana(),
    val tappedPermanents: List<EntityId> = emptyList(),
    /** LKI snapshots for [tappedPermanents] — see [sacrificedPermanents]. */
    val tappedEntitySnapshots: List<EntitySnapshot> = emptyList(),
    /**
     * Cards exiled to pay this activation's cost, carried to resolution for
     * [com.wingedsheep.sdk.scripting.effects.CardSource.ExiledAsCost] ("copy those exiled cards").
     * Recorded per activation, so a second activation of the same ability never sees the first's.
     */
    val exiledAsCostCards: List<EntityId> = emptyList(),
    /**
     * Last-known snapshots (Rule 113.7a) of the entries of [exiledAsCostCards] exiled **from the
     * battlefield**, taken by the cost's zone transition — what
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.ExiledAsCost] reads "the exiled creature"
     * from, copiable values included (Curie, Emergent Intelligence). Empty for other exile costs.
     */
    val exiledAsCostSnapshots: List<EntitySnapshot> = emptyList(),
    /**
     * The players, planeswalkers or battles the attacking creatures returned to hand to pay this
     * activation's cost were attacking, in payment order — ninjutsu's "enters attacking the same
     * player, planeswalker, or battle as the creature that was returned" (CR 702.49c), read by a
     * `MoveToZoneEffect` with `EnteringAttackDefender.RETURNED_ATTACKER`. Captured before the
     * return, since the creature in hand is a new object with no combat state. Empty when the cost
     * returned no attacker.
     */
    val returnedAttackerDefenders: List<EntityId> = emptyList(),
    /**
     * Cards discarded to pay this activation's cost, carried to resolution for
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.DiscardedAsCost] ("the discarded card").
     * The activated-ability counterpart of [SpellOnStackComponent.discardedAsCostCards].
     */
    val discardedAsCostCards: List<EntityId> = emptyList(),
    /**
     * Mana costs of the cards milled to pay this activation's cost, captured as it was paid so a
     * later move of the card changes nothing (Charmed Pendant). Read by `ManaColorSource.MilledSymbols`.
     */
    val milledAsCostManaCosts: List<com.wingedsheep.sdk.core.ManaCost> = emptyList(),
    /** The activated-ability counterpart of [SpellOnStackComponent.putIntoGraveyardAsCostSnapshots]. */
    val putIntoGraveyardAsCostSnapshots: List<EntitySnapshot> = emptyList(),
    /**
     * How many counters this activation's costs removed, read at resolution as
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CountersRemovedAsCost] ("the number of
     * aim counters removed this way", Hankyu). Zero when the costs removed none.
     */
    val countersRemovedAsCost: Int = 0,
    val lifePaid: Int = 0,
    /**
     * Counters (kind → count) the source had the moment a self-exile /
     * self-sacrifice cost was paid (CR 113.7a). Captured before the cost wipes them so the
     * resolving effect can read the pre-cost count via
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.LastKnownSourceCounters] (Lost Isle Calling).
     */
    val lastKnownSourceCounters: Map<CounterType, Int> = emptyMap(),
    /**
     * Frozen source characteristics captured before a self-exile/self-sacrifice cost, or at its
     * first battlefield departure while this ability is on the stack. Value reads and target
     * revalidation use this snapshot once the original source object has departed; a later blink
     * must not substitute the returned object's characteristics. Null while the source remains
     * the same battlefield object.
     */
    val lastKnownSourceSnapshot: EntitySnapshot? = null,
    /**
     * The zone the ability was activated from — what [lastKnownSourceSnapshot] is a snapshot *of*,
     * so "an ability from a creature" (a permanent, Interdict) can tell a sacrificed creature from a
     * creature card that exiled itself from a graveyard.
     */
    val activatedFrom: Zone = Zone.BATTLEFIELD,
    /**
     * Entity ids of the Equipment/Auras that were attached to the source when a self-sacrifice /
     * self-exile cost was paid (CR 113.7a). Captured before the cost wipes the source's
     * `AttachmentsComponent`; read at resolution via
     * [com.wingedsheep.engine.handlers.EffectContext.lastKnownSourceAttachments] so
     * [com.wingedsheep.sdk.scripting.effects.CardSource.LastKnownEquipmentAttachedToSource] can
     * re-attach "an Equipment that was attached to it" (Zack Fair).
     */
    val lastKnownSourceAttachments: List<EntityId> = emptyList(),
    /**
     * The creature type published by a [com.wingedsheep.sdk.scripting.costs.CostAtom.RevealNotedCreatureType]
     * cost, captured at activation because the same cost usually sacrifices the source and takes
     * the note with it (CR 113.7a). Surfaced to the effect as
     * `EffectContext.chosenValues["chosenCreatureType"]`, the key
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtypeFromVariable] reads — so
     * "if target attacking creature token is the chosen type" is an ordinary filter test.
     * Null for every ability without that cost. Mirrors [lastKnownSourceCounters].
     */
    val revealedNotedCreatureType: String? = null,
    /** Card announced to determine X. Copies of the ability inherit the same choice. */
    val xCardId: EntityId? = null,
    val revealedOpponent: EntityId? = null,
    /** Optional human-readable description from `ActivatedAbility.descriptionOverride`,
     *  used when displaying the ability on the stack instead of the auto-generated effect text. */
    val descriptionOverride: String? = null,
    /**
     * Definition-scoped identity of the activated ability, shared by every copy of the same card
     * and every future instance of it. Drives batch decisions and persistent yields (see
     * [com.wingedsheep.sdk.scripting.AbilityIdentity]). Null unless activation lookup proved that
     * the concrete ability belongs to the source's current card definition; runtime, static, and
     * emblem grants, intrinsic mana abilities, and synthesized crew/saddle actions therefore carry
     * no identity.
     */
    val abilityIdentity: com.wingedsheep.sdk.scripting.AbilityIdentity? = null,
    /**
     * Concrete ability captured at activation, independent of definition ownership. Stack copies
     * retain this snapshot even if the source changes or the grant disappears before resolution.
     * Null for synthesized actions such as crew and saddle.
     */
    val activatedAbility: com.wingedsheep.sdk.scripting.ActivatedAbility? = null,
    /**
     * The permanent whose static ability granted this activated ability (the Equipment/Aura/permanent
     * bearing the `GrantActivatedAbility` static), captured at activation. Read at resolution into
     * [com.wingedsheep.engine.handlers.EffectContext.granterId] so the granted ability can name its
     * granter via [com.wingedsheep.sdk.scripting.targets.EffectTarget.GrantingSource] — e.g. Trusty
     * Boomerang's "Return [this Equipment] to its owner's hand". Null for abilities not granted by
     * a permanent's static ability.
     */
    val granterId: EntityId? = null,
    /**
     * The source permanent's [com.wingedsheep.engine.state.components.identity.DoubleFacedComponent]
     * face-change tally the moment this ability was put onto the stack — CR 701.28f's clock. If the
     * source has turned over since, an instruction in this ability to transform *it* is ignored.
     * Null when the source is not a double-faced permanent, and for synthesized abilities (copies,
     * reflexive triggers) that carry no restriction.
     */
    val sourceFaceChanges: Int? = null,
    /**
     * The source permanent's [com.wingedsheep.engine.state.components.battlefield.UntapCountComponent]
     * clock the moment this ability was put onto the stack. Effects it creates "for as long as
     * <source> remains tapped" hold only while the clock still reads this, so a source that
     * untapped before resolution leaves them inert (CR 611.2b). Null for synthesized abilities.
     */
    val sourceUntapCount: Int? = null,
    /** Objects revealed to pay this ability's hand reveal cost, public while it is on the stack. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val revealedHand: List<com.wingedsheep.engine.state.ObjectRef> = emptyList(),
    val sourceBattlefieldTimestamp: Long? = null,
    val objectReferences: com.wingedsheep.engine.handlers.ObjectReferenceEnvironment =
        com.wingedsheep.engine.handlers.ObjectReferenceEnvironment(),
    /**
     * Division chosen at activation (CR 601.2d) — damage for a `DividedDamageEffect` ability, counters
     * for a `DistributeCountersAmongTargetsEffect` one (target -> amount) — locked onto the stack
     * object so responding removal can't make the controller re-divide. Mirrors
     * [SpellOnStackComponent.damageDistribution]. Null for every other ability, and for a divided
     * ability whose controller left the division to resolution time.
     */
    val damageDistribution: Map<EntityId, Int>? = null,
    val chosenModes: List<Int> = emptyList(),
    val modeTargetsOrdered: List<List<ChosenTarget>> = emptyList(),
    val modeTargetRequirementsOrdered: List<List<TargetRequirement>> = emptyList(),
    val modeTargetRequirements: Map<Int, List<TargetRequirement>> = emptyMap()
) : Component {
    val activatedAbilityId: AbilityId?
        get() = activatedAbility?.id

    val hasTargets: Boolean = false  // Will be updated based on effect
}

/**
 * Legacy ability on stack component (for backwards compatibility).
 */
@Serializable
data class AbilityOnStackComponent(
    val sourceId: EntityId,
    val controllerId: EntityId,
    val abilityId: AbilityId,
    val effect: Effect
) : Component

/**
 * Targets chosen for a spell or ability.
 *
 * @property targets The chosen targets
 * @property targetRequirements The original target requirements, used for re-validation
 *           on resolution (Rule 608.2b — targets must still be legal when the spell/ability resolves)
 * @property targetEntryStamps Object-identity stamps for the permanent targets (CR 400.7),
 *           captured when the targets were chosen — see [capture].
 * @property targetingAttachmentHost The permanent the source Aura/Equipment was attached to when
 *           the ability was put on the stack with its targets (after its costs were paid, so a
 *           cost that sacrifices or unattaches the source leaves it null). A target requirement phrased relative to the source's host
 *           ("target creature that's blocking equipped creature", Plasma Caster) was satisfied
 *           against *that* creature, so the resolution re-check reads it too: the ability still
 *           resolves if the Equipment has since left or moved to another creature, and fizzles only
 *           when the target stops blocking the creature it was chosen against. Null for a source
 *           that wasn't attached to anything.
 */
@Serializable
data class TargetsComponent(
    val targets: List<ChosenTarget>,
    val targetRequirements: List<TargetRequirement> = emptyList(),
    val targetEntryStamps: Map<EntityId, Long> = emptyMap(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val targetObjectRefs: Map<EntityId, com.wingedsheep.engine.state.ObjectRef> = emptyMap(),
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val targetingAttachmentHost: EntityId? = null,
    /** "For each opponent, ... that player controls" binds a target to the specified player. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val requiredControllers: Map<EntityId, EntityId> = emptyMap(),
) : Component {

    /**
     * The same requirements with [newTargets] chosen in place of the current ones (a retarget), each
     * stamped as it becomes a target; a target in [keptIds] keeps the stamp it was chosen with, so one
     * that has left and come back stays illegal (CR 115.7d). The attachment host the requirements were first satisfied
     * against is kept, though a retarget's own legality check reads the source's current host —
     * the two differ only when the source was moved after the ability was put on the stack.
     */
    fun retargeted(
        state: GameState,
        newTargets: List<ChosenTarget>,
        keptIds: Set<EntityId> = emptySet(),
    ): TargetsComponent {
        val fresh = capture(state, newTargets, targetRequirements)
        return fresh.copy(
            targetingAttachmentHost = targetingAttachmentHost,
            requiredControllers = fresh.requiredControllers - keptIds + requiredControllers.filterKeys { it in keptIds },
            targetEntryStamps = fresh.targetEntryStamps - keptIds + targetEntryStamps.filterKeys { it in keptIds },
            targetObjectRefs = fresh.targetObjectRefs - keptIds + targetObjectRefs.filterKeys { it in keptIds },
        )
    }

    /** True when [targetId] is no longer the object that was targeted: it changed zones since (CR 400.7). */
    fun isDifferentObject(state: GameState, targetId: EntityId): Boolean =
        targetObjectRefs[targetId]?.let { !state.isCurrentObject(it) }
            ?: isDifferentObject(state, targetId, targetEntryStamps)

    companion object {
        /**
         * Build the component, snapshotting each permanent target's
         * [com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent]
         * as it is targeted.
         *
         * Entity ids survive zone round-trips in this engine, so "that id is still a creature on
         * the battlefield" doesn't prove the target is still the object that was targeted: a
         * permanent blinked in response (Personify, Cloudshift, bounce-and-recast) comes back as a
         * *new object* (CR 400.7), and a spell or ability that targeted the old one has an illegal
         * target — if that's its only target, it doesn't resolve (CR 608.2b). Comparing the entry
         * stamp at resolution is what makes that visible; see [isDifferentObject].
         *
         * Every path that chooses or *re-*chooses targets for a stack object goes through here
         * (putting a spell / triggered / activated ability on the stack, and the retarget
         * executors) — a target changed by Misdirection or Grip of Chaos is stamped at the moment
         * it becomes the new target. Copies inherit their source's stamps along with its targets.
         */
        fun capture(
            state: GameState,
            targets: List<ChosenTarget>,
            targetRequirements: List<TargetRequirement> = emptyList(),
            /** The stack object's source; its current attachment host becomes [targetingAttachmentHost]. */
            sourceId: EntityId? = null,
        ): TargetsComponent = TargetsComponent(
            targets = targets,
            targetRequirements = targetRequirements,
            requiredControllers = if (targetRequirements.any {
                it is TargetObject && it.differentControllers && it.dynamicMaxCount is DynamicAmount.PlayerCount
            }) {
                targets.filterIsInstance<ChosenTarget.Permanent>().mapNotNull { target ->
                    state.projectedState.getController(target.entityId)?.let { target.entityId to it }
                }.toMap()
            } else emptyMap(),
            targetingAttachmentHost = sourceId?.let {
                state.getEntity(it)
                    ?.get<com.wingedsheep.engine.state.components.battlefield.AttachedToComponent>()?.targetId
            },
            targetEntryStamps = targets.filterIsInstance<ChosenTarget.Permanent>()
                .filter { it.entityId in state.getBattlefield() }
                .associate { it.entityId to entryStamp(state, it.entityId) },
            targetObjectRefs = targets.mapNotNull { target ->
                val id = when (target) {
                    is ChosenTarget.Permanent -> target.entityId
                    is ChosenTarget.Spell -> target.spellEntityId
                    is ChosenTarget.Card -> target.cardId
                    is ChosenTarget.Player -> null
                }
                id?.let { state.objectRef(it) }?.let { it.entityId to it }
            }.toMap()
        )

        /**
         * True when [entityId] is no longer the object that was targeted — it left the battlefield
         * and returned between targeting and now (CR 400.7). Ids with no captured stamp (targets
         * chosen off the battlefield, or a stack object built before the stamps existed) are
         * treated as unchanged.
         */
        fun isDifferentObject(
            state: GameState,
            entityId: EntityId,
            capturedStamps: Map<EntityId, Long>
        ): Boolean {
            val captured = capturedStamps[entityId] ?: return false
            return entryStamp(state, entityId) != captured
        }

        /**
         * The permanent's battlefield-entry stamp, or 0 for a permanent that never got one —
         * boards assembled directly (test fixtures) rather than through a real ETB. Capture and
         * comparison read it the same way, so an unstamped permanent still registers as a new
         * object once it re-enters for real.
         */
        private fun entryStamp(state: GameState, entityId: EntityId): Long =
            state.getEntity(entityId)
                ?.get<com.wingedsheep.engine.state.components.battlefield.BattlefieldEntryTimestampComponent>()
                ?.timestamp
                ?: 0L
    }
}

/**
 * Represents a chosen target for a spell or ability.
 */
@Serializable
sealed interface ChosenTarget {
    @Serializable
    @SerialName("Player")
    data class Player(val playerId: EntityId) : ChosenTarget

    @Serializable
    @SerialName("Permanent")
    data class Permanent(val entityId: EntityId) : ChosenTarget

    @Serializable
    @SerialName("Card")
    data class Card(
        val cardId: EntityId,
        val ownerId: EntityId,
        val zone: Zone
    ) : ChosenTarget

    @Serializable
    @SerialName("Spell")
    data class Spell(val spellEntityId: EntityId) : ChosenTarget
}

/**
 * Additional context for spell resolution.
 */
@Serializable
data class SpellContextComponent(
    val additionalData: Map<String, String> = emptyMap()
) : Component

/**
 * One keyword a permanent spell hands to the permanent it becomes ([SpellOnStackComponent.entryKeywordGrants]),
 * lasting [duration] from the moment it enters. [sourceId] is what granted it (Tyvar Kell's emblem
 * trigger's source), shown as the grant's origin; null credits the spell itself (a mana rider,
 * whose producer may be long gone).
 */
@Serializable
data class EntryKeywordGrant(
    val keyword: String,
    val duration: com.wingedsheep.sdk.scripting.Duration,
    val sourceId: EntityId? = null,
)

/**
 * Marks a spell or ability on the stack as having been granted extra keywords (by enum name)
 * while it remains on the stack. Used by effects like Spinerock Tyrant that grant wither to
 * a copied or original spell. The component disappears with the spell entity when it leaves
 * the stack.
 */
@Serializable
data class SpellGrantedKeywordsComponent(
    val keywords: Set<String> = emptySet()
) : Component

/**
 * Riders attached to a spell *copy* that resolves into a token (CR 707.10f — a copy of a permanent
 * spell becomes a token as it resolves). Read by [com.wingedsheep.engine.mechanics.stack.StackResolver]
 * when the copy resolves into a permanent: [addedKeywords] are baked onto the resulting token's
 * base keywords, and — if [sacrificeAtStep] is set — a delayed trigger is registered to sacrifice
 * the token at the beginning of that step ([sacrificeOnlyOnControllersTurn] gates it to the
 * controller's turn). The spell-copy sibling of the same fields on
 * `CreateTokenCopyOfTargetEffect`; used for "Copy target creature spell you control. The copy gains
 * haste and 'At the beginning of the end step, sacrifice this token.'" (Choreographed Sparks).
 * [startingLoyalty], when set, is the loyalty a planeswalker token enters with in place of the
 * printed one ("The copy … has starting loyalty X", casualty X on Ob Nixilis, the Adversary).
 */
@Serializable
data class SpellCopyTokenRidersComponent(
    val addedKeywords: Set<Keyword> = emptySet(),
    val sacrificeAtStep: Step? = null,
    val sacrificeOnlyOnControllersTurn: Boolean = false,
    val startingLoyalty: Int? = null
) : Component

/**
 * Cast-this-way entry rider for a spell cast under a permission that carries rider fields: a
 * [com.wingedsheep.sdk.scripting.MayCastFromGraveyard] grant (The Tomb of Aclazotz), a forage or
 * linked-exile permission's finality counter, or a may-play permission's
 * [com.wingedsheep.engine.state.permissions.MayPlayPermission.entersTapped] (Kaldring, the
 * Rimestaff — [entersTapped]). The rider is frozen onto the stack spell at cast time — from the
 * *specific* grant that authorized the cast, so it survives grant expiry and is unambiguous when
 * several graveyard-cast grants are active. Read by
 * [com.wingedsheep.engine.mechanics.stack.StackResolver] when the spell resolves onto the
 * battlefield: the permanent enters with one [entersWithCounter] counter and gains
 * [addedSubtype] "in addition to its other types", and gains [grantedAbility] (Serra Paragon) for as
 * long as it stays on the battlefield. The component disappears with the spell entity when it leaves
 * the stack (countered / fizzled spells simply never apply it).
 */
@Serializable
@SerialName("com.wingedsheep.engine.state.components.stack.GraveyardCastRiderComponent")
data class CastThisWayEntryRiderComponent(
    val entersWithCounter: com.wingedsheep.sdk.core.CounterType? = null,
    val addedSubtype: String? = null,
    val grantedAbility: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    val exileOnLeave: Boolean = false,
    /** The grant's filters; the permanent enters tapped when it matches every one as it enters. */
    val entersTapped: List<com.wingedsheep.sdk.scripting.GameObjectFilter> = emptyList(),
) : Component

/**
 * The player a resolving permanent spell enters under when that isn't its controller — a
 * [com.wingedsheep.sdk.scripting.RedirectEntryController] ("if a creature would enter the
 * battlefield under an opponent's control, it enters under your control instead" — Gather
 * Specimens) applied to it. Stamped as the spell starts to resolve, *before* its as-enters
 * questions, so the new controller answers them (Clone's copy choice, devour, a chosen color) and
 * every enters-with replacement judges the entry under that player; `PermanentEntry` places it there.
 * Stripped as the spell becomes a permanent (or goes elsewhere instead).
 */
@Serializable
@SerialName("com.wingedsheep.engine.state.components.stack.EntryControllerComponent")
data class EntryControllerComponent(val playerId: EntityId) : Component

/**
 * Cipher (CR 702.99a): the resolving spell's controller chose to exile it encoded on [creatureId].
 * Stamped by [com.wingedsheep.engine.handlers.effects.stack.EncodeOnCreatureExecutor] as the last
 * step of the spell's resolution; `NonPermanentSpellResolver` reads it as the spell leaves the stack
 * — the card goes straight to exile, never the graveyard — and writes the encoding
 * ([com.wingedsheep.engine.state.components.battlefield.EncodedOnComponent]) once it lands there.
 */
@Serializable
data class CipherEncodeChoiceComponent(val creatureId: EntityId) : Component

/** A face-down permanent or card, or a spell cast face down: it has none of its card's abilities (CR 708.2). */
val com.wingedsheep.engine.state.ComponentContainer.isFaceDownObject: Boolean
    get() = has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() || get<SpellOnStackComponent>()?.castFaceDown == true
