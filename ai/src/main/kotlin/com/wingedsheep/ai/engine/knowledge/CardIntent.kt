package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * What a card is *for*, derived structurally from its [com.wingedsheep.sdk.model.CardScript].
 *
 * This is Phase 6 of `backlog/engine-ai-improvement.md`. It replaces card knowledge that did not
 * scale — 19 hand-written `CardAdvisor`s covering 42 card names across 2 sets of a ~30-set catalog
 * — with a pure function of the card definition that covers every card the engine can load.
 *
 * It is a **prior**, not an evaluation. It says "this is a repeatable tapper"; it does not say how
 * much that is worth on *this* board. Board-dependent value stays in
 * [com.wingedsheep.ai.engine.evaluation.BoardPresence], which reads [staticPriorValue] as its
 * starting point and adds what it can see (see [anthemBonus]).
 *
 * Produced by [CardIntentAnalyzer] and reached through an [IntentCatalog].
 */
data class CardIntent(
    /** Everything the card does that the analyzer recognizes. Empty = uninterpretable. */
    val tags: Set<IntentTag>,
    /** When the card's payoff happens. See [Speed]. */
    val speed: Speed,
    /**
     * The largest creature this card can answer by damage or -N/-N, or null when it answers by
     * destruction/exile (which has no reach limit) or answers nothing.
     *
     * Null is therefore two different claims, and [HoldPolicy] has to tell them apart: "toughness
     * is no defence" and "we could not read this card". The one case where null means neither is a
     * fight, whose reach is the *other* creature's power and so cannot be a property of the card —
     * it carries [IntentTag.FIGHT] to say so. A dynamic amount (X burn, Death Wind's -X/-X) also
     * leaves reach null: its size is only known on the stack, so no static reading can bound it.
     */
    val removalReach: Int?,
    /** Whether [removalReach] is damage, which absorb reduces, rather than -N/-N, which it doesn't. */
    val removalReachIsDamage: Boolean = false,
    /** Cards drawn on a single resolution, or null when the card draws none. */
    val cardsDrawn: Int?,
    /** Whether any recognized effect points at an opponent's stuff rather than our own. */
    val affectsOpponent: Boolean,
    /**
     * Whether the payoff can happen more than once: a non-mana activated ability that doesn't eat
     * its own source, or a triggered ability on a permanent.
     */
    val repeatable: Boolean,
    /**
     * Board value of this card as a permanent, before anything board-dependent.
     *
     * Feeds `BoardPresence.permanentValue`, whose pre-Phase-6 behaviour was a flat `0.5` for every
     * non-creature permanent regardless of text. `0.5` is still the value of a card the analyzer
     * cannot read, so an unrecognized permanent scores exactly what it always did.
     *
     * Calibrated against the cost of *casting* removal, not against sibling targets: Phase 2
     * measured all four non-creature puzzle failures as the AI declining to cast the Disenchant at
     * all. At a typical hand size that decision is worth ~4 points of `CardAdvantage`, and
     * `BoardPresence` carries weight 1.5, so a permanent worth answering has to price above ~2.7
     * here or the AI holds the removal forever. Every number is a hand-set prior; Phase 9's
     * logistic fit is what replaces guesses with fits.
     */
    val staticPriorValue: Double,
    /**
     * Total P+T this card grants to *each* creature its controller has, when it is an anthem
     * ("creatures you control get +1/+1" = 2). Zero for everything else.
     *
     * Separated from [staticPriorValue] because it is the one part of an anthem's worth that is
     * cheaply board-dependent — a lord with an empty board is a very different card from the same
     * lord behind five creatures — and `BoardPresence` already has the creature count in hand.
     */
    val anthemBonus: Int,
    /**
     * Which creatures [anthemBonus] reaches — the anthem's own [GroupFilter] ("each creature you
     * control with a level counter on it", Time of Heroes; "other Merfolk you control"), or null
     * when the card is no anthem. `BoardPresence` counts only the creatures it matches, so a tribal
     * lord behind an off-tribe board is not priced as if it pumped every creature there.
     */
    val anthemFilter: GroupFilter? = null,
    /**
     * Toughness a single resolution of an *expiring* pump grants one creature — Giant Growth is 3.
     * Zero for everything else, including an Aura or a +1/+1 counter, whose bonus does not expire
     * and is therefore not the thing [IntentTag.COMBAT_TRICK] names.
     *
     * Separate from the tag because "is this a trick" and "does this trick beat three damage" are
     * different questions, and [HoldPolicy] needs the second one to decide whether a response
     * window is real. Power is deliberately absent: nothing outside combat cares.
     */
    val pumpToughness: Int = 0,
    /**
     * The largest fixed base toughness an expiring base P/T change of this card sets ("has base
     * power and toughness 4/5 until end of turn", Perfected Theory; Phantasmal Form's 3/3), or null.
     * The [pumpToughness] of a trick that *replaces* toughness instead of adding to it: [HoldPolicy]
     * asks whether it lifts a creature out of a burn spell's range against the creature's own base.
     */
    val setToughness: Int? = null,
    /**
     * Whether this card **always** enters the battlefield tapped — the Shivan Oasis clause, not the
     * shock-land one.
     *
     * True only for an unconditional `EntersTapped`. A land that enters tapped *unless* you pay 2
     * life, or *unless* you control two or fewer other lands, has a drawback the AI cannot price
     * without simulating the choice it is about to be offered, and a false "this costs you a turn"
     * is worse than no answer — so those read `false` and the consumer keeps its untyped
     * behaviour. Declining is the call [CardIntentAnalyzer] makes everywhere else it cannot read a
     * card exactly.
     *
     * The one consumer is [com.wingedsheep.ai.engine.evaluation.BoardPresence]'s land-sequencing
     * term, which needs to know that the land still in hand carries a deferred cost. Nothing else
     * in the evaluator tells one land from another.
     */
    val entersTapped: Boolean = false,
    /**
     * Whether this card is a **permanent with flash** — a body you may deploy on either player's
     * turn.
     *
     * [Speed] cannot answer this on its own: it reports `INSTANT` for a Lightning Bolt and for a
     * Restoration Angel alike, and the whole of [AmbushWindow]'s argument turns on the difference.
     * An instant is spent when it resolves and its window is about what it is *answering*; a flash
     * permanent stays on the battlefield afterwards, so holding it costs the board nothing and buys
     * the option to ambush.
     *
     * Structural like [entersTapped] rather than an [IntentTag], for the reason that enum's own doc
     * gives: a tag is something the card *does*, and this is a property of when it may be cast.
     */
    val flashPermanent: Boolean = false,
    /**
     * Whether the card is **printed** with haste — the one reason a [flashPermanent] is worth
     * deploying on our own turn rather than held for the ambush window.
     *
     * Printed, not effective. A creature that would be granted haste by something already on the
     * battlefield (a Lightning Mauler pairing, an Anger in the graveyard) reads `false` here, and
     * [AmbushWindow] will hold it a turn it could have attacked. That is the conservative direction
     * and it is the one this file takes everywhere else it cannot read a card exactly: the
     * alternative is asking what keywords a card *would* have on resolution, which nothing short of
     * simulating the cast can answer.
     */
    val hasHaste: Boolean = false,
    /**
     * Whether every permanent this card targets is one **we control** — and there is at least one.
     *
     * A bound or context target does not itself carry its filter, so the effect's intent tag
     * cannot say whose board it touches. [AmbushWindow] needs that distinction: a bounce aimed
     * at an opposing blocker pays off before attacking, while an own-side bounce or blink can
     * wait for the opponent to act. Immediate blinks read as [IntentTag.PROTECTION]; the
     * [protectionOnlyFromBlink] field distinguishes them from combat shields.
     *
     * `false` when the card targets no permanent at all, which keeps a vanilla body — the case the
     * ambush policy most wants — from being mistaken for one that aims at us.
     */
    val targetsOnlyOurPermanents: Boolean = false,
    /** Protection comes only from an immediate blink, not a shield improving the next combat. */
    val protectionOnlyFromBlink: Boolean = false,
    /**
     * [IntentTag.COMBAT_ENHANCEMENT] comes only from untapping our own creatures ("untap all
     * creatures you control"). That pays off *after* our creatures tap — on their attack, or once
     * ours have attacked — so [AmbushWindow] must not read it as a reason to land a flash body
     * before combat (Village Bell-Ringer).
     */
    val combatEnhancementOnlyFromUntap: Boolean = false,
    /**
     * Whether the card carries an **untargeted group pump that expires** — "creatures you control
     * get +2/+1 until end of turn" (Rabbit Response), which `Patterns.Group.modifyStatsForAll`
     * lowers to a `ForEachEffect` over a group.
     *
     * [EffectWalker] treats a `ForEach` as a leaf, so such a card never reaches
     * [IntentTag.COMBAT_TRICK] and [HoldPolicy] never asks whether there is a fight to spend it in.
     * Kept as its own field rather than folded into that tag so the tag — and every profile that
     * reads it — stays exactly as it was; the one consumer is [HoldPolicy] behind
     * [com.wingedsheep.ai.engine.AiProfile.holdUnusablePumps].
     */
    val expiringGroupPump: Boolean = false,
    /**
     * Whether the card **looks at the top of its library and puts what it picks into hand** —
     * Sleight of Hand's "look at the top two, put one into your hand", which
     * `Patterns.Library.lookAtTopAndKeep` lowers to a gather from the top of the library and a move
     * to hand.
     *
     * The ability reads [IntentTag.DRAW] too (`CardIntentAnalyzer.digTags`); this card-level field
     * stays for the one consumer that needs the wish half as well — [HoldPolicy] behind
     * [com.wingedsheep.ai.engine.AiProfile.drawWithIdleMana].
     *
     * Also true for a **wish** — a card brought from outside the game into hand ([wishFilters]):
     * the same card-for-a-card trade, from the other hidden zone its owner can draw on.
     */
    val selectsIntoHand: Boolean = false,
    /**
     * The filters of every gather that brings a card its owner holds **outside the game** (the
     * private `Zone.SIDEBOARD`) into hand — Burning Wish's "a sorcery card you own from outside the
     * game", Extrapolate the Impossible's "two cards you own … from outside the game". Empty when
     * the card is not a wish.
     *
     * Read so [HoldPolicy] can tell a live wish from a dead one: the evaluator prices the trade as
     * a card spent and a card gained, so a wish into a sideboard holding nothing it can take is a
     * card thrown away, and must not collect the idle-mana nudge a live one does.
     */
    val wishFilters: List<GameObjectFilter> = emptyList(),
    /**
     * The subset of [tags] the card can cash in **the turn it arrives** — everything except what
     * sits behind a later event of the permanent's own: a trigger on it attacking, blocking, being
     * blocked, dealing damage or leaving the battlefield, and (for a creature without haste) an
     * ability that taps or untaps it.
     *
     * [AmbushWindow] asks "does this card pay off before the ambush?" and [tags] cannot answer it:
     * a tag says what the card does *anywhere*. Sphinx of False Conclusions loots when it attacks,
     * so it reads [IntentTag.DRAW], and the hold treated that as an ETB card draw and jammed the
     * Sphinx in its own main phase (2026-10-14, Reality Fracture draft) — though a no-haste body
     * cannot attack before the opponent's turn whichever window it lands in.
     *
     * Null means "same as [tags]": what an intent built by hand, or [UNKNOWN], should read.
     * Only [AmbushWindow] reads it, behind
     * [com.wingedsheep.ai.engine.AiProfile.holdInstantSpeedDeploys].
     */
    val arrivalTags: Set<IntentTag>? = null,
    /**
     * Whether the card lets its controller activate planeswalker loyalty abilities **at instant
     * speed** (Jace's Machinations). A walker it deploys or empowers can then be used at the
     * opponent's end step as well as in our main phase, so its loyalty is no reason to cast it now.
     * Read by [AmbushWindow].
     */
    val grantsInstantSpeedLoyalty: Boolean = false,
    /**
     * The generic mana a **tax counter** asks for — Divert Disaster's "counter target spell unless
     * its controller pays {2}" reads `2`. Null for a hard counter, a dynamic tax, or a card that
     * counters nothing: the field is set only when every counter the card carries is a fixed
     * "unless pays". Read by [CounterTax], behind
     * [com.wingedsheep.ai.engine.AiProfile.taxCountersReadTheirMana].
     */
    val counterTax: Int? = null,
    /**
     * What this card's non-mana activated abilities and Saga chapters do — the payoffs a permanent
     * still holds while it sits on the battlefield (a Spellbomb's draw, a Bauble's land search, a
     * Saga's chapters still to come). Unlike an ETB, which
     * has paid out by then, these are value the board still carries even when they can be used only
     * once; `CardIntentAnalyzer.priorLadder` prices them.
     */
    val cashableTags: Set<IntentTag> = emptySet(),
    /**
     * What the abilities behind [repeatable] do: a non-mana battlefield activation or a trigger that
     * can fire again, neither of which spends its own source — not even through "you may sacrifice
     * this. If you do, …". "Repeatable removal" asks this, not [tags]: Throwing Knife's equip recurs,
     * its sacrifice-to-deal-2 does not.
     */
    val repeatableTags: Set<IntentTag> = emptySet(),
    /**
     * What the battlefield abilities that use up their own source do — a sacrifice-self cost, or
     * "you may sacrifice this. If you do, …" on resolution. Removal found only here is one shot
     * waiting on the board, which `CardIntentAnalyzer.priorLadder` prices below an O-Ring.
     */
    val spentTags: Set<IntentTag> = emptySet(),
) {
    /** [arrivalTags], falling back to [tags] where the analyzer did not split them. */
    val tagsOnArrival: Set<IntentTag> get() = arrivalTags ?: tags

    operator fun contains(tag: IntentTag): Boolean = tag in tags

    companion object {
        /**
         * What a card the analyzer cannot read looks like. `staticPriorValue` is the historical
         * flat `0.5`, so falling back to this changes nothing about how the AI values the board.
         */
        val UNKNOWN = CardIntent(
            tags = emptySet(),
            speed = Speed.SORCERY,
            removalReach = null,
            cardsDrawn = null,
            affectsOpponent = false,
            repeatable = false,
            staticPriorValue = 0.5,
            anthemBonus = 0,
        )
    }
}

