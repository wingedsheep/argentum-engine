package com.wingedsheep.engine.core

import com.wingedsheep.engine.state.components.identity.RoomFaceId
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import com.wingedsheep.sdk.scripting.AlternativePaymentChoice
import com.wingedsheep.sdk.scripting.ChoiceSlot
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Sealed hierarchy of all game actions.
 * Actions are the inputs to the game engine.
 */
@Serializable
sealed interface GameAction {
    /** The player performing the action */
    val playerId: EntityId
}

// =============================================================================
// Priority Actions
// =============================================================================

/**
 * Player passes priority.
 */
@Serializable
@SerialName("PassPriority")
data class PassPriority(
    override val playerId: EntityId
) : GameAction

// =============================================================================
// Spell Actions
// =============================================================================

/**
 * Player casts a spell.
 *
 * @property playerId The player casting the spell
 * @property cardId The card being cast
 * @property targets Chosen targets for the spell (flat union of mode targets for modal spells —
 *           use [modeTargetsOrdered] to recover per-mode bindings)
 * @property xValue The value of X for X-cost spells
 * @property paymentStrategy How the player intends to pay the mana cost
 * @property alternativePayment Optional alternative payment choices (Delve, Convoke)
 * @property castFaceDown If true, cast as a face-down 2/2 creature for {3} (morph)
 * @property damageDistribution Pre-chosen damage distribution for DividedDamageEffect spells (target ID -> damage amount)
 * @property chosenModes Cast-time mode choices for modal spells (rules 700.2). Ordered; the same index
 *           may repeat when the [ModalEffect.allowRepeat] flag is set (Escalate/Spree).
 * @property modeTargetsOrdered Per-mode target bindings, aligned 1:1 with [chosenModes]. Required for
 *           choose-N modal spells so the resolution pipeline can resolve `ContextTarget(k)` inside each mode's scope.
 * @property modeDamageDistribution Per-mode DividedDamageEffect allocations (future — no current card uses this).
 */
