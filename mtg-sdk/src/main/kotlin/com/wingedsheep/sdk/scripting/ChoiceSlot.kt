package com.wingedsheep.sdk.scripting

import kotlinx.serialization.Serializable

/**
 * The kinds of choice an object can lock in *as it is cast or as it enters* (CR 601.2b) and then
 * carry, durably, on the same entity for the rest of its life — the named slots of the
 * cast-choices bag (`CastChoicesComponent`, the immutable-ECS analogue of Forge's per-object SVar
 * bag and mtgish's named bindings `TheChosenColor` / `TheChosenCreatureType`).
 *
 * A later triggered or activated ability reads the value back generically via
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice] (for numeric slots),
 * [com.wingedsheep.sdk.scripting.conditions.CastChoiceMade] ("was this choice made"), or
 * [com.wingedsheep.sdk.scripting.conditions.CastChoiceIs] ("does the choice equal …").
 *
 * Note `{X}` is **not** a slot — it has its own dedicated reader
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastX]; the slots here are the *other*
 * cast/entry choices folded into the same durable component.
 */
@Serializable
enum class ChoiceSlot {
    /** A color chosen as the object entered (e.g. Riptide Replicator "choose a color"). */
    COLOR,

    /** A creature type chosen as the object entered (e.g. Riptide Replicator "choose a creature type"). */
    CREATURE_TYPE,

    /** A planeswalker type chosen as the object entered (e.g. Deification "choose a planeswalker type"). */
    PLANESWALKER_TYPE,

    /** A basic land type chosen as the object entered (e.g. Phantasmal Terrain). */
    LAND_TYPE,

    /** A named card-defined mode chosen as the object entered (e.g. the Khans Sieges). */
    MODE,

    /**
     * A card name chosen as the object entered (e.g. Petrified Hamlet "choose a land card name").
     * Stored as a [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice].
     * Read back at static-projection / activation-legality time by
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEqualsChosenComponent], which
     * keys name-matching off the *source permanent's* durable choice — unlike
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEqualsChosen], which reads a
     * transient pipeline variable and fails closed in projection.
     */
    CARD_NAME,

    /** A second independently chosen name (Null Chamber). */
    SECOND_CARD_NAME,
    THIRD_CARD_NAME,
    /** Bit set of numbers revealed for earlier rounds of a guessing game. */
    REVEALED_NUMBERS,

    /**
     * A card type chosen as the object entered (e.g. Arachne, Psionic Weaver "choose a card type
     * other than creature"). Stored as a
     * [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.TextChoice] holding the
     * card-type name ("Artifact", "Instant", …). Read back at static-projection / cost-calculation
     * time by [com.wingedsheep.sdk.scripting.predicates.CardPredicate.CardTypeEqualsChosenComponent],
     * the card-type analogue of [CARD_NAME]'s
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.NameEqualsChosenComponent].
     */
    CARD_TYPE,

    /** Another creature chosen as the object entered (e.g. Dauntless Bodyguard). */
    CREATURE,

    /** Whether the spell was kicked when cast (e.g. Skizzik). A present value means "kicked". */
    KICKED,

    /**
     * Whether the spell was kicked with its **first-listed** kicker cost — the `[A]` of
     * "Kicker [A] and/or [B]" (CR 702.33b, 702.33f; Wastescape Battlemage's `{G}` kicker). A present
     * value means that kicker was paid. Stamped only for a card with two kicker costs, alongside
     * [KICKED] (paying either kicker kicks the spell, CR 702.33d). Read back through
     * [com.wingedsheep.sdk.dsl.Conditions.WasKickedWithFirstKicker].
     */
    FIRST_KICKER,

    /**
     * Whether the spell was kicked with its **second-listed** kicker cost — the `[B]` of
     * "Kicker [A] and/or [B]" (CR 702.33f). The [FIRST_KICKER] counterpart; read back through
     * [com.wingedsheep.sdk.dsl.Conditions.WasKickedWithSecondKicker].
     */
    SECOND_KICKER,

    /**
     * Whether the spell's **bargain** additional cost was declared when cast (CR 702.166b, Wilds of
     * Eldraine — "you may sacrifice an artifact, enchantment, or token as you cast this spell"). A
     * present value means the spell was *bargained*. Read back through
     * [com.wingedsheep.sdk.dsl.Conditions.WasBargained].
     *
     * Deliberately distinct from [KICKED] even though both ride the same optional-additional-cost
     * rail ([KeywordAbility.OptionalAdditionalCost.declaredSlot]): CR 702.166c links a card's
     * "if it was bargained" abilities to *its own* bargain ability, so a bargained spell must not
     * read as kicked to unrelated "whenever you cast a kicked spell" payoffs.
     */
    BARGAINED,