/**
 * A recognized thing a card does.
 *
 * Tags are structural, not evaluative — `REMOVAL` means "this destroys/exiles/bounces a permanent",
 * with no claim about whether doing so is good right now. Consumers combine tags with board state.
 */
enum class IntentTag {
    /** A restriction on the source creature attacking or blocking; a drawback, not a payoff. */
    COMBAT_RESTRICTION,

    /**
     * Lets a creature block more attackers — more of them in one combat, or ones it otherwise
     * couldn't ("can block Dragons as though it had reach").
     */
    EXTRA_BLOCKING,

    /** Destroys, bounces or otherwise removes a single permanent. */
    REMOVAL,

    /** Removal that exiles — strictly better than destruction, and answers indestructible. */
    EXILE_REMOVAL,

    /** Removal aimed at a whole group rather than one target (a wrath). */
    SWEEPER,

    /**
     * Shuts one creature off without removing it — the Pacifism shape: an Aura whose static
     * ability says the *enchanted* creature can't attack or block.
     *
     * Tagged apart from [REMOVAL] rather than folded into it, because the two are only alike from
     * the caster's side of the table. A Pacifism leaves a permanent on the battlefield that other
     * cards can still read, untap, sacrifice or re-target, and — the reason it is a separate tag
     * here — [CardIntent.staticPriorValue]'s ladder prices [REMOVAL] at 3.5, so folding it in would
     * silently re-value every Aura of this shape sitting on a battlefield. This tag is deliberately
     * absent from that ladder: it changes what the AI does with the card *in hand*, and nothing
     * about what the permanent is worth.
     *
     * The scope test is what keeps it honest — see `CardIntentAnalyzer.neutralizeTags`. "This
     * creature can't block" printed on a creature is a drawback, not an answer.
     * The one-shot form reads the same: another creature losing all its abilities, or having its
     * base power and toughness set to 1/1 or less without dying (Warkite Marauder's "loses all
     * abilities and has base power and toughness 0/1 until end of turn") — still on the
     * battlefield, no longer a threat or a blocker worth the name. Removing an opponent's creature
     * from combat (Spires of Orazca, False Orders) reads the same way: that attacker or blocker is
     * answered for the fight that matters, though it stays on the battlefield.
     * A battlefield-wide static base of 1/1 or less that reaches the opponent's creatures (Godhead
     * of Awe's "other creatures have base power and toughness 1/1") does the same to their whole board.
     */
    NEUTRALIZE,