@Serializable
@SerialName("CastSpell")
data class CastSpell(
    override val playerId: EntityId,
    val cardId: EntityId,
    val targets: List<ChosenTarget> = emptyList(),
    val xValue: Int? = null,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val alternativePayment: AlternativePaymentChoice? = null,
    val additionalCostPayment: AdditionalCostPayment? = null,
    val castFaceDown: Boolean = false,
    /**
     * Cast the card prototyped (CR 718.3): the spell uses the card's
     * [com.wingedsheep.sdk.scripting.KeywordAbility.Prototype] mana cost, colors, power and
     * toughness. Not an alternative cost, so it combines with [useAlternativeCost] or a free cast.
     */
    val castPrototyped: Boolean = false,
    /**
     * The optional-additional-cost mechanic this cast declares (CR 601.2b), or `null` when the
     * spell is cast without it — the single rail shared by every
     * [com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost] keyword: kicker,
     * multikicker, offspring, the pay-more-for-flash unlock, and bargain (CR 702.166b).
     *
     * The slot, rather than a bare "was kicked" boolean, *is* the mechanic's identity: it must equal
     * the [com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost.declaredSlot] of a
     * keyword the card actually has (the handler rejects the cast otherwise), it is stamped on the
     * spell and durably on the permanent it becomes, and payoffs key off it — so a bargained spell
     * is never mistaken for a kicked one.
     */
    val declaredCostSlot: ChoiceSlot? = null,
    /**
     * How many times the declared optional cost is paid (CR 601.2b "announces their intentions to
     * pay any or all of those costs"). Always 1 for a once-only cost; a repeatable one
     * ([com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost.multi] — replicate,
     * CR 702.56a) may declare more, and the handler charges the cost that many times over.
     * Ignored when [declaredCostSlot] is null.
     */
    val declaredCostTimes: Int = 1,
    /** How many payments use the second repeatable cost, e.g. granted replicate alongside printed replicate. */
    val declaredSecondCostTimes: Int = 0,
    /**
     * Which of the card's optional costs under [declaredCostSlot] this cast pays, by printed
     * position (0 = first). Only meaningful for a card that lists two costs under one slot —
     * "Kicker [A] and/or [B]" (CR 702.33b), where each kicker may be paid independently and the
     * spell is kicked if either is (CR 702.33d): `{0}`, `{1}`, or `{0, 1}`. Empty means *every*
     * cost under the slot, which is the only shape for a single-cost slot. Ignored when
     * [declaredCostSlot] is null.
     */
    val declaredCostIndices: Set<Int> = emptySet(),
    /** Explicit branches of named additional-cost choices; retained independently of payment. */
    val additionalCostChoices: Map<ChoiceSlot, Int> = emptyMap(),
    /**
     * Which way of paying the spell's either/or additional costs the caster announced (CR 601.2b) —
     * "sacrifice a creature or pay {3}{B}", "blight 2 or pay {1}" — as an index into
     * `CostLegs.of` over the costs the cast owes, or null to read it off [additionalCostPayment]
     * (a filled half's field says it was taken; none filled is the all-mana way, index 0).
     * Set by the handler from the caster's answer when [askCostLeg] asks for it.
     */
    val costLeg: Int? = null,
    /**
     * A cast an effect makes while it resolves (cascade, discover, "cast it without paying its mana
     * cost") has no client to announce how it pays an either/or additional cost, so an empty
     * payment would silently take the mana half. When true and [costLeg] is null, the handler asks
     * the caster which half before any cost is paid (CR 601.2b, 601.2f). It likewise asks for the X
     * of an additional cost when [xValue] is null — "sacrifice X creatures", "pay X life", "discard
     * X cards", any cost whose `SpellCostKind.announceableX` has one. An X inside an either/or cost
     * ("sacrifice X creatures or pay {3}", which no card prints) is asked once that half is chosen,
     * so for a spell with targets it comes after them.
     */
    val askCostLeg: Boolean = false,
    /**
     * Whether the spell's *optional* waterbend additional cost was elected (Avatar: The Last
     * Airbender — [com.wingedsheep.sdk.scripting.SpellWaterbendCost] with `optional = true`).
     * Always `false` for spells with no optional waterbend cost, and irrelevant for a *mandatory*
     * waterbend cost (always paid). When true, the handler adds the waterbend amount to the cost,
     * applies [alternativePayment]'s `tapForGenericPermanents` toward it, and stamps the
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.WATERBEND_PAID] flag so the effect can branch via
     * `Conditions.WaterbendWasPaid`.
     */
    val wasWaterbendPaid: Boolean = false,
    /**
     * The optional "pay any amount of mana" additional cost granted by an
     * [com.wingedsheep.sdk.scripting.AdditionalManaForEntryCounters] static the caster controls
     * (Chorus of the Conclave), announced while casting (CR 601.2b). `0` declines it. The handler
     * adds `{N}` generic to the total cost and rejects a non-zero amount when no such static applies
     * to this spell; the permanent the spell becomes enters with N extra counters.
     */
    val additionalManaForCounters: Int = 0,
    /** Battlefield cost-modifier instances elected during spell announcement. */
    val optionalCostPayments: List<CostModifierPayment> = emptyList(),
    /**
     * The opponent promised this spell's gift. Permanent spells offer a CastWithGift variant
     * per opponent. A promised instant or sorcery mode with no supplied recipient asks the
     * caster to choose one before payment. The recipient is independent of targets.
     */
    val giftRecipient: EntityId? = null,
    /** The opponent who chose the mode, recorded by the casting continuation. */
    val modeChooserId: EntityId? = null,
    /**
     * Cards in the caster's hand revealed and **spliced** onto this spell (CR 702.47a), in the order
     * their text will be added — the order the effects happen in, after the main spell's own effects
     * (CR 702.47b). Empty for the overwhelming majority of casts.
     *
     * Each id must name a card in the caster's hand that carries
     * [com.wingedsheep.sdk.scripting.KeywordAbility.Splice] whose `onto` quality the spell being cast
     * has, and no id may repeat — "you can't splice any one card onto the same spell more than once"
     * (CR 702.47b). The handler charges each card's splice cost as an additional cost and appends its
     * `spellEffect` / `targetRequirements` to the spell; the cards themselves stay in hand.
     */
    val splicedCardIds: List<EntityId> = emptyList(),
    val damageDistribution: Map<EntityId, Int>? = null,
    val useAlternativeCost: Boolean = false,
    val chosenModes: List<Int> = emptyList(),
    val modeTargetsOrdered: List<List<ChosenTarget>> = emptyList(),
    val modeDamageDistribution: Map<Int, Map<EntityId, Int>> = emptyMap(),
    val graveyardLifeCost: Int = 0,
    /**
     * Which graveyard-cast permission a [CastSpell] from the graveyard is using, when more than one
     * [com.wingedsheep.sdk.scripting.MayCastFromGraveyard] grant applies to the same card at once —
     * e.g. a free `Nonland` grant (Yawgmoth's Agenda) *and* The Tomb of Aclazotz's `Creature` grant
     * that makes the creature enter with a finality counter and become a Vampire. The applicable
     * grants can differ in their cast-this-way entry rider (and in `graveyardLifeCost`), so those
     * flags alone can't say which permission was clicked; without this discriminator the handler
     * auto-picks (rider-preferring) and silently imposes a drawback the player didn't choose. This
     * records the choice explicitly (CR 601.2b — the player announces the applicable permission as
     * part of casting), exactly as [alternativeCostType] does for alternative costs.
     *
     * `null` means "unspecified" — the handler falls back to its rider-preferring auto-pick. The
     * graveyard-cast enumerator stamps the chosen grant's rider (possibly the no-rider
     * `GraveyardCastRiderSelection()`), forage permission, per-type allowance or competing
     * once-per-turn play grant so those offers remain distinct from an unspecified cast.
     */
    val graveyardCastRider: GraveyardCastRiderSelection? = null,
    /**
     * Creatures tapped to pay Conspire's optional additional cost. When non-empty, must contain
     * exactly two distinct untapped creatures the caster controls that each share a color with
     * the spell being cast (CR 702.78). When empty, Conspire was not invoked.
     */
    val conspiredCreatures: List<EntityId> = emptyList(),
    /**
     * Creature sacrificed to pay Casualty's optional additional cost (CR 702.153). When non-null,
     * must be a creature the caster controls whose projected power is at least the spell's Casualty
     * threshold. When null, Casualty was not invoked.
     */
    val casualtyCreature: EntityId? = null,
    /**
     * Index into `cardDef.cardFaces` identifying which face of a split-layout card is being
     * cast (CR 709.3a — only the chosen half is put on the stack and evaluated for legality).
     * `null` for normal single-face cards. Required for SPLIT cards; the cast handler reads
     * the face's mana cost and the resulting permanent enters the battlefield with that
     * face's door unlocked (CR 709.5d).
     */
    val faceIndex: Int? = null,
    /** Cast both halves of a card with fuse from hand as one spell. Mutually exclusive with faceIndex. */
    val castFused: Boolean = false,
    /**
     * Invokes a `MayCastWithoutPayingManaCost` battlefield permission (e.g. Weftwalking): cast
     * the spell for {0} via the "without paying its mana cost" alternative cost. Per CR 118.9a
     * only one alternative cost can apply to a cast, so this is mutually exclusive with
     * [useAlternativeCost]; distinguishing the two via separate flags is what lets the player
     * choose between this free cast and any other alt cost (Jodah's `GrantAlternativeCastingCost`,
     * flashback, harmonize, warp, evoke, impending, `selfAlternativeCost`) when both are legal.
     * The enumerator emits a separate `CastWithoutPayingManaCost` action per granted permission.
     */
    val useWithoutPayingManaCost: Boolean = false,
    /**
     * When [useAlternativeCost] is true, identifies *which* alternative cost the player chose.
     *
     * A card can have more than one alternative cost available simultaneously for the same
     * card+zone — most commonly when a battlefield static grants warp to a card that already
     * has evoke/impending/a self-alternative cost (e.g. Tannuk, Steadfast Second granting warp
     * to a red evoke creature in hand). Because every alternative-cost legal action sets
     * `useAlternativeCost = true`, that flag alone can't say which one was clicked, so the
     * handler would otherwise fall back to a fixed priority order and silently charge the wrong
     * cost. This discriminator records the choice explicitly (CR 601.2b/601.2f — the player
     * announces the alternative cost as part of casting).
     *
     * `null` means "unspecified" — the handler falls back to its legacy priority chain. The
     * legal-action enumerators always stamp it; only hand-constructed actions (some tests,
     * synthesized free casts) leave it null. Mirrors how [useWithoutPayingManaCost] was split
     * out as its own flag for the same reason (CR 118.9a — only one alternative cost per cast).
     */
    val alternativeCostType: AlternativeCostType? = null,
    /**
     * Whose alternative cost this cast uses when several permanents grant one (Jodah's five colors,
     * Conspiracy Unraveler's collected evidence), echoed from the legal action. Read when
     * [alternativeCostType] is `GRANTED`, or `BLITZ` for a card with several instances of blitz;
     * null takes the first that covers the spell, a printed one before a granted one.
     */
    val alternativeCostSource: EntityId? = null,
    /**
     * The permanent granting the beam me up this cast uses (Scotty), echoed from the legal action;
     * null for the card's printed beam me up. Read only when [alternativeCostType] is `BEAM_ME_UP`.
     */
    val beamMeUpSource: EntityId? = null,
    /** The selected escape cost, echoed from a legal action and checked against current abilities. */
    val escapeAbility: com.wingedsheep.sdk.scripting.KeywordAbility.Escape? = null,
    /** The selected flashback cost. The server verifies the complete cost against live grants. */
    val flashbackAbility: com.wingedsheep.sdk.scripting.KeywordAbility.Flashback? = null,
    /** The selected harmonize payment, checked against the card's live abilities. */
    val harmonizeAbility: com.wingedsheep.sdk.scripting.KeywordAbility.Harmonize? = null,
    /**
     * How many of [targets] each of the spell's target requirements owns, in requirement order —
     * the boundaries between its instances of the word "target" (CR 601.2c), which a flat list loses
     * when an "up to N" group is only partly filled. `null` lets the engine infer them: groups fill
     * as fully as they legally can, earlier groups first. A client that knows the boundaries should
     * send them; an inferred split is the legal one, but not always the one the player meant.
     */
    val targetGroupCounts: List<Int>? = null,
    /**
     * Which cast-this-way rider the caster wants when several top-of-library permissions with
     * different riders cover this spell (Mikey & Don's counter, Thundermane Dragon's haste): a spell
     * is cast through one permission, so it gets one of them. The enumerator offers one cast per
     * rider. `null` lets the engine pick. Only a permission that really covers the cast supplies a
     * rider, so naming any other one does nothing.
     */
    val topLibraryCastRider: com.wingedsheep.sdk.scripting.effects.ManaSpellRider? = null,
    /** Use this card's flash permission with delayed sacrifice. Null prefers a free timing grant. */
    val useFlashSacrifice: Boolean? = null,
    /** Choose the second fixed price when a card in exile has two foretell costs. */
    val useOtherFixedCost: Boolean = false,
    /** The creature type chosen during announcement, before paying for the spell. */
    val chosenCreatureType: String? = null,
    /**
     * Internal resume marker: the opponent who picked this spell's targets "of an opponent's choice"
     * (Evangelize), now merged into [targets]. Until it is set, [targets] holds only the caster's own
     * and the cast pauses for the opponent's; a target that opponent has to control is then bound to
     * them. Only the engine's resumer sets it, re-entering via execute(); validate() rejects a
     * client action that carries it, as for [ActivateAbility.opponentTargetChooserId].
     */
    val opponentTargetChooserId: EntityId? = null,
) : GameAction