    /**
     * Whether the spell's optional **collect evidence** additional cost was declared when cast
     * (CR 701.59c, Murders at Karlov Manor — "as an additional cost to cast this spell, you may
     * collect evidence 6"). A present value means evidence *was* collected. Read back through
     * [com.wingedsheep.sdk.dsl.Conditions.WasEvidenceCollected].
     *
     * Deliberately distinct from [KICKED] and [BARGAINED] even though all three ride the same
     * optional-additional-cost rail ([KeywordAbility.OptionalAdditionalCost.declaredSlot]):
     * CR 701.59c links a card's "if evidence was collected" ability to *its own* collect-evidence
     * ability (CR 607), so a spell cast with evidence collected must not read as kicked to an
     * unrelated "whenever you cast a kicked spell" payoff, and vice versa.
     *
     * Only the *linked* shape stamps this slot. The many unlinked collect-evidence costs — every
     * activated-ability cost, Axebane Ferox's ward, and the resolution-time
     * [com.wingedsheep.sdk.scripting.effects.CollectEvidenceEffect] — pay the same
     * [com.wingedsheep.sdk.scripting.costs.CostAtom.CollectEvidence] atom without recording
     * anything here, because nothing on those cards asks the question.
     */
    EVIDENCE_COLLECTED,

    /**
     * Whether the spell was cast **using teamwork** (CR 702.194b, Marvel Super Heroes — "as an
     * additional cost to cast this spell, you may tap any number of creatures you control with
     * total power N or more"). A present value means the teamwork cost was declared and paid.
     * Read back through [com.wingedsheep.sdk.dsl.Conditions.TeamworkWasPaid].
     *
     * Deliberately distinct from [KICKED] and [BARGAINED] even though all three ride the same
     * optional-additional-cost rail ([KeywordAbility.OptionalAdditionalCost.declaredSlot]):
     * CR 702.194b scopes "cast using teamwork" to the spell's *own* teamwork ability, so a
     * teamwork spell must not read as kicked to unrelated "whenever you cast a kicked spell"
     * payoffs.
     */
    TEAMWORK,

    /**
     * Whether a **granted** offspring cost was paid when cast (CR 702.175a) — "Creature spells you
     * cast gain offspring {2} as you cast them" ([GrantOffspringToOwnSpells], Zinnia, Valley's
     * Voice). A present value means the granted cost was declared and paid; the permanent the spell
     * becomes then has the offspring trigger (`Offspring.tokenCopyAbility`), synthesized by the
     * engine because no card prints it.
     *
     * Deliberately distinct from [KICKED], where a *printed* offspring rides: CR 702.175b pays each
     * instance of offspring separately and triggers off its own payment only, and a creature spell
     * with a printed kicker that gains offspring must not read as kicked when only the offspring
     * cost was paid.
     */
    OFFSPRING,

    /**
     * Whether the spell's **replicate** cost was paid at least once (CR 702.56a). The number of
     * payments rides on the cast itself (`CastSpell.declaredCostTimes`), because only the cast
     * trigger that copies the spell reads it. Distinct from [KICKED] so a replicated spell never
     * reads as kicked to "whenever you cast a kicked spell" payoffs.
     */
    REPLICATED,

    /** Number of times the squad additional cost was paid. Distinct from kicker. */
    SQUAD,

    /**
     * Whether the spell's sneak cost was paid when cast (CR 702.190, e.g. Leonardo, Leader
     * in Blue). A present value means "cast for its sneak cost". Read back through
     * [com.wingedsheep.sdk.scripting.conditions.SneakCostWasPaid].
     */
    SNEAK,

    /**
     * Whether the spell's web-slinging cost was paid when cast (CR 702.188, Marvel's Spider-Man —
     * e.g. Spiders-Man, Heroic Horde). A present value means "cast for its web-slinging cost". Read
     * back through [com.wingedsheep.sdk.scripting.conditions.WebSlungCostWasPaid]. Pairs with
     * [WEB_SLUNG_RETURNED_MV], which carries the returned creature's mana value. Deliberately
     * distinct from [SNEAK] even though both are "alt cost + return a creature you control": CR
     * 702.188 links a card's "if it was cast using web-slinging" abilities to its own web-slinging
     * ability, so a web-slung spell must not read as sneaked to unrelated payoffs.
     */
    WEB_SLUNG,