    /** Draws cards. */
    DRAW,

    /**
     * Exiles cards off a library top that its controller may play this turn only — "exile the top
     * three cards of your library. Until end of turn, you may play those cards" (Act on Impulse),
     * "{R}, sacrifice two artifacts: exile the top card of your library. You may play that card this
     * turn" (Scion of Opulence). Card advantage only when spent before cleanup, so it is not [DRAW]:
     * a DRAW reading earns the end-step and idle-mana windows and counts the cards as held, and
     * these would evaporate cast into an end step. Its window is a main phase of ours with mana
     * left over to play what it exiles (`HoldPolicy.idleImpulseWindow`); cast or activated, never an
     * opponent's turn.
     *
     * An impulse that lasts past this turn ("until the end of your next turn"), or a this-turn one
     * made at the start of our own turn, is [DRAW] instead (`CardIntentAnalyzer.isLastingImpulse`).
     */
    IMPULSE,

    /** Searches a library for a card, or fetches one from outside the game (a wish). */
    TUTOR,

    /**
     * Looks at the top of its controller's library and arranges it — scry, or surveil (scry whose
     * discards go to the graveyard). No card changes hands, so it is neither [DRAW] nor [TUTOR],
     * but it is the same card flow for timing: a card seen at the opponent's end step is the card
     * seen now, so [HoldPolicy] cashes a selection-only activation there, with mana that would
     * otherwise empty, like a draw activation.
     */
    CARD_SELECTION,