/**
 * Identity of the [com.wingedsheep.sdk.scripting.MayCastFromGraveyard] permission a graveyard
 * [CastSpell] is being cast under, captured as its cast-this-way entry rider so the handler can tell
 * apart two permissions that both apply to the same card (see [CastSpell.graveyardCastRider]). The
 * no-argument value `GraveyardCastRiderSelection()` is the explicit "no rider" choice (a free grant
 * such as Yawgmoth's Agenda), distinct from a `null` [CastSpell.graveyardCastRider] ("unspecified").
 */
@Serializable
data class GraveyardCastRiderSelection(
    val entersWithCounter: com.wingedsheep.sdk.core.CounterType? = null,
    val addedSubtype: String? = null,
    /**
     * The instant/sorcery-side rider (Bilbo, Thief in the Night's "exile it instead"; a granted
     * jump-start's "exile it instead of putting it anywhere else"). Part of the identity for the same
     * reason the two entry-rider fields are: Bilbo's grant carries no *entry* rider, so without this
     * it would be indistinguishable from a plain free grant such as Yawgmoth's Agenda when both apply
     * to one card, and the handler's auto-pick could apply or skip the exile the player didn't choose.
     */
    val exileCastThisWay: com.wingedsheep.sdk.scripting.CastThisWayExile =
        com.wingedsheep.sdk.scripting.CastThisWayExile.NONE,
    /**
     * The grant's own additional cost (a continuous retrace grant — Six's "discard a land card").
     * Part of the identity so a player holding both a free grant and a retrace grant picks which
     * one they cast through — and thus whether they discard — rather than the handler choosing.
     */
    val additionalCost: AdditionalCost? = null,
    /**
     * The granted-ability entry rider (Serra Paragon's "it gains 'When this permanent is put into a
     * graveyard from the battlefield, exile it and you gain 2 life.'"). Part of the identity so a
     * player holding a riderless grant beside it picks whether their permanent takes the ability.
     */
    val grantedAbilityOnEntry: com.wingedsheep.sdk.scripting.TriggeredAbility? = null,
    /** Distinguish a one-shot grant relaxing colored costs from a normal-cost permission. */
    val withAnyManaColor: Boolean = false,
    /** A permanent played under this permission is exiled if it would leave the battlefield. */
    val exileOnLeave: Boolean = false,
    val entersTapped: Boolean = false,
    /** Use the permission that requires foraging and gives the creature a finality counter. */
    val forage: Boolean = false,
    /** Spend a per-type graveyard play allowance for this permanent type. */
    val permanentType: com.wingedsheep.sdk.core.CardType? = null,
    /** Choose this once-per-turn play grant when a per-type allowance could also pay. */
    val oncePerTurnPlaySource: EntityId? = null,
)

/**
 * Which alternative casting cost a [CastSpell] with `useAlternativeCost = true` is using. Lets the
 * handler honor the player's explicit choice instead of guessing by priority when several
 * alternative costs are legal for the same card at once (CR 118.9a — only one may apply).
 */