    /**
     * The mana value of the creature returned to pay a web-slinging cost (CR 702.188 / 118.9c —
     * the returned creature's own mana value, not the spell's). Stored as a
     * [com.wingedsheep.engine.state.components.battlefield.ChoiceValue.NumberChoice] and read back
     * through [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice] — e.g. Scarlet Spider,
     * Ben Reilly enters with this many +1/+1 counters. Present only when [WEB_SLUNG] is.
     */
    WEB_SLUNG_RETURNED_MV,

    /**
     * Whether the spell's Mayhem cost was paid when cast (CR 702.187, Marvel's Spider-Man — e.g.
     * Sandman's Quicksand). A present value means "cast from the graveyard for its Mayhem cost".
     * Read back through [com.wingedsheep.sdk.scripting.conditions.MayhemCostWasPaid]. Distinct from
     * the other graveyard-cast keywords: CR 702.187 links a card's "if this spell's mayhem cost was
     * paid" abilities to its own Mayhem ability.
     */
    MAYHEM_CAST,

    /**
     * Whether the object escaped (CR 702.138b) — it was cast from a graveyard through its
     * [Escape][com.wingedsheep.sdk.scripting.KeywordAbility.Escape] ability. A present value means
     * "escaped". Stamped on the resolving permanent by the engine and read back through
     * [com.wingedsheep.sdk.scripting.conditions.Escaped] for "sacrifice it unless it escaped"
     * (Phlage) and "escapes with …" riders (CR 702.138c–d).
     */
    ESCAPED,

    /**
     * Whether the spell was cast by paying its own printed alternative cost
     * ([com.wingedsheep.sdk.model.CardScript.selfAlternativeCost], CR 118.9 — "You may pay {1}{B}
     * rather than pay this spell's mana cost"). A present value means "that cost was paid". Read back
     * through [com.wingedsheep.sdk.dsl.Conditions.SelfAlternativeCostWasPaid] for the Strixhaven
     * Mastery cycle's "If the {1}{B} cost was paid, …" riders. The engine answers it from the spell
     * on the stack while it resolves (a copy keeps the original's answer, CR 707.10) and stamps it on
     * a permanent the spell becomes.
     */
    SELF_ALTERNATIVE_COST_PAID,

    /**
     * Whether the spell **was foretold** (CR 702.143c) — it was a foretold card in exile before it
     * was cast, whatever cost it was then cast for. Stamped by the engine as the spell is cast, never
     * declared by the player. Read back through [com.wingedsheep.sdk.dsl.Conditions.WasForetold] for
     * the Kaldheim "If this spell was foretold, …" riders (Poison the Cup, Starnheim Unleashed), from
     * the spell while it resolves and from the permanent a permanent spell becomes.
     */
    FORETOLD,

    /**
     * Whether the spell's **madness cost was paid** (CR 702.35) — it was cast from exile, by the
     * madness trigger, for its madness cost rather than its mana cost. Stamped by the engine as the
     * spell is cast, never declared by the player. Read back through
     * [com.wingedsheep.sdk.dsl.Conditions.MadnessCostWasPaid] for the Shadows over Innistrad
     * "If this spell's madness cost was paid, …" riders (From Under the Floorboards, Welcome to the
     * Fold), from the spell while it resolves and from the permanent a permanent spell becomes.
     */
    MADNESS_CAST,

    /**
     * Whether the spell's **surge cost was paid** (CR 702.117a) — it was cast for its
     * [Surge][com.wingedsheep.sdk.scripting.KeywordAbility.Surge] cost rather than its mana cost.
     * Stamped by the engine from the alternative cost the spell was cast for, never declared by the
     * player. Read back through [com.wingedsheep.sdk.dsl.Conditions.SurgeCostWasPaid] for the Oath of
     * the Gatewatch "if its surge cost was paid, …" riders (Reckless Bushwhacker, Crush of
     * Tentacles), from the spell while it resolves (a copy keeps the original's answer, CR 707.10)
     * and from the permanent a permanent spell becomes.
     */
    SURGE_CAST,