    /** Produces mana, or puts extra lands onto the battlefield. */
    RAMP,

    /**
     * Makes its controller's own spells or activated abilities cheaper — "Equipment spells you cast
     * cost {1} less" (Bladegraft Aspirant), "activated abilities you activate cost {1} less"
     * (Training Grounds, Silver-Fur Master).
     *
     * Tagged apart from [RAMP] because a discount is not a mana source: it pays for nothing on its
     * own, can't be tapped for a colour, and only matters for the spells and abilities it names —
     * folding it into [RAMP] would count it as a mana source wherever the AI asks for one (the
     * mana-source prior rung, a deck's ramp role). Only a discount on the controller's own side reads
     * this way; a symmetric one (Helm of Awakening) helps the opponent as much and earns no tag.
     */
    COST_REDUCER,

    /** Multiplies damage from our sources, without also multiplying opposing sources. */
    DAMAGE_AMPLIFIER,

    /** Deals damage to an explicitly named player (may be delayed or damage to ourselves), or makes
     * an opponent lose life. This describes the recipient, not immediate lethal reach or creature removal. */
    DAMAGE_TO_PLAYERS,

    /** A continuous P/T bonus to a group of creatures — a lord or an anthem. */
    ANTHEM,

    /** Grants our creatures a chosen or printed creature type, enabling tribal payoffs without making a body or a stat bonus. */
    TRIBAL_ENABLER,

    /** Mills a player who can be an opponent, advancing a library-depletion win condition. */
    MILL,

    /** A P/T bonus to one creature: an Aura/Equipment, or a one-shot pump. */
    PUMP,

    /** An instant-speed pump — the thing you hold up for combat. */
    COMBAT_TRICK,

    /**
     * Removal by fight: two creatures deal damage equal to their power to each other.
     *
     * Tagged apart from plain [REMOVAL] because it is the one answer whose reach is not a property
     * of the card — see [CardIntent.removalReach], whose null a fight would otherwise read as
     * "destruction, toughness is no defence" when toughness is in fact the whole defence.
     */
    FIGHT,

    /** Counters a spell. */
    COUNTERSPELL,

    /**
     * Changes the target of a spell or ability on the stack — "change the target of target spell
     * with a single target" (Bolt Bend, Misdirection), "change a target of target spell or ability
     * to this creature" (Spellskite, Hydroelectric Specimen). Like [COUNTERSPELL] it answers only
     * something already on the stack — an instant one needs a spell to target before it can be
     * cast at all. It is not [PROTECTION]: that tag releases a flash body's ambush hold before
     * combat, and a redirect on arrival is worth nothing without a spell to catch. Where the
     * spell goes is the decision's question, read off what the redirected object does to the slot
     * (`SpellRedirectChoice`).
     */
    SPELL_REDIRECT,

    /**
     * Copies a spell or ability — "copy target instant or sorcery spell; you may choose new targets
     * for the copy" (Fork, Double Major, Twincast), "copy target activated or triggered ability"
     * (Lithoform Engine, Echo, Perceptive Prodigy), "when you next cast an instant or sorcery spell
     * this turn, copy that spell" (Double Vision's kin). The copy is ours whoever controls the
     * original, and worth what that object does, so the card is a second helping of the deck's best
     * spell — it rewards instants and sorceries the way prowess does (`SynergyAxes`). Like
     * [SPELL_REDIRECT] the targeted forms answer only what is already on the stack; which spell to
     * copy is the polarity reader's two-sided slot, and where the copy's new targets go is read off
     * the copied effect (`TargetSelection.decisionPolarities`).
     */
    SPELL_COPY,

    /** Changes the announced X of a spell or ability on the stack, after payment. */
    CHANGE_X,

    /** Claim the monarch's end-step draw. No card is drawn when the crown changes hands. */
    BECOME_MONARCH,

    /** Take the initiative and advance through the Undercity. */
    TAKE_INITIATIVE,

    /** Changes the active planes. */
    PLANESWALK,

    /** Changes how a plane or the planar die works. */
    PLANAR_RULE,

    /** Triggers a plane’s chaos ability. */
    CHAOS,

    /** Sets additional schemes in motion. */
    SCHEME_MOTION,

    /** Gives up an ongoing scheme. */
    ABANDON_SCHEME,

    /** Puts the top card of the supplementary Attraction deck onto the battlefield. */
    OPEN_ATTRACTION,

    /** Rolls dice, including rerolls of stored results. The payoff depends on the observer. */
    ROLL_DICE,

    /** Changes or selects die results before they are used. */
    MODIFY_DICE,

    /** Rolls to visit Attractions already on the battlefield. */
    VISIT_ATTRACTIONS,

    /** Claims the prize of an Attraction. The associated rewards have their own tags. */
    CLAIM_PRIZE,

    /** Places a sticker, enabling stickered-object payoffs even for a free name or art slot. */
    PUT_STICKER,

    /** The recipient is chosen or fixed by another effect. Do not credit us with the reward. */
    GRANT_DESIGNATION,