@Serializable
enum class AlternativeCostType {
    /** Flashback ([com.wingedsheep.sdk.scripting.KeywordAbility.Flashback]) — graveyard. */
    FLASHBACK,
    /** Graveyard cast for mana plus returning a creature; exiled on every stack exit. */
    BEAM_ME_UP,
    /** Harmonize ([com.wingedsheep.sdk.scripting.KeywordAbility.Harmonize], printed or granted) — graveyard. */
    HARMONIZE,
    /**
     * Mayhem ([com.wingedsheep.sdk.scripting.KeywordAbility.Mayhem], printed or granted, CR 702.187)
     * — graveyard, at the spell's normal timing, only if you discarded the card this turn. Pays the
     * mayhem mana instead of the mana cost. Unlike [FLASHBACK]/[HARMONIZE] the spell is NOT exiled
     * on resolution.
     */
    MAYHEM,
    /**
     * Escape ([com.wingedsheep.sdk.scripting.KeywordAbility.Escape], CR 702.138) — graveyard, at the
     * spell's normal timing. Pays the escape mana instead of the mana cost plus its bundled
     * non-mana half (usually "exile N other cards from your graveyard"). Like [MAYHEM] and unlike
     * [FLASHBACK]/[HARMONIZE] the spell is NOT exiled on resolution; a resolving permanent is
     * marked as having escaped (CR 702.138b).
     */
    ESCAPE,
    /**
     * Disturb ([com.wingedsheep.sdk.scripting.KeywordAbility.Disturb], CR 702.146) — graveyard, at
     * the *back* face's normal timing. Pays the disturb mana instead of the mana cost and puts the
     * card on the stack transformed (back face up, CR 712.8c), so the spell's type line, targets and
     * abilities are the back face's. Like [MAYHEM] and unlike [FLASHBACK]/[HARMONIZE], the card is
     * not exiled on resolution.
     */
    DISTURB,
    /** Warp ([com.wingedsheep.sdk.scripting.KeywordAbility.Warp], printed or granted) — hand (graveyard if opted in). */
    WARP,
    /**
     * Dash ([com.wingedsheep.sdk.scripting.KeywordAbility.Dash], CR 702.109) — hand only. The
     * resulting permanent gains haste and returns to its owner's hand at the beginning of the
     * next end step, tracked by `DashedComponent` + a delayed trigger (mirrors Warp's shape,
     * but returns to hand instead of exiling, and grants haste while the marker persists).
     */
    DASH,
    /**
     * Surge ([com.wingedsheep.sdk.scripting.KeywordAbility.Surge], CR 702.117) — offered from the
     * hand (an engine limit: the zone-cast permissions don't offer keyword alternative costs; the
     * rule itself names no zone), at the spell's normal timing, only once the caster or a teammate has cast another spell this turn.
     * Pays the surge mana instead of the mana cost; the spell (and the permanent it becomes) is
     * stamped `ChoiceSlot.SURGE_CAST` for its "if its surge cost was paid" riders.
     */
    SURGE,
    /**
     * Prowl ([com.wingedsheep.sdk.scripting.KeywordAbility.Prowl], CR 702.76) — offered from the
     * hand (the same engine limit as [SURGE]), at the spell's normal timing, only once a source the
     * caster controlled dealt combat damage to a player this turn while it shared a creature type
     * with the spell. Pays the prowl mana instead of the mana cost; the spell (and the permanent it
     * becomes) is stamped `ChoiceSlot.PROWL_CAST` for its "if its prowl cost was paid" riders.
     */
    PROWL,
    /**
     * Blitz ([com.wingedsheep.sdk.scripting.KeywordAbility.Blitz], CR 702.152) — hand, or the
     * graveyard through `MayCastSelfFromZones(castUsing = Keyword.BLITZ)` (Tenacious Underdog). Pays
     * the blitz mana plus any bundled non-mana cost. The resulting permanent carries
     * `BlitzedComponent`: haste and "when this dies, draw a card" while it's there, and a delayed
     * trigger sacrifices it at the beginning of the next end step.
     */
    BLITZ,
    /** Evoke ([com.wingedsheep.sdk.scripting.KeywordAbility.Evoke]) — hand. */
    EVOKE,
    BESTOW,
    /**
     * Mutate ([com.wingedsheep.sdk.scripting.KeywordAbility.Mutate], CR 702.140) — pays the mutate
     * cost and makes the spell a *mutating creature spell* targeting a non-Human creature with the
     * same owner; see [com.wingedsheep.engine.mechanics.MutateCasts].
     */
    MUTATE,
    /**
     * Emerge ([com.wingedsheep.sdk.scripting.KeywordAbility.Emerge], CR 702.119) — hand, at the
     * spell's normal timing. Pays the emerge mana *reduced by the sacrificed creature's mana value*
     * (generic portion only) instead of the mana cost, plus sacrifices that creature
     * ([CastSpell.additionalCostPayment] `sacrificedPermanents`). Unlike every other alternative
     * cost here the mana actually charged depends on the non-mana choice, so the enumerator only
     * offers creatures that leave the reduced cost payable.
     */
    EMERGE,
    /**
     * Sneak ([com.wingedsheep.sdk.scripting.KeywordAbility.Sneak], CR 702.190) — hand,
     * legal only during the active player's declare blockers step. Pays the sneak mana
     * plus returns an unblocked attacker you control to hand
     * ([CastSpell.additionalCostPayment] `bouncedPermanents`).
     */
    SNEAK,
    /**
     * Web-slinging ([com.wingedsheep.sdk.scripting.KeywordAbility.WebSlinging], CR 702.188) — hand,
     * at the spell's normal timing. Pays the web-slinging mana plus returns a tapped creature you
     * control to its owner's hand ([CastSpell.additionalCostPayment] `bouncedPermanents`).
     */
    WEB_SLINGING,
    /** Impending ([com.wingedsheep.sdk.scripting.KeywordAbility.Impending]) — hand. */
    IMPENDING,
    /**
     * Cleave ([com.wingedsheep.sdk.scripting.KeywordAbility.Cleave], CR 702.148) — hand. Pays the
     * cleave mana instead of the mana cost; the paid branch swaps in the spell's brackets-removed
     * effect/target variant ([com.wingedsheep.sdk.model.CardScript.cleaveSpellEffect] /
     * `cleaveTargetRequirements`).
     */
    CLEAVE,
    /**
     * Overload ([com.wingedsheep.sdk.scripting.KeywordAbility.Overload], CR 702.96) — hand. Pays the
     * overload mana instead of the mana cost; the spell has no targets (CR 702.96b) and resolves with
     * its "each" variant ([com.wingedsheep.sdk.model.CardScript.overloadSpellEffect]).
     */
    OVERLOAD,
    /**
     * Awaken ([com.wingedsheep.sdk.scripting.KeywordAbility.Awaken], CR 702.113) — hand. Pays the
     * awaken mana instead of the mana cost; the paid branch appends the awaken spell ability — its
     * "target land you control" after the spell's own targets and its counters-and-animate effect
     * after the spell's own effect ([com.wingedsheep.engine.handlers.actions.spell.awakenOf]).
     */
    AWAKEN,
    /**
     * Miracle ([com.wingedsheep.sdk.scripting.KeywordAbility.Miracle], printed or granted) — hand,
     * cast only by the miracle trigger as it resolves ([com.wingedsheep.sdk.scripting.Miracle],
     * CR 702.94a). Never enumerated, and refused when a player submits it.
     */
    MIRACLE,
    /** A card's own `selfAlternativeCost` (e.g. Zahid's "tap an untapped artifact") — hand. */
    SELF_ALTERNATIVE,
    /** A battlefield-granted alternative cost (e.g. Jodah's {W}{U}{B}{R}{G}) — `GrantAlternativeCastingCost`. */
    GRANTED,
    /**
     * A card's own priced cast-from-zone permission — `MayCastSelfFromZones.alternativeManaCost`
     * ("You may cast this card from your graveyard by paying {2}{W} rather than paying its mana
     * cost", Raffine's Guidance; Squee, Dubious Monarch) — graveyard/exile. Announced so a plain
     * cast from the same zone still reaches another permission (Muldrotha, Lurrus) at the printed cost.
     */
    SELF_ZONE,