    /**
     * Whether the spell's **prowl cost was paid** (CR 702.76a) — it was cast for its
     * [Prowl][com.wingedsheep.sdk.scripting.KeywordAbility.Prowl] cost rather than its mana cost.
     * Stamped by the engine from the alternative cost the spell was cast for, never declared by the
     * player. Read back through [com.wingedsheep.sdk.dsl.Conditions.ProwlCostWasPaid] for the
     * Morningtide "if its prowl cost was paid, …" riders (Latchkey Faerie, Morsel Theft), from the
     * spell while it resolves and from the permanent a permanent spell becomes.
     */
    PROWL_CAST,

    /**
     * Whether the spell was cast through its **own priced cast-from-zone permission** —
     * [com.wingedsheep.sdk.scripting.MayCastSelfFromZones.alternativeManaCost], "You may cast this
     * card from your graveyard by paying {W}{U}{B}{R}{G} rather than paying its mana cost" (CR 118.9).
     * False for a cast from the same zone through any *other* permission (Muldrotha, Lurrus, a
     * graveyard-cast grant), which pays the printed cost. Stamped by the engine from the alternative
     * cost the spell was cast for, never declared by the player. Read back through
     * [com.wingedsheep.sdk.dsl.Conditions.SelfZoneCostWasPaid] for the "If you do, it enters with
     * two +1/+1 counters on it" rider (Worldheart Phoenix), from the spell while it resolves (a copy
     * keeps the original's answer, CR 707.10) and from the permanent a permanent spell becomes.
     */
    SELF_ZONE_COST_PAID,

    /** The X declared for a `blight X` additional cost when cast (e.g. Soul Immolation). */
    BLIGHT_AMOUNT,

    /**
     * The creatures that **convoked** the spell (CR 702.51c — "a creature tapped to pay for mana in
     * a spell's total cost this way is said to have 'convoked' that spell"), recorded as the convoke
     * taps are paid and carried onto the resolving permanent. Stored as an entity list together with
     * each creature's battlefield-entry stamp, so a creature that left and returned since is a new
     * object (CR 400.7) that didn't convoke anything. Absent when nothing convoked the spell.
     *
     * Read two ways: [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice] counts the
     * recorded creatures — "where X is the number of creatures that convoked it" (Knight-Errant of
     * Eos, Ancient Imperiosaur), which keeps counting a creature that has since left — and
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.ConvokedSource] matches the ones that
     * are still that same object, for "each creature that convoked it" (Zephyr Singer).
     */
    CONVOKED_CREATURES,

    /**
     * The cards exiled from the graveyard to pay the spell's **delve** (CR 702.66a — each exiled
     * card pays for one generic mana in the spell's total cost), recorded as the delve
     * payment is made and carried onto the resolving permanent, each with the object generation it
     * had in exile. Absent when delve paid nothing. A permanent that leaves the battlefield and
     * returns is a new object (CR 400.7) with no record.
     *
     * Read by [com.wingedsheep.sdk.scripting.GainKeywordsOfCards] with
     * [com.wingedsheep.sdk.scripting.KeywordCardPool.CREATURE_CARDS_EXILED_WITH_DELVE] — "if a
     * creature card with flying was exiled with this creature's delve ability, this creature has
     * flying" (Soulflayer) — and counted by [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice]
     * as "the number of cards exiled with its delve ability".
     */
    DELVED_CARDS,

    /**
     * Whether the spell's optional **waterbend** additional cost was paid when cast (Avatar: The
     * Last Airbender, e.g. Ruinous Waterbending / Spirit Water Revival). A present value means
     * "you may waterbend {N}" was paid. Read back through
     * [com.wingedsheep.sdk.scripting.conditions.WaterbendWasPaid]. Pairs with
     * [com.wingedsheep.sdk.scripting.SpellWaterbendCost] (`optional = true`).
     */
    WATERBEND_PAID,

    /**
     * Whether the spell's **gift** additional cost was paid when cast (CR 702.174a, Bloomburrow —
     * "as an additional cost to cast this spell, you may choose an opponent"). A present value
     * means the gift was promised; the promised opponent rides along in [OPPONENT]. Read back
     * through [com.wingedsheep.sdk.dsl.Conditions.GiftWasPromised] (and its negation for the
     * "if the gift wasn't promised" riders). Pairs with
     * [com.wingedsheep.sdk.scripting.KeywordAbility.Gift].
     */
    GIFT_PROMISED,

    /**
     * An opponent chosen as the object entered, stored as a [ChoiceValue.EntityChoice]
     * carrying the player entity id (e.g. Jihad "as this enchantment enters, choose
     * a color and an opponent"). Read back through the
     * [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent] reference.
     */
    OPPONENT,