    /** Creates an actual card in the named zone. Conjured cards persist through zone changes. */
    CONJURE,

    /**
     * Takes cards out of a graveyard that isn't only ours — "exile target card from a graveyard"
     * (Scavenging Ooze, Carrion Locust, Mourner's Shield's imprint), "exile target player's
     * graveyard" (Tormod's Crypt, Bojuka Bog), "put target card from a graveyard on the bottom of
     * its owner's library" (Junktroller). It answers recursion, flashback and delirium before they
     * happen, but no permanent on the board: never [REMOVAL], and worth little in Limited on its own.
     * A granted "if a creature would enter and it wasn't cast, exile it instead" (Mistcaller,
     * Hallowed Moonlight) is the same answer given as the reanimation happens — and it catches
     * flickers and creature tokens too. "Cards in graveyards lose all abilities" (Yixlid Jailer)
     * leaves the cards where they are but with nothing left to use.
     */
    GRAVEYARD_HATE,

    /** Gains life. */
    LIFEGAIN,

    /** Makes a player discard. */
    DISCARD,

    /**
     * Returns cards from a graveyard, or from our own exile (Mirror of Fate), or onto our battlefield
     * from the pile a permanent exiled.
     */
    RECURSION,

    /** Creates tokens. */
    TOKEN_MAKER,

    /** Protects something: hexproof, indestructible, regeneration, damage prevention. */
    PROTECTION,

    /** Taps (or keeps tapped) a permanent — the Icy Manipulator shape. */
    TAPPER,

    /** Grants evasion (flying, menace, unblockable, …). */
    EVASION_GRANT,

    /**
     * Makes a creature better in a fight without adding to its power and toughness — one-shot or
     * static, and whichever creature the polarity reader says it lands on: a granted first strike,
     * double strike, deathtouch, lifelink, vigilance or haste, a
     * "must be blocked" that drags a blocker in, a base power and toughness it takes from
     * something bigger (Exuberant Wolfbear), or a cut to an opposing creature's power alone
     * (Ominous Sphinx's "-2/-0 until end of turn") that blunts it in the fight without killing it, or
     * a keyword stripped from one (Bonds of Mortality's hexproof and indestructible) that opens it to
     * the fight or the removal it shrugged off. Not a [PUMP]: nothing here is a +N/+N a simulation
     * or a precombat plan may add to the creature's stats.
     */
    COMBAT_ENHANCEMENT,

    /**
     * Moves Equipment onto a creature without paying its equip cost — "attach target Equipment you
     * control to target creature you control" (Halvar, Weapons Vendor), "attach any number of
     * Equipment you control to it" (Beatrix, Loyal General), "attach all Equipment on the
     * battlefield to it" (Vulshok Battlemaster). Worth the Equipment it moves, so it wants
     * Equipment in the deck and creatures to wear it; which creature gets it is the polarity reader's
     * creature slot, a gift.
     */
    EQUIPMENT_RELOCATION,

    /**
     * Turns a permanent into a copy of another permanent or card — "this becomes a copy of target
     * creature" (Lazav, the Multifarious), "equipped creature becomes a copy of up to one other
     * target creature you control" (Blade of Shared Souls), "target artifact or creature becomes a
     * copy of another target artifact or creature" (True Polymorph), "each other creature you
     * control becomes a copy of it until end of turn" (Naga Fleshcrafter). Worth the best thing it
     * can copy, which is a board question: the polarity reader keeps the copy source on our side
     * when its filter does and leaves the rest to the simulation, which sees the copied
     * characteristics and abilities on the receiving permanent.
     */
    PERMANENT_COPY,

    /** An activated ability whose cost is sacrificing a permanent — a sacrifice outlet. */
    SACRIFICE_OUTLET,

    /**
     * Stops an opponent casting spells (or a kind of spell) for a stretch of turn — Silence's "your
     * opponents can't cast spells this turn", Sphinx's Decree's "can't cast instant or sorcery spells
     * during that player's next turn", Xantid Swarm's attack trigger.
     *
     * Its payoff is spells that are never cast, which no board simulation sees: the ban leaves every
     * permanent where it was. So the tag is what tells the AI the card is disruption rather than a
     * blank, and what [HoldPolicy] reads to cast an instant-speed ban where it covers the opponent's
     * whole turn. A ban that binds its own controller too (Calamity's Wake, Conduit of Worlds) is the
     * card's price, not its point, and earns no tag — see `CardIntentAnalyzer.bansAnOpponent`.
     */
    CAST_BAN,

    /**
     * Makes an opponent's spells cost more — Thalia's "noncreature spells your opponents cast cost
     * {1} more", God-Pharaoh's Statue's "spells your opponents cast cost {2} more". Softer than a
     * [CAST_BAN]: nothing is stopped, every matching spell is a turn slower, so the tag carries no
     * timing ([HoldPolicy] reads only the ban). Like the ban, its payoff is spells that come late or
     * never, which no board simulation sees. A tax on spells aimed at our permanents is the
     * ward-like [PROTECTION] instead. A symmetric tax that spares a class of spells (Lodestone Golem's
     * "nonartifact spells", Thalia, Guardian of Thraben's "noncreature spells") is a hoser its
     * controller builds around, so it earns the tag too; an unfiltered one (Sphere of Resistance)
     * slows both sides alike and earns none.
     */
    SPELL_TAX,

    /** Gives a permanent a recurring payment to stay in play, such as cumulative upkeep. */
    UPKEEP_TAX,