    /**
     * The **back face** of a modal double-faced card whose back is a permanent
     * ([com.wingedsheep.engine.mechanics.ModalDfcCasts], CR 712.11b) — hand, at the *back* face's
     * normal timing. Jennifer Walters // The Sensational She-Hulk and the rest of the Marvel Super
     * Heroes hero cycle.
     *
     * Not really an alternative cost — CR 712.11b calls it choosing which face you are casting, and
     * the cost charged is that face's own printed mana cost. It rides this enum because it needs
     * exactly the [DISTURB] plumbing: the card goes on the stack transformed (back face up), so the
     * spell's type line, timing, targets, P/T and abilities are the back face's, and it resolves
     * onto the battlefield still back face up (CR 712.13). It differs from [DISTURB] in the zone
     * (hand, not graveyard), in where the cost comes from, and in mana value — CR 712.8f gives a
     * modal back face its *own* mana value, where CR 712.8e would keep the front's.
     */
    MODAL_BACK_FACE;

    /**
     * The keyword naming this alternative cost, as a `ModifySpellCost.castUsing` scopes a cost
     * modifier to it ("dash costs you pay cost {2} less", Warbringer), or null for a cost no such
     * modifier can name. Only the keywords in `ModifySpellCost.CAST_USING_KEYWORDS` are mapped —
     * widen both together.
     */
    val castUsing: Keyword?
        get() = when (this) {
            FLASHBACK -> Keyword.FLASHBACK
            DASH -> Keyword.DASH
            BLITZ -> Keyword.BLITZ
            else -> null
        }
}

/**
 * Defines how a player intends to pay the mana cost of a spell or ability.
 *
 * This allows the engine to support both:
 * - **Auto-tap**: The engine automatically selects lands to tap (smooth UX for casual play)
 * - **Manual payment**: The player has already floated mana via ActivateAbility actions (hardcore mode)
 */
@Serializable
sealed interface PaymentStrategy {
    /**
     * Engine automatically calculates the best lands/mana sources to tap.
     * The engine will emit TappedEvents for each source used.
     */
    @Serializable
    @SerialName("AutoPay")
    data object AutoPay : PaymentStrategy

    /**
     * Player has already activated mana abilities manually.
     * Engine verifies the ManaPool has sufficient mana and deducts it.
     */
    @Serializable
    @SerialName("FromPool")
    data object FromPool : PaymentStrategy

    /**
     * Advanced: Player specifies exactly which mana abilities to activate.
     * The engine activates these abilities and uses the resulting mana.
     *
     * @property manaAbilitiesToActivate Entity IDs of permanents whose mana abilities to activate
     */
    @Serializable
    @SerialName("Explicit")
    data class Explicit(
        val manaAbilitiesToActivate: List<EntityId>,
        /** Multiset of Phyrexian pip colors paid with 2 life each instead of mana. */
        val phyrexianLifePayments: List<com.wingedsheep.sdk.core.Color> = emptyList()
    ) : PaymentStrategy
}

// =============================================================================
// Ability Actions
// =============================================================================

/**
 * Player activates an ability.
 *
 * @property playerId The player activating the ability
 * @property sourceId The permanent whose ability is being activated
 * @property abilityId The ID of the ability being activated
 * @property targets Chosen targets for the ability's effect
 * @property costPayment Payment choices for costs (sacrifice, etc.)
 * @property manaColorChoice Color chosen for "add one mana of any color" abilities
 * @property damageDistribution Pre-chosen damage distribution for a
 *           [com.wingedsheep.sdk.scripting.effects.DividedDamageEffect] ability (target ID ->
 *           damage amount). The activated-ability twin of [CastSpell.damageDistribution]: CR 601.2d
 *           has the division chosen **as the ability is activated**, not when it resolves, so
 *           opponents responding by removing a target lose that damage entirely rather than letting
 *           the controller re-divide (Chandra, Flameshaper's −4). Omitted for every other ability;
 *           when the ability itself defines X, multiple damage targets require a division.
 *           One target receives the entire announced amount. Older chosen-X activations can
 *           still fall back to a resolution-time `DistributeDecision`.
 */