    /**
     * A player — any player, not only an opponent — recorded as the object entered, stored as a
     * [ChoiceValue.EntityChoice] carrying the player entity id: an
     * `EntersWithChoice(ChoiceType.PLAYER)` answer (Stuffy Doll), or Takklemaggot returning as a
     * non-Aura enchantment that hurts "that player". Read back through
     * [com.wingedsheep.sdk.scripting.references.Player.ChosenPlayer].
     */
    PLAYER,

    /**
     * A general-purpose chosen number stored durably on the permanent and re-settable over its
     * lifetime (e.g. Shapeshifter "as this enters and at each upkeep, choose a number between 0
     * and 7; its power is that number and its toughness is 7 minus it"). Written at entry by the
     * [EntersWithChoice]`(ChoiceType.NUMBER)` replacement (CR 614.1c — before the permanent is on
     * the battlefield) and re-chosen later by an upkeep trigger running
     * [com.wingedsheep.sdk.scripting.effects.ChooseNumberForSourceEffect]; both write this slot.
     * Read back through
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice], typically feeding a
     * [com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic] CDA. Distinct from
     * [BLIGHT_AMOUNT] (a cast-time additional-cost X) — this is a free-standing repeatable choice
     * that is not tied to casting.
     */
    CHOSEN_NUMBER,

    /**
     * A number *noted* for the permanent rather than chosen — "note your life total" (Sigarda's
     * Splendor). Written by [com.wingedsheep.sdk.scripting.effects.NoteNumberForSourceEffect]
     * (at entry inside an [OnEnterRun], and again by later abilities — the last note wins) and read
     * back as "the last noted …" through
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice].
     */
    NOTED_NUMBER,

    /** Zero-based branch of a declared additional-cost choice. */
    ADDITIONAL_COST_BRANCH,

    /**
     * Whether the spell's **unnamed optional additional cost** was paid when cast — the plain
     * "As an additional cost to cast this spell, you may <cost>" that no keyword names (Kamigawa:
     * Neon Dynasty's Voltage Surge: "you may sacrifice an artifact … If this spell's additional
     * cost was paid, …"). A present value means the cost was declared and paid. Declared through
     * [com.wingedsheep.sdk.scripting.KeywordAbility.Companion.optionalAdditionalCost] and read back
     * through [com.wingedsheep.sdk.dsl.Conditions.AdditionalCostWasPaid].
     *
     * Deliberately distinct from [KICKED], [BARGAINED] and [EVIDENCE_COLLECTED] even though all ride
     * the same optional-additional-cost rail
     * ([com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost.declaredSlot]): the
     * spell is neither kicked nor bargained, so it must not satisfy "whenever you cast a kicked
     * spell" payoffs.
     */
    ADDITIONAL_COST_PAID,

    /** Repetitions of the second of two repeatable mana costs, included in ADDITIONAL_COST_PAID. */
    SECOND_ADDITIONAL_COST_PAID,

    /**
     * Whether the spell's **buyback** cost was paid when cast (CR 702.27a — "You may pay an
     * additional [cost] as you cast this spell" and "If the buyback cost was paid, put this spell
     * into its owner's hand instead of into that player's graveyard as it resolves"). A present
     * value means the spell was bought back; `NonPermanentSpellResolver` reads it off the resolving
     * spell's declared slot and returns the card to its owner's hand. Declared through
     * [com.wingedsheep.sdk.scripting.KeywordAbility.Companion.buyback].
     *
     * Deliberately distinct from [KICKED] even though both ride the same optional-additional-cost
     * rail ([com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost.declaredSlot]): a
     * bought-back spell is not kicked, so it must not satisfy "whenever you cast a kicked spell".
     */
    BOUGHT_BACK,

    /**
     * Whether the spell's **entwine** cost was paid when cast (CR 702.42a — "You may choose all
     * modes of this spell instead of just the number specified. If you do, you pay an additional
     * [cost]."). A present value means the entwine cost was declared, so the spell's modal effect
     * takes every mode. Declared through the `entwine(cost)` DSL helper and read back through
     * [com.wingedsheep.sdk.dsl.Conditions.WasEntwined] — the mode count of `entwineModal { }`
     * branches on it at cast time.
     *
     * Deliberately distinct from [KICKED] even though both ride the same optional-additional-cost
     * rail ([com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost.declaredSlot]): an
     * entwined spell is not kicked, so it must not satisfy "whenever you cast a kicked spell".
     */
    ENTWINED,
}