    /**
     * Makes its controller's own spells cost more — Geist-Fueled Scarecrow's "creature spells you
     * cast cost {1} more", the Invasion Leeches' "white spells you cast cost {W} more", Derelor's
     * "black spells you cast cost {B} more" — or forbids some of them outright, Steel Golem's "you
     * can't cast creature spells". A drawback on the card, like [COMBAT_RESTRICTION]: the
     * price of an oversized body, never a payoff. Tagged so the static reads as understood instead
     * of "abilities not recognised", and kept apart from [SPELL_TAX] (which taxes the opponent and
     * counts as disruption) and [COST_REDUCER] (a discount) — either would price the tax as a plus.
     * It earns no prior-ladder rung and the draft heuristic scores it below zero.
     */
    OWN_SPELL_TAX,

    /**
     * Makes an opponent's creatures attack this turn if able — Imaginary Threats' "creatures target
     * opponent controls attack this turn if able", Kardur's "each creature your
     * opponents control attacks … if able".
     *
     * Like a cast ban it moves no permanent, so the board simulation sees a card spent for nothing:
     * the payoff is an attack the opponent didn't choose, and with an untap lock beside it their
     * attackers stay tapped. The tag is what tells the AI the card is disruption, and what [HoldPolicy] reads to cast
     * an instant-speed one on the opponent's turn, before attackers are declared
     * ([ForcedAttackWindow]).
     */
    FORCED_ATTACK,

    /**
     * Stops permanents entering (or dying) from triggering abilities — Torpor Orb's and Tocatli
     * Honor Guard's "creatures entering the battlefield don't cause abilities to trigger", Hushbringer's
     * enters-or-dies lock, Elesh Norn, Mother of Machines' opponents-only half.
     *
     * A lock moves nothing and its payoff is triggers that never happen, so no board simulation sees
     * it; without the tag the static read as "abilities not recognised" and the card as a blank. The
     * symmetric lock is a hoser — it shuts off its controller's own enter triggers too — so the draft
     * heuristic prices it low. It is not opponent-facing: a static has no target to aim, and the symmetric lock hits its own side too.
     */
    TRIGGER_LOCK,

    /**
     * Stops activated abilities being activated — Phyrexian Revoker's and Pithing Needle's "activated
     * abilities of sources with the chosen name can't be activated", Cursed Totem's "…of creatures".
     * Like [TRIGGER_LOCK], a lock moves nothing: its payoff is the activations that never happen,
     * which no board simulation sees. A symmetric lock hits its controller's side too, and a named one
     * only answers the card it names, so the draft heuristic prices it as a hoser. An Aura's lock on
     * what it enchants (Arrest) reads [NEUTRALIZE] instead.
     */
    ACTIVATION_LOCK,

    /**
     * Stops counters going on players or permanents — Solemnity's "Players can't get counters.
     * Counters can't be put on artifacts, creatures, enchantments, or lands", a battlefield-wide
     * "can't have +1/+1 counters put on them" (Blightbeetle's opponents-only form).
     *
     * Like [TRIGGER_LOCK], a lock moves nothing — its payoff is counters that never arrive (poison,
     * -1/-1, +1/+1, undying and persist returns) — so no board simulation sees it. The symmetric
     * form also starves its controller's own counters, so the draft heuristic prices it as a hoser.
     */
    COUNTER_LOCK,

    /**
     * Stops opponents searching libraries — Leonin Arbiter's "Players can't search libraries"
     * (with its {2} opt-out, a tax on every tutor and fetch), Ashiok, Dream Render's "spells and
     * abilities your opponents control can't cause their controller to search their library".
     *
     * Like [COUNTER_LOCK], a lock moves nothing — its payoff is the land or card a search never
     * finds — so no board simulation sees it. An opponents-only lock and a symmetric one both read;
     * one over its controller alone is a price. A sideboard hoser against a ramp or tutor deck.
     */
    SEARCH_LOCK,

    /**
     * Stops opponents gaining life, or turns their life gain into life loss — Archfiend of
     * Despair's "your opponents can't gain life", Tainted Remedy's "if an opponent would gain life,
     * that player loses that much life instead" ([LifeGainLocks]).
     *
     * Like [COUNTER_LOCK], a lock moves nothing — its payoff is life the opponent never gains — so
     * no board simulation sees it. An opponents-only lock and a symmetric one (Sulfuric Vortex,
     * Leyline of Punishment) both read; one over its controller alone (Lich) is a price. A sideboard
     * hoser against a lifegain deck in Limited.
     */
    LIFEGAIN_LOCK,

    /**
     * Stops damage being prevented — Leyline of Punishment's and Sunspine Lynx's "damage can't be
     * prevented": the opponent's fogs, damage shields and protection no longer blunt our burn and
     * attacks ([PreventionLocks]).
     *
     * Like [LIFEGAIN_LOCK], a lock moves nothing — its payoff is damage that would have been
     * prevented — so no board simulation sees it. A sideboard hoser against prevention in Limited.
     */
    PREVENTION_LOCK,

    /**
     * Caps how many cards opponents may draw each turn — Spirit of the Labyrinth's "each player
     * can't draw more than one card each turn", Narset, Parter of Veils's "each opponent can't draw
     * more than one card each turn".
     *
     * Like [LIFEGAIN_LOCK], a lock moves nothing: its payoff is the extra draws an opponent never
     * gets, which no board simulation sees. An opponents-only cap and a symmetric one both read (the
     * symmetric one binds us too, as Torpor Orb's [TRIGGER_LOCK] does); a cap on its controller
     * alone is a price and earns no tag. A sideboard hoser against a card-draw deck in Limited.
     */
    DRAW_LOCK,

    /**
     * Caps how many spells opponents may cast each turn — Rule of Law's and High Noon's "each player
     * can't cast more than one spell each turn", Curse of Exhaustion's "enchanted player can't …",
     * Deafening Silence's "… more than one noncreature spell". The cast-side sibling of
     * [DRAW_LOCK]: it moves nothing, and its payoff is the second spell an opponent never casts,
     * which no board simulation sees. An opponents-only, enchanted-player or symmetric cap reads; a
     * cap on its controller alone (Yawgmoth's Agenda, Fires of Invention) is a price and earns no tag.
     */
    CAST_CAP,