@Serializable
@SerialName("ActivateAbility")
data class ActivateAbility(
    override val playerId: EntityId,
    val sourceId: EntityId,
    val abilityId: AbilityId,
    val targets: List<ChosenTarget> = emptyList(),
    val costPayment: AdditionalCostPayment? = null,
    val manaColorChoice: Color? = null,
    val xValue: Int? = null,
    val repeatCount: Int = 1,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val alternativePayment: AlternativePaymentChoice? = null,
    val damageDistribution: Map<EntityId, Int>? = null,
    /**
     * Internal resume marker for "… of an opponent's choice" targets (Cuombajj Witches). On the
     * first pass the handler pauses to let an opponent pick the opponent-chosen target(s); the
     * resumer re-enters [com.wingedsheep.engine.handlers.actions.ability.ActivateAbilityHandler.execute]
     * with those targets merged into [targets] and this flag set, so the opponent-target pause is
     * not raised a second time. Only the engine's resumer sets it (re-entering via execute()
     * directly); ActivateAbilityHandler.validate() rejects any client-submitted action that carries
     * it, so it can't be used to skip the opponent-target pause.
     */
    val opponentTargetsChosen: Boolean = false,
    /**
     * Internal, set by the same resumer: the opponent who chose those targets. A target "of an
     * opponent's choice they control" (Magus of the Arena) has to stay under this player's control,
     * so the requirement that goes on the stack is bound to them. Rejected from a client like
     * [opponentTargetsChosen].
     */
    val opponentTargetChooserId: EntityId? = null,
    /** Per-requirement target counts, as for [CastSpell.targetGroupCounts]. */
    val targetGroupCounts: List<Int>? = null,
    /** Null requests announcement-time mode selection; an empty list explicitly chooses none. */
    val chosenModes: List<Int>? = null,
    /** Explicit per-requirement target counts for each mode occurrence. */
    val modeTargetGroupCountsOrdered: List<List<Int>> = emptyList(),
    /** Per-mode target bindings, aligned with chosenModes, in addition to outer ability targets. */
    val modeTargetsOrdered: List<List<ChosenTarget>> = emptyList(),
    /** Decline the optional {0} alternative and pay the ordinary power-up cost, including reductions. */
    val payPrintedCost: Boolean = false,
    /** Player whose state defines X for this activation. This is an announcement, not a target. */
    val xPlayerId: EntityId? = null,
    /** Exiled card whose mana value defines X. The announcement does not target the card. */
    val xCardId: EntityId? = null,
) : GameAction {
    val xChoiceId: EntityId? get() = xPlayerId ?: xCardId

    companion object {
        // The hand menu uses an ability id as its wire handle. This is a permission on the
        // card, never an activated ability that could be copied, countered or prohibited.
        internal val DISCARD_FROM_HAND = AbilityId("special_discard_from_hand")
    }
}

// =============================================================================
// Cycling Actions
// =============================================================================

/**
 * Player cycles a card from their hand.
 *
 * Cycling is an activated ability that can be activated from hand.
 * The player pays the cycling cost, discards the card, and draws a card.
 *
 * @property playerId The player cycling the card
 * @property cardId The card being cycled
 * @property xValue The announced value of X for a cycling cost containing `{X}` (Webstrike Elite's
 *   "Cycling {X}{G}{G}"), chosen as the ability is activated (CR 107.3a). Null on the legal-actions
 *   submission path — the handler then raises a ChooseNumberDecision and re-enters with it bound.
 *   Ignored for cycling costs without `{X}`.
 * @property grantedBy Which cycling ability to activate: null for the card's printed cycling, else
 *   the permanent whose `GrantCyclingToCardsInHand` grants it (Rhet-Tomb Mystic). A card with both
 *   has two cycling abilities and the legal-actions list offers one action per distinct cost.
 * @property costPayment The permanents chosen for a "Cycling—Sacrifice a land" cost (Edge of Autumn),
 *   in `sacrificedPermanents`. Null on a bare submission — the handler then asks when there is a real
 *   choice. Ignored when the cycling cost has no sacrifice.
 */
@Serializable
@SerialName("CycleCard")
data class CycleCard(
    override val playerId: EntityId,
    val cardId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val xValue: Int? = null,
    val grantedBy: EntityId? = null,
    val costPayment: AdditionalCostPayment? = null,
    /** Decline an available {0} alternative and pay the ordinary cycling cost. */
    val payPrintedCost: Boolean = false
) : GameAction

/**
 * Player plots a card from their hand (Outlaws of Thunder Junction, CR 718).
 *
 * Plot is a special action — does not use the stack, sorcery-speed only. The player
 * pays the plot cost from the [KeywordAbility.Plot][com.wingedsheep.sdk.scripting.KeywordAbility.Plot]
 * ability and exiles the card from their hand. The exiled card is marked plotted
 * (see [com.wingedsheep.engine.state.components.identity.PlottedComponent]) and may
 * be cast from exile without paying its mana cost on a later turn.
 *
 * @property playerId The player plotting the card
 * @property cardId The card being plotted
 */
@Serializable
@SerialName("PlotCard")
data class PlotCard(
    override val playerId: EntityId,
    val cardId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay
) : GameAction

/**
 * Player foretells a card from their hand (Kaldheim, CR 702.143).
 *
 * Foretell is a special action — does not use the stack, taken any time the player has
 * priority during their turn. The player pays the fixed {2} foretell setup cost and
 * exiles the card from their hand *face down*. The exiled card is marked foretold
 * (see [com.wingedsheep.engine.state.components.identity.ForetoldComponent]) and may be
 * cast from exile for its foretell cost — carried by the card's
 * [KeywordAbility.Foretell][com.wingedsheep.sdk.scripting.KeywordAbility.Foretell] — on a
 * later turn (not the turn it was foretold).
 *
 * @property playerId The player foretelling the card
 * @property cardId The card being foretold
 */
@Serializable
@SerialName("ForetellCard")
data class ForetellCard(
    override val playerId: EntityId,
    val cardId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay
) : GameAction

/**
 * Player pays a static ability's opt-out cost to ignore that permanent's effect until end of turn
 * (CR 116.2d) — "Any player may pay {2} for that player to ignore this effect until end of turn"
 * (Leonin Arbiter, on [com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries.ignoreCost]).
 *
 * A special action: it doesn't use the stack and can't be responded to. Legal any time the player
 * has priority, for each permanent whose effect binds them and that they haven't already paid for
 * this turn. Tracked on the payer by
 * [com.wingedsheep.engine.state.components.player.IgnoresStaticEffectsComponent].
 *
 * @property playerId The player paying (and the only one freed)
 * @property sourceId The permanent whose effect they ignore
 */
@Serializable
@SerialName("IgnoreStaticEffect")
data class IgnoreStaticEffect(
    override val playerId: EntityId,
    val sourceId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val sacrificeId: EntityId? = null,
    /** The cards the payer chose from their graveyard instead of sacrificing a permanent. */
    val exiledCards: List<EntityId> = emptyList(),
) : GameAction

/**
 * Player pays a delayed trigger's stop cost to remove it before it triggers (CR 116.2c) — "unless
 * that player or that planeswalker's controller pays {U} before that step" (Quenchable Fire, on
 * [com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect.stopCost]).
 *
 * A special action: it doesn't use the stack and can't be responded to, and the player keeps
 * priority. Legal any time the named payer has priority while the trigger is still waiting.
 *
 * @property playerId The player paying
 * @property delayedTriggerId The waiting delayed trigger's id
 */
@Serializable
@SerialName("StopDelayedTrigger")
data class StopDelayedTrigger(
    override val playerId: EntityId,
    val delayedTriggerId: String,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay
) : GameAction

/**
 * Player pays {3} to put their revealed companion from outside the game into their hand
 * (CR 702.139a, 116.2g).
 *
 * A special action: it doesn't use the stack and can't be responded to. Legal any time the player
 * has priority during a main phase of their own turn while the stack is empty, and only once per
 * game. The companion is tracked on the player by
 * [com.wingedsheep.engine.state.components.player.CompanionComponent].
 *
 * @property playerId The player taking the action
 * @property cardId The revealed companion card, waiting in the player's sideboard
 */
@Serializable
@SerialName("PutCompanionIntoHand")
data class PutCompanionIntoHand(
    override val playerId: EntityId,
    val cardId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay
) : GameAction

/**
 * Player suspends a card from their hand (CR 702.62, Time Spiral).
 *
 * Suspend is a special action (CR 116.2f) — unlike [ForetellCard]/[PlotCard], it isn't just
 * "does not use the stack once announced"; the card is never cast at all. The player pays
 * the card's printed suspend cost and exiles it from hand with a number of time counters
 * equal to its suspend value. The exiled card counts down at its owner's upkeep — driven by
 * the engine's synthesized [com.wingedsheep.sdk.scripting.Suspend.exileAbilities], granted
 * to any exiled card carrying the suspended marker — and when the last counter is removed,
 * its owner may play it for free (with haste, if it becomes a creature).
 *
 * @property playerId The player suspending the card
 * @property cardId The card being suspended
 * @property xValue The announced X for "Suspend X—{X}…" (Aeon Chronicler): it prices the cost's `{X}`
 *   and is the number of time counters (CR 107.3d). Null on a bare legal-actions submission — the
 *   handler then raises a ChooseNumberDecision and re-enters with it bound. Ignored for a fixed suspend.
 */
@Serializable
@SerialName("SuspendCardFromHand")
data class SuspendCardFromHand(
    override val playerId: EntityId,
    val cardId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val xValue: Int? = null
) : GameAction

/**
 * Player typecycles a card from their hand.
 *
 * Typecycling (e.g., Swampcycling, Wizardcycling) is an activated ability from hand.
 * The player pays the typecycling cost, discards the card, then searches their
 * library for a card of the specified type, reveals it, puts it into their hand,
 * then shuffles.
 *
 * @property playerId The player typecycling the card
 * @property cardId The card being typecycled
 * @property variantIndex Which of the card's typecycling abilities to activate, 0-based in printed
 *   order. A card can carry several (Igneous Pouncer: swampcycling {2} and mountaincycling {2}),
 *   each its own activated ability the player picks between; a card with one uses 0. With [grantedBy]
 *   set it counts that permanent's typecycling grants instead.
 * @property grantedBy Null for a printed typecycling ability, else the permanent whose
 *   `GrantCyclingToCardsInHand` grants it (Homing Sliver).
 * @property costPayment The permanents chosen for a sacrifice the board adds to the cost (Drought), in
 *   `sacrificedPermanents`. Null on a bare submission — the handler then asks when there is a choice.
 */
@Serializable
@SerialName("TypecycleCard")
data class TypecycleCard(
    override val playerId: EntityId,
    val cardId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val variantIndex: Int = 0,
    val grantedBy: EntityId? = null,
    val costPayment: AdditionalCostPayment? = null,
    /** Decline an available {0} alternative and pay the ordinary cycling cost. */
    val payPrintedCost: Boolean = false
) : GameAction

// =============================================================================
// Land Actions
// =============================================================================

/**
 * Player plays a land.
 *
 * @property asBackFace Play a modal double-faced card as its **back** face (CR 712.12 — *"A player
 *   playing a modal double-faced card as a land chooses one of its faces that's a land before
 *   putting it onto the battlefield. It enters the battlefield with that face up."*). The Zendikar
 *   Rising Pathway cycle is the whole user: Riverglide Pathway // Lavaglide Pathway is one card
 *   offering two land plays, and this flag is which one was taken. Defaults to false — the printed
 *   front face — so every single-faced land play is unchanged.
 */
@Serializable
@SerialName("PlayLand")
data class PlayLand(
    override val playerId: EntityId,
    val cardId: EntityId,
    val asBackFace: Boolean = false
) : GameAction

// =============================================================================
// Combat Actions
// =============================================================================

/**
 * Player declares attackers.
 *
 * @property attackers attacker entity id -> defender (player or planeswalker) being attacked.
 * @property bands Optional band groupings (CR 702.22). Each entry is the set of creatures in
 *   one band. Every creature in a band must also appear as a key in [attackers] with the same
 *   defender; at most one creature per band may lack the BANDING keyword, or every member has a
 *   quality one of them "bands with other" (CR 702.22c). Bands of
 *   size < 2 are rejected. Empty by default — no bands declared.
 */
@Serializable
@SerialName("DeclareAttackers")
data class DeclareAttackers(
    override val playerId: EntityId,
    val attackers: Map<EntityId, EntityId>,  // attacker -> defending player
    val bands: List<Set<EntityId>> = emptyList()
) : GameAction

/**
 * Player declares blockers.
 */
@Serializable
@SerialName("DeclareBlockers")
data class DeclareBlockers(
    override val playerId: EntityId,
    val blockers: Map<EntityId, List<EntityId>>  // blocker -> list of attackers
) : GameAction

/**
 * Player orders blockers for an attacker.
 */
@Serializable
@SerialName("OrderBlockers")
data class OrderBlockers(
    override val playerId: EntityId,
    val attackerId: EntityId,
    val orderedBlockers: List<EntityId>
) : GameAction

// =============================================================================
// Mana Actions
// =============================================================================

/**
 * Player chooses a color for "add one mana of any color" effects.
 */
@Serializable
@SerialName("ChooseManaColor")
data class ChooseManaColor(
    override val playerId: EntityId,
    val color: Color
) : GameAction