    /**
     * Caps how many permanents every player untaps — Stoic Angel's "players can't untap more than one
     * creature during their untap steps", Damping Field's "… more than one artifact", Winter Orb's
     * lands. The untap-side sibling of [DRAW_LOCK]: it moves nothing, and its payoff is the attackers
     * and mana an opponent never gets back, which no board simulation sees. Only the symmetric cap
     * earns it — it binds its controller too, so it is a lock to build around (vigilance, few tappers),
     * not a plan on its own; an opponents-only cap (Dovin Baan's emblem) reads as [TAPPER] instead.
     */
    UNTAP_LOCK,

    /**
     * Takes the tokens an opponent would create — Crafty Cutpurse's "each token that would be
     * created under an opponent's control this turn is created under your control instead".
     *
     * Tagged apart from [TOKEN_MAKER] because it makes nothing on its own: its payoff is the
     * opponent's token-making, which may never come, so counting it as a token source would feed
     * the token-synergy and card-or-token reads with tokens that don't exist. Without the tag the
     * ability read as unrecognised and the card as its bare body. It has no target to aim, so it
     * is not opponent-facing either.
     */
    TOKEN_THEFT,

    /**
     * Takes the creatures an opponent would put onto the battlefield — Gather Specimens' "if a
     * creature would enter the battlefield under an opponent's control this turn, it enters under
     * your control instead": their creature spells, reanimation and creature tokens arrive on our
     * side.
     *
     * The [TOKEN_THEFT] sibling for a redirect that isn't limited to tokens. Like it, it takes
     * nothing on its own — its payoff is the opponent's next creature, which a flash response to a
     * creature spell secures — so it is neither a removal nor a control-change read, which would
     * count a creature that may never come.
     */
    ENTRY_THEFT,

    /**
     * Shields its controller's hand against effect discards — Library of Leng's "if an effect causes
     * you to discard a card, … you may put it on top of your library instead", Nephalia Academy's
     * opponent-caused, revealed form ([DiscardShields]). The card it saves comes back as the next
     * draw, which no board simulation sees. Without the tag the replacement read as "abilities not
     * recognised". A defensive rider worth little in Limited, where discard is rare.
     */
    DISCARD_SHIELD,

    /**
     * Ends the game in its controller's favour outright — an opponent loses (Phage the Untouchable's
     * "that player loses the game", Vraska, Scheming Gorgon's −10 handing every creature of ours
     * that trigger), or its controller wins.
     *
     * Its payoff is the game, which no board simulation sees until the damage lands: the grant
     * itself moves nothing but a keyword, so the −10 read as a planeswalker spent for deathtouch.
     * The tag is what says what the card is for; [com.wingedsheep.ai.engine.evaluation.FinisherStrike]
     * is what prices a board whose attackers carry the trigger. A loss its own controller suffers
     * (Phage cast from anywhere but the hand) is the card's price and earns no tag.
     */
    GAME_WIN,

    /**
     * Keeps the game from ending in its controller's favour while it is out — Abyssal Persecutor's
     * "you can't win the game and your opponents can't lose the game". The body's price: an opponent
     * at 0 life stays in until its controller removes it themselves.
     *
     * Tagged so the card reads as more than its bare body (the static was "abilities not
     * recognised"); [com.wingedsheep.ai.engine.LimitedCardRater] prices it as a drawback. Pointed the
     * other way ("you can't lose", "your opponents can't win") it is [PROTECTION] instead.
     */
    GAME_END_DENIAL,

    /**
     * Its controller takes an extra turn — Time Walk, Timestream Navigator's "take an extra turn
     * after this one". Its payoff is a whole turn: an untap, a draw and another attack, none of which
     * the board simulation sees when the effect resolves, so without the tag the ability read as
     * "no intent". An extra turn handed to an opponent is never a play and earns no tag.
     */
    EXTRA_TURN,

    /**
     * Its controller gets an additional combat phase this turn — Relentless Assault, Aggravated
     * Assault, World at War, Aurelia's "after this phase, there is an additional combat phase". Its
     * payoff is another attack, which the board simulation doesn't see when the effect resolves, so
     * without the tag the ability read as "no intent". A trailing extra main phase is part of the
     * same plan and needs no tag of its own.
     */
    EXTRA_COMBAT,

    /**
     * Its controller controls another player during that player's next turn — Mindslaver, Worst
     * Fears, Emrakul, the Promised End, Secret of Bloodbending (CR 722). Its payoff is a turn of the
     * opponent's decisions played against them: their attacks, blocks and spells, none of which the
     * board simulation sees when the effect resolves, so without the tag the ability read as "no
     * intent". Controlling your own turn changes nothing and earns no tag.
     */
    TURN_CONTROL,

    /**
     * Casts a spell without paying its mana cost — Wildfire Eternal's and Omnispell Adept's "cast an
     * instant or sorcery spell from your hand without paying its mana cost", a cascade-like "cast it
     * without paying its mana cost" off the top of a library or out of exile. Its payoff is the mana
     * the spell didn't cost (and, from outside the hand, the card itself), which the board
     * simulation only sees once the spell resolves, so without the tag the ability read as
     * "no intent". A cast that still pays the spell's mana cost earns no tag.
     *
     * Putting a nonland permanent card from hand onto the battlefield (Kinscaer Sentry, Goblin
     * Lackey) is the same payoff without the cast, and reads the same.
     */
    FREE_SPELL,

    /**
     * Shows its controller hidden information, any time — Keeper of the Lens's and Lens of
     * Clarity's "you may look at face-down creatures you don't control", Lens of Clarity's and
     * Found Footage's "look at the top card of your library". It moves nothing and its payoff is
     * a better-informed block or draw, which no board simulation sees; without the tag the static
     * read as "abilities not recognised". Worth next to nothing in a Limited pick.
     */
    HIDDEN_INFO,