// =============================================================================
// Decision Response
// =============================================================================

/**
 * Player submits a response to a pending decision.
 *
 * This is used to resume the engine after it has paused for player input.
 * The response must match the type expected by the pending decision.
 */
@Serializable
@SerialName("SubmitDecision")
data class SubmitDecision(
    override val playerId: EntityId,
    val response: DecisionResponse
) : GameAction

// =============================================================================
// Mulligan Actions
// =============================================================================

/**
 * Player takes a mulligan, shuffling their hand into their library
 * and drawing a new hand of (7 - mulligans taken) cards.
 */
@Serializable
@SerialName("TakeMulligan")
data class TakeMulligan(
    override val playerId: EntityId,
    /** Use the opening-hand action instead of taking a mulligan. */
    val exileAndRedraw: Boolean = false,
    val handIndex: Int = 0
) : GameAction

/**
 * Player keeps their current hand.
 *
 * After all players have kept, each player who took mulligans
 * puts that many cards from their hand on the bottom of their library.
 */
@Serializable
@SerialName("KeepHand")
data class KeepHand(
    override val playerId: EntityId,
    val handIndex: Int = 0
) : GameAction

/**
 * Player puts cards on the bottom of their library after keeping a mulligan hand.
 * This is the "London mulligan" rule where you put cards back equal to mulligans taken.
 *
 * @property cardIds The cards to put on bottom (in the order they should be placed)
 */
@Serializable
@SerialName("BottomCards")
data class BottomCards(
    override val playerId: EntityId,
    val cardIds: List<EntityId>
) : GameAction

// =============================================================================
// Concession
// =============================================================================

/**
 * Player concedes the game (CR 104.3a). During a Magic subgame (CR 729) that is the subgame; with
 * [includingMainGames] the player concedes every main game it was created from as well, so they
 * leave the whole table rather than just the game within it.
 */
@Serializable
@SerialName("Concede")
data class Concede(
    override val playerId: EntityId,
    val includingMainGames: Boolean = false,
) : GameAction

// =============================================================================
// Crew Actions
// =============================================================================

/**
 * Player crews a Vehicle by tapping creatures with total power >= crew requirement.
 * Crew is an activated ability that goes on the stack. The cost (tapping creatures)
 * is paid immediately; the effect (Vehicle becomes a creature) resolves on the stack.
 *
 * @property playerId The player crewing the vehicle
 * @property vehicleId The Vehicle permanent being crewed
 * @property crewCreatures Creatures to tap as the crew cost
 * @property alternativeCostFrom The permanent that pays the Vehicle's alternative crew cost
 *   (`AlternativeCrewCost` — Heart of Kiran's "remove a loyalty counter from a planeswalker you
 *   control rather than pay this Vehicle's crew cost") instead of tapping creatures; when set,
 *   [crewCreatures] must be empty.
 */
@Serializable
@SerialName("CrewVehicle")
data class CrewVehicle(
    override val playerId: EntityId,
    val vehicleId: EntityId,
    val crewCreatures: List<EntityId>,
    val alternativeCostFrom: EntityId? = null
) : GameAction

// =============================================================================
// Saddle Actions
// =============================================================================

/**
 * Player saddles a Mount (or other permanent with Saddle N) by tapping any number of *other*
 * untapped creatures they control whose total power >= the saddle requirement (CR 702.171a).
 * Saddle is an activated ability that goes on the stack; the cost (tapping creatures) is paid
 * immediately and the effect (the permanent becomes saddled until end of turn) resolves on the
 * stack. Activated only as a sorcery.
 *
 * @property playerId The player saddling the mount
 * @property mountId The permanent being saddled
 * @property saddleCreatures Creatures to tap as the saddle cost
 */
@Serializable
@SerialName("SaddleMount")
data class SaddleMount(
    override val playerId: EntityId,
    val mountId: EntityId,
    val saddleCreatures: List<EntityId>
) : GameAction

// =============================================================================
// Morph Actions
// =============================================================================

/**
 * Player turns a face-down creature face up by paying its morph cost.
 * This is a special action that doesn't use the stack and can be done any time
 * the player has priority.
 *
 * @property playerId The player turning the creature face up
 * @property sourceId The face-down creature to turn face up (named sourceId for frontend consistency with ActivateAbility)
 * @property paymentStrategy How the player intends to pay the morph cost
 * @property costTargetIds Permanents chosen for non-mana morph costs (e.g., return a Bird to hand)
 * @property procedureIndex Which of the permanent's
 *   [com.wingedsheep.engine.state.components.identity.MorphDataComponent.procedures] to use.
 *   Always 0 except for a manifested/cloaked card that also prints morph or disguise, which per
 *   CR 701.40c/d and 701.58c/d offers both procedures at once.
 */
@Serializable
@SerialName("TurnFaceUp")
data class TurnFaceUp(
    override val playerId: EntityId,
    val sourceId: EntityId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay,
    val costTargetIds: List<EntityId> = emptyList(),
    val xValue: Int? = null,
    val procedureIndex: Int = 0
) : GameAction

// =============================================================================
// Room Actions (DSK)
// =============================================================================

/**
 * Unlock a locked door of a Room permanent the player controls (CR 709.5e).
 *
 * The unlock cost is the locked face's printed mana cost. Per rule 116, this is a
 * **special action** — it does not use the stack, can't be responded to between
 * declaration and effect, and can't be countered. Timing: any time the controller has
 * priority, the stack is empty, and it is a main phase of their turn.
 *
 * @property roomId The Room permanent whose door is being unlocked
 * @property faceId The locked face whose door is being unlocked
 * @property paymentStrategy How to pay the face's mana cost
 */
@Serializable
@SerialName("UnlockRoomDoor")
data class UnlockRoomDoor(
    override val playerId: EntityId,
    val roomId: EntityId,
    val faceId: RoomFaceId,
    val paymentStrategy: PaymentStrategy = PaymentStrategy.AutoPay
) : GameAction

/** Repeatable special action created by a resolving effect; never an activated ability. */
@Serializable
@SerialName("TakePlayerAction")
data class TakePlayerAction(override val playerId: EntityId, val permissionId: String) : GameAction

/** Identifies one projected static-ability instance; equal abilities retain distinct indices. */
@Serializable
data class CostModifierPayment(val sourceId: EntityId, val abilityIndex: Int)