    /**
     * Lets its controller play on an opponent's turn — "you may cast creature spells as though they
     * had flash" (Prophet of Kruphix, Vedalken Orrery, Leyline of Anticipation), or "untap all lands
     * you control during each other player's untap step" (Prophet of Kruphix, Seedborn Muse), which
     * hands back the mana to do it with. Its payoff is a card held up and cast where the board has
     * moved on — an ambush blocker, a removal spell in their end step — which no board simulation
     * sees when the permanent lands, so without the tag the static read as "abilities not
     * recognised". A symmetric grant ("each player may …") helps the opponent as much and earns none.
     */
    OFF_TURN_PLAY,

    /**
     * Sets an opponent's land to another land type — Spreading Seas's "enchanted land is an
     * Island", Phantasmal Terrain's and Convincing Mirage's "enchanted land is the chosen type".
     * The land loses its other land types and the abilities its rules text gives it (CR 305.7), so
     * it taps for the wrong colour, and a utility land is stripped. Like a lock it moves no
     * permanent: its payoff is the colour of mana the opponent no longer has, which no board
     * simulation sees, so without the tag the static read as "abilities not recognised". The enchant
     * slot is aimed at an opponent's land by the polarity reader; this tag says what the card is for.
     * A land-play lock on an opponent is the same denial one step earlier — the land never arrives:
     * Turf Wound's and Moonhold's "target player can't play lands this turn"
     * ([com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect]) and Ward of Bones's
     * opponents-only [com.wingedsheep.sdk.scripting.PlayersCantPlayLands]. Kismet's and Loxodon
     * Gatekeeper's "lands your opponents control enter tapped" ([com.wingedsheep.sdk.scripting.PermanentsEnterTapped])
     * is the same denial, the land's mana a turn late. Blood Moon's and Magus of the Moon's
     * "nonbasic lands are Mountains" is the board-wide form: every nonbasic land at once.
     */
    MANA_DENIAL,

    /**
     * Lifts its controller's maximum hand size — Spellbook's and Reliquary Tower's "you have no
     * maximum hand size" static, Praetor's Counsel's and Enter the Infinite's one-shot grant
     * ([com.wingedsheep.sdk.scripting.effects.RemoveMaximumHandSizeEffect]). Its payoff is the cards
     * the cleanup step would have discarded, which no board simulation sees, so without the tag the
     * static read as "abilities not recognised". In Limited a hand rarely passes seven: a rider worth
     * very little on its own, and only a grant that covers its controller earns the tag.
     */
    NO_HAND_SIZE_LIMIT,

    /**
     * Has the activated abilities of other cards — Necrotic Ooze's "all activated abilities of all
     * creature cards in all graveyards", Skill Borrower's and Conspicuous Snoop's "of the top card of
     * your library", Myr Welder's imprinted cards. What it gains depends on cards outside the
     * battlefield, which no board simulation sees, so without the tag the static read as "abilities
     * not recognised". Often nothing in Limited, now and then a strong engine: a little under a pump.
     */
    BORROWED_ABILITIES,

    /**
     * Recolors objects beyond the battlefield — Painter's Servant's "All cards that aren't on the
     * battlefield, spells, and permanents are the chosen color in addition to their other colors",
     * Mycosynth Lattice's "… are colorless" (a [com.wingedsheep.sdk.scripting.GrantChosenColor] or
     * [com.wingedsheep.sdk.scripting.SetColors] with an off-battlefield reach). It moves nothing and
     * its payoff is the color checks it switches on or off (protection, color hosers, "spells of
     * the chosen color"), which no board simulation sees, so without the tag the static read as
     * "abilities not recognised". On its own it does next to nothing in Limited.
     *
     * Widened to every board-wide rewrite of a characteristic, not just color: a battlefield-scoped
     * non-creature [com.wingedsheep.sdk.scripting.GrantCardType] — Enchanted Evening's "All
     * permanents are enchantments in addition to their other types", Mycosynth Lattice's "… are
     * artifacts", March of the Machines's "each noncreature artifact is an artifact creature" —
     * switches type checks on the same way — or a battlefield group's colors ("All Slivers are colorless",
     * Ghostflame Sliver). A type grant on the source or its host (a man-land, an
     * animation Aura) is read elsewhere.
     */
    RECOLOR,

    /**
     * Rewrites a rule for every player alike — Furnace of Rath's and Dictate of the Twin Gods'
     * "if a source would deal damage …, it deals double that damage instead" over any source and
     * recipient, Root Maze's "artifacts and lands enter tapped", Upwelling's "players don't lose
     * unspent mana as steps and phases end". It hits its controller as hard as the opponent, so it
     * is neither a payoff nor a drawback: a build-around that favours whichever side the deck is
     * built to exploit it (the aggressor under a damage doubler, the deck already on board under an
     * entry tax). Tagged so the card reads as understood instead of a blank, and kept apart from the
     * one-sided tags — [DAMAGE_AMPLIFIER] for "sources you control", [MANA_DENIAL] for an
     * opponents-only entry tax — which would price it as pure upside. Priced like a hoser.
     */
    SYMMETRIC_RULE,

    /**
     * Redistributes permanents among players, restores them to their owners or lends a creature.
     * The board determines who gains from the transfer. It need not take anything from an opponent.
     */
    CONTROL_TRANSFER,
}

/** When a card's payoff happens — the axis the hold policy reasons about. */
enum class Speed {
    /** Sorcery-speed: an instant/sorcery without flash, or a permanent's ETB. */
    SORCERY,

    /** Castable on the opponent's turn: an instant, or anything with flash. */
    INSTANT,

    /** A continuous effect that needs no activation. */
    STATIC,

    /** Pays a cost to do something, repeatedly. */
    ACTIVATED,
}
