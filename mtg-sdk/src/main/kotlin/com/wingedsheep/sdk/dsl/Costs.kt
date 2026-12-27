package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs.Composite
import com.wingedsheep.sdk.dsl.Costs.Mana
import com.wingedsheep.sdk.dsl.Costs.RemoveCounters
import com.wingedsheep.sdk.dsl.Costs.RemoveXCounters
import com.wingedsheep.sdk.dsl.Costs.additional.Behold
import com.wingedsheep.sdk.dsl.Costs.additional.ExileFromStorage
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AdditionalCost
import com.wingedsheep.sdk.scripting.CardCostAction
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.costs.CardMeasure
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.costs.TapCostDirection
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.costs.VariableCostMeasure
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Facade object providing convenient access to cost types.
 *
 * Three cost families live here behind a single namespace:
 * - [Costs] top-level members wrap [AbilityCost] (activated-ability costs).
 * - [Costs.additional] wraps [AdditionalCost] (extra costs paid while casting a spell).
 * - [Costs.pay] wraps [PayCost] (payable costs for "unless you …" / morph / choice mechanics).
 *
 * Usage:
 * ```kotlin
 * Costs.Tap
 * Costs.Mana("{2}")
 * Costs.Sacrifice(Filters.Creature)
 * Costs.Composite(Costs.Tap, Costs.Sacrifice(Filters.Self))
 * Costs.additional.SacrificePermanent(Filters.Creature)
 * Costs.pay.PayLife(3)
 * ```
 */
object Costs {

    // =========================================================================
    // Simple Costs
    // =========================================================================

    /**
     * No cost ({0}) — the ability is free to activate.
     */
    val Free: AbilityCost = AbilityCost.Free

    /**
     * Tap this permanent ({T}).
     */
    val Tap: AbilityCost = AbilityCost.Tap

    /**
     * Untap this permanent ({Q}).
     */
    val Untap: AbilityCost = AbilityCost.Untap

    /**
     * Exert this permanent (CR 701.43a) — it won't untap during your next untap step.
     */
    val Exert: AbilityCost = AbilityCost.Exert

    // =========================================================================
    // Mana Costs
    // =========================================================================

    /**
     * Pay mana cost from string (e.g., "{2}{B}").
     */
    fun Mana(cost: String): AbilityCost =
        AbilityCost.Atom(CostAtom.Mana(ManaCost.parse(cost)))

    /**
     * Pay mana cost from ManaCost object.
     */
    fun Mana(cost: ManaCost): AbilityCost =
        AbilityCost.Atom(CostAtom.Mana(cost))

    // =========================================================================
    // Life Costs
    // =========================================================================

    /**
     * Pay life.
     */
    fun PayLife(amount: Int): AbilityCost =
        AbilityCost.Atom(CostAtom.PayLife(amount))

    /**
     * Pay life equal to an amount priced from game state as the cost is paid — War Room's "Pay
     * life equal to the number of colors in your commanders' color identity" is
     * `PayLife(DynamicAmounts.commanderColorIdentityCount())`; Hand of Vecna's "Pay 1 life for
     * each card in your hand" is `PayLife(DynamicAmounts.cardsInYourHand())`. Only
     * amounts [CostAtom.PayLife] admits (a [DynamicAmount.CommanderColorIdentityCount] or a
     * `DynamicAmounts.count` for `Player.You`, or a positive multiple of a counter
     * count on the source) are accepted.
     */
    fun PayLife(amount: DynamicAmount): AbilityCost =
        AbilityCost.Atom(CostAtom.PayLife(amount))

    /**
     * Pay X life, where X is the value chosen for the ability's `{X}` mana cost
     * (e.g. "{X}{B}, {T}, Pay X life: ..." on Krumar Initiate).
     */
    val PayXLife: AbilityCost = AbilityCost.PayXLife

    // =========================================================================
    // Sacrifice Costs
    // =========================================================================

    /**
     * Sacrifice a permanent matching the filter.
     */
    fun Sacrifice(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.Sacrifice(filter))

    /**
     * Sacrifice another permanent matching the filter (excludes the source permanent).
     */
    fun SacrificeAnother(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.Sacrifice(filter, excludeSelf = true))

    /**
     * Sacrifice multiple permanents matching the filter.
     *
     * @param distinctNames when true the sacrificed permanents must all have different names
     *   ("sacrifice three artifact tokens with different names" — Transmutation Font).
     */
    fun SacrificeMultiple(
        count: Int,
        filter: GameObjectFilter = GameObjectFilter.Any,
        distinctNames: Boolean = false
    ): AbilityCost =
        AbilityCost.Atom(CostAtom.Sacrifice(filter, count = count, distinctNames = distinctNames))

    // =========================================================================
    // Discard Costs
    // =========================================================================

    /**
     * Discard a card (any card).
     */
    val DiscardCard: AbilityCost = AbilityCost.Atom(CostAtom.Discard())

    /**
     * Discard one or more cards matching the filter.
     *
     * @param count how many cards to discard
     * @param atRandom when true, the engine picks the discarded cards at random (no player choice)
     * @param sameName when true the discarded cards must all have the same name — "Discard two
     *   nonland cards with the same name" (Sphinx of the Chimes)
     * @param distinctNames require one card per name (Ormos)
     */
    fun Discard(
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: Int = 1,
        atRandom: Boolean = false,
        sameName: Boolean = false,
        distinctNames: Boolean = false
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.Discard(count, filter, random = atRandom, sameName = sameName, distinctNames = distinctNames)
    )

    /**
     * Discard [count] cards chosen at random (e.g. Meteor Storm's "Discard two cards at random").
     */
    fun DiscardAtRandom(count: Int, filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.Discard(count, filter, random = true))

    /**
     * Discard your entire hand.
     */
    val DiscardHand: AbilityCost = AbilityCost.DiscardHand

    /**
     * Put [count] cards matching [filter] from your hand on top of your library — Leashling's
     * "Put a card from your hand on top of your library: …". Not a discard: nothing reaches the
     * graveyard and no discard trigger fires.
     */
    fun PutFromHandOnTopOfLibrary(
        count: Int = 1,
        filter: GameObjectFilter = GameObjectFilter.Any
    ): AbilityCost = AbilityCost.Atom(CostAtom.PutOnLibrary(count, filter))

    /** Put matching cards from your graveyard on the bottom of your library in any order. */
    fun PutFromGraveyardOnBottomOfLibrary(
        count: Int = 1,
        filter: GameObjectFilter = GameObjectFilter.Any
    ): AbilityCost = AbilityCost.Atom(CostAtom.PutOnLibrary(count, filter, Zone.GRAVEYARD, ZonePlacement.Bottom))

    /**
     * Reveal [count] cards matching [filter] from your hand as an activation cost; the cards stay
     * in hand (CR 701.20b). [sharedColor] for "… that share a color" — Illuminated Folio's
     * "{1}, {T}, Reveal two cards from your hand that share a color: Draw a card." The player
     * always chooses which cards to reveal (it's information), unless their hand is exactly [count].
     */
    fun RevealFromHand(
        count: Int = 1,
        filter: GameObjectFilter = GameObjectFilter.Any,
        sharedColor: Boolean = false
    ): AbilityCost = AbilityCost.Atom(CostAtom.RevealFromHand(filter, count, sharedColor))

    /** Reveal every card in your hand until the activated ability leaves the stack. */
    val RevealHand: AbilityCost = AbilityCost.Atom(CostAtom.RevealFromHand(count = 0, entireHand = true))

    // =========================================================================
    // Mill Costs
    // =========================================================================

    /**
     * Mill a card as a cost — "{T}, Mill a card: Add {C}" (Deranged Assistant).
     *
     * Unpayable with an empty library (CR 701.17b), and takes no player selection: the milled card
     * is the top of the library.
     */
    val MillCard: AbilityCost = AbilityCost.Atom(CostAtom.Mill())

    /**
     * Mill [count] cards as a cost. Unpayable unless the library holds at least [count] cards
     * (CR 701.17b).
     */
    fun Mill(count: Int): AbilityCost = AbilityCost.Atom(CostAtom.Mill(count))

    /**
     * Exile the top [count] cards of your library as a cost — "{R}, Exile the top ten cards of
     * your library" (Arc-Slogger).
     *
     * The exile twin of [Mill]: no player selection (the cards are the top of the library), and
     * unpayable unless the library holds at least [count] cards (CR 118.3). Not to be confused
     * with [ExileFromGraveyard]-style *chosen*-card costs, which mean "choose N", not "the top N".
     */
    fun ExileTopOfLibrary(count: Int): AbilityCost =
        AbilityCost.Atom(CostAtom.ExileTopOfLibrary(count))

    /**
     * Discard this card (for cycling and similar abilities).
     */
    val DiscardSelf: AbilityCost = AbilityCost.DiscardSelf

    /**
     * Reveal this card from your hand (Tetzimoc, Primal Death) — pair with
     * `activateFromZone = Zone.HAND`. The card stays in hand; no player selection.
     */
    val RevealSelf: AbilityCost = AbilityCost.RevealSelf()

    /**
     * Reveal this card from your hand and play with it revealed [until] that duration ends or it
     * leaves your hand — forecast's reveal (CR 702.57b). [RevealSelf] is the momentary reveal.
     */
    fun RevealSelf(until: Duration): AbilityCost = AbilityCost.RevealSelf(until)

    /**
     * Discard the specific card you drew most recently this turn (Jandor's Ring).
     * Unpayable when you haven't drawn a card this turn, or the tracked card has
     * since left your hand. The engine resolves the card automatically — no player
     * selection is required at payment time.
     */
    val DiscardLastDrawnThisTurn: AbilityCost = AbilityCost.DiscardLastDrawnThisTurn

    /**
     * Sacrifice this permanent (for abilities that sacrifice themselves as cost).
     */
    val SacrificeSelf: AbilityCost = AbilityCost.SacrificeSelf

    /**
     * Exile this creature (for abilities that exile themselves as cost).
     */
    val ExileSelf: AbilityCost = AbilityCost.ExileSelf

    /**
     * Return this permanent to its owner's hand (for abilities that bounce themselves as cost —
     * Maze's End). No player selection: the source is the only thing that moves. Contrast
     * [ReturnToHand], the choose-a-permanent-you-control bounce cost, which excludes the source.
     */
    val ReturnSelfToHand: AbilityCost = AbilityCost.ReturnSelfToHand

    /**
     * Put this card on the bottom of its owner's library (Daniels, Temporal Agent's "Put this card
     * from your graveyard on the bottom of your library", with `activateFromZone = Zone.GRAVEYARD`).
     */
    val PutSelfOnBottomOfLibrary: AbilityCost = AbilityCost.PutSelfIntoLibrary(ZonePlacement.Bottom)

    /** Put this card on top of its owner's library — the [PutSelfOnBottomOfLibrary] mirror. */
    val PutSelfOnTopOfLibrary: AbilityCost = AbilityCost.PutSelfIntoLibrary(ZonePlacement.Top)

    /**
     * Exile the permanent that granted this activated ability (e.g., the equipment
     * granting the ability to its equipped creature, like The Dominion Bracelet).
     */
    val ExileGrantingPermanent: AbilityCost = AbilityCost.ExileGrantingPermanent

    /**
     * Sacrifice the permanent that granted this activated ability (e.g., the Equipment
     * granting the ability to its equipped creature, like Deconstruction Hammer). The
     * self-sacrifice sibling of [ExileGrantingPermanent]; the granter is resolved at
     * activation time, so it sacrifices exactly the granting permanent (CR 201.5a).
     */
    val SacrificeGrantingPermanent: AbilityCost = AbilityCost.SacrificeGrantingPermanent

    /**
     * Tap the permanent that granted this activated ability — "Tap Fishing Pole" inside the
     * ability the Equipment grants its equipped creature. Compose with [Tap] when the printed cost
     * taps both the host (`{T}`) and the granter.
     */
    val TapGrantingPermanent: AbilityCost = AbilityCost.TapGrantingPermanent

    /**
     * Remove all [counterType] counters from this permanent — "{T}, Remove all +1/+1 counters from
     * Molten Hydra: It deals damage to any target equal to the number of +1/+1 counters removed
     * this way." Read the count with [DynamicAmounts.countersRemovedAsCost].
     */
    fun RemoveAllCountersFromSelf(counterType: CounterType): AbilityCost =
        AbilityCost.RemoveAllCounters(counterType)

    /**
     * Remove all [counterType] counters from the permanent that granted this activated ability —
     * the counter member of the granter-cost family: Hankyu grants the equipped creature "{T},
     * Remove all aim counters from Hankyu: This creature deals damage to any target equal to the
     * number of aim counters removed this way." Read the count with
     * [DynamicAmounts.countersRemovedAsCost].
     */
    fun RemoveAllCountersFromGrantingPermanent(counterType: CounterType): AbilityCost =
        AbilityCost.RemoveAllCounters(counterType, fromGrantingPermanent = true)

    /**
     * Sacrifice a creature of the type chosen when this permanent entered the battlefield.
     * Used by cards like Doom Cannon.
     */
    val SacrificeChosenCreatureType: AbilityCost = AbilityCost.SacrificeChosenCreatureType

    /**
     * Tap the creature this aura is attached to.
     * The Aura activates this ability. A granted ability with the tap symbol uses [Tap] instead.
     */
    val TapAttachedCreature: AbilityCost = AbilityCost.TapAttachedCreature

    /**
     * "Reveal the creature type you chose" — publish the secret creature type this permanent's
     * controller noted with `Effects.SecretlyChooseCreatureType(...)`, and hand it to the ability's
     * effect as `chosenValues["chosenCreatureType"]` (A Killer Among Us). Only the player who made
     * the note can pay it; see [CostAtom.RevealNotedCreatureType].
     */
    val RevealNotedCreatureType: AbilityCost = AbilityCost.Atom(CostAtom.RevealNotedCreatureType)

    /** Reveal the opponent this player secretly chose for this object. */
    val RevealChosenOpponent: AbilityCost = AbilityCost.Atom(CostAtom.RevealChosenOpponent)

    /**
     * "Unattach this Equipment" (Sunforger) — detach the source from the permanent it is attached
     * to, without moving zones (CR 701.3d). Only payable while it *is* attached, which is the whole
     * of Sunforger's first ruling. See [CostAtom.Unattach].
     */
    val Unattach: AbilityCost = AbilityCost.Atom(CostAtom.Unattach())

    /**
     * "Unattach [this Equipment]" inside an ability the Equipment *grants* (Toralf's Hammer's
     * "{1}{R}, {T}, Unattach Toralf's Hammer: …") — detaches the granter, not the host that has the
     * ability. The Unattach sibling of [TapGrantingPermanent]. See [CostAtom.Unattach].
     */
    val UnattachGrantingPermanent: AbilityCost = AbilityCost.Atom(CostAtom.Unattach(ofGrantingPermanent = true))

    // =========================================================================
    // Exile Costs
    // =========================================================================

    /**
     * Exile cards from graveyard.
     */
    fun ExileFromGraveyard(count: Int, filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD, filter, count))

    /** Read graveyard order after filtering, e.g. the top creature card for Necratog. */
    fun ExileTopOfGraveyard(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD, filter, topOnly = true))

    /**
     * "Exile a creature card from your graveyard and pay its mana cost" (Back from the Brink): the
     * exile atom that picks one card matching [filter] from your graveyard, plus
     * [AbilityCost.ExiledCardManaCost], which the engine prices against the card picked. Read the
     * card at resolution with `CardSource.ExiledAsCost`.
     */
    fun ExileAndPayItsManaCost(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost = AbilityCost.Composite(
        listOf(AbilityCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD, filter, 1)), AbilityCost.ExiledCardManaCost)
    )

    /**
     * "Exile a card from your hand" — exile [count] cards matching [filter] from the activating
     * player's hand (Q, Stacking the Deck's granted exile ability).
     */
    fun ExileFromHand(count: Int = 1, filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.ExileFrom(Zone.HAND, filter, count))

    /**
     * "Exile an instant or sorcery spell you control" — exile [count] spells matching [filter] that
     * the activating player controls from the stack (Nivmagus Elemental). An exiled spell leaves
     * the stack without being countered, so it never resolves.
     */
    fun ExileSpellYouControl(count: Int = 1, filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.ExileFrom(Zone.STACK, filter, count))

    /**
     * "Exile another [filter] card from your graveyard" — the graveyard exile cost of an ability
     * activated *from* that graveyard, where the activating card itself can't pay (Gallia, Tragic
     * Host).
     */
    fun ExileAnotherFromGraveyard(count: Int = 1, filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD, filter, count, excludeSelf = true))

    /**
     * "Put a card an opponent owns from exile into that player's graveyard" — the BFZ *processor*
     * activation cost (Cryptic Cruiser, Oracle of Dust, Void Attendant). Every player's exile is in
     * the pool and [filter] (an opponent's card, by default) narrows it; each chosen card goes to
     * its owner's graveyard. A [CostAtom.ExileFrom] with `destination = GRAVEYARD`. The resolving
     * effect names the card with `EffectTarget.PutIntoGraveyardAsCost`.
     */
    fun PutFromExileIntoGraveyard(
        count: Int = 1,
        filter: GameObjectFilter = GameObjectFilter.Any.ownedByOpponent(),
    ): AbilityCost =
        AbilityCost.Atom(
            CostAtom.ExileFrom(Zone.EXILE, filter, count, anyPlayersZone = true, destination = Zone.GRAVEYARD)
        )

    /**
     * Exile [count] cards matching [filter] from a *single* graveyard — any player's, but all
     * from the same one (Night Soil). The pool is every graveyard; the constraint is that the
     * chosen cards share an owner.
     */
    fun ExileFromSingleGraveyard(count: Int, filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(
            CostAtom.ExileFrom(Zone.GRAVEYARD, filter, count, anyPlayersZone = true, singleZone = true)
        )

    /**
     * Exile exactly [count] permanents matching [filter] from the battlefield as a cost —
     * "Exile a creature you control:" (City of Shadows).
     *
     * The fixed-count sibling of [ExilePermanents], which is variable-count and derives the
     * ability's X from what was exiled. Use this one whenever the card names a specific number and
     * nothing downstream reads an X.
     *
     * Only permanents you control can pay it, whoever owns them. Pass [excludeSelf] for
     * "exile **another** …" (Curie, Emergent Intelligence), which the source can't pay with itself.
     *
     * The exile is a full zone transition, and the resolving ability can name what it exiled as
     * `EffectTarget.ExiledAsCost` — read as it last existed on the battlefield.
     */
    fun ExilePermanentsFixed(
        count: Int = 1,
        filter: GameObjectFilter = GameObjectFilter.Any,
        excludeSelf: Boolean = false,
        distinctNames: Boolean = false,
    ): AbilityCost =
        AbilityCost.Atom(
            CostAtom.ExileFrom(Zone.BATTLEFIELD, filter, count, excludeSelf = excludeSelf, distinctNames = distinctNames)
        )

    /**
     * Exile X cards from graveyard, where X is the ability's X value.
     *
     * Set [linkToSource] when another ability on the same permanent reads the cards this payment
     * exiled — "a creature card exiled with it" (Ludevic, Necrogenius).
     */
    fun ExileXFromGraveyard(
        filter: GameObjectFilter = GameObjectFilter.Any,
        linkToSource: Boolean = false,
    ): AbilityCost =
        AbilityCost.ExileXFromGraveyard(filter, linkToSource)

    /**
     * Discard X cards, where X is the ability's X value — chosen by how many cards are discarded
     * when there is no `{X}` mana (Gix, Yawgmoth Praetor: "{4}{B}{B}{B}, Discard X cards: …").
     */
    fun DiscardX(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.DiscardX(filter)

    /**
     * Reveal X cards matching [filter] from your hand, where X is the ability's X value — chosen by
     * how many cards are revealed when there is no `{X}` mana (Martyr of Sands: "{1}, Reveal X white
     * cards from your hand, Sacrifice this creature: You gain three times X life."). The cards stay
     * in hand, revealing none makes X = 0, and targets are chosen once X is known.
     */
    fun RevealX(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.RevealX(filter)

    /**
     * Discard a card with mana value X — "Discard a card with mana value X: Counter target spell
     * with mana value X." (Kozilek, the Great Distortion). The discarded card's mana value is X:
     * without `{X}` mana the pick announces it (and any X-bounded target is chosen after); with
     * `{X}` mana (Knollspine Invocation) only a card of exactly that mana value may be discarded.
     */
    fun DiscardCardWithManaValueX(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.DiscardX(filter, VariableCostMeasure.TOTAL_MANA_VALUE, count = 1)

    /**
     * Collect evidence [amount] (CR 701.59) — exile any number of cards from your graveyard with
     * total mana value [amount] or greater. Unlike [ExileFromGraveyard] the constraint is a floor on
     * the exiled cards' **total mana value**, not on their count. Per CR 701.59b the ability is not
     * activatable at all when the graveyard can't reach [amount].
     *
     * For the *linked* cast-time shape ("you may collect evidence N" + "if evidence was collected")
     * use the `collectEvidence()` DSL helper on [CardBuilder] instead — it rides the
     * optional-additional-cost rail so the declaration is observable.
     *
     * Set [linkToSource] when a later ability on the same permanent reads the cards this payment
     * exiled — "cards exiled with it" (Kylox's Voltstrider). They then land in the source's
     * linked-exile pile, which [com.wingedsheep.sdk.scripting.effects.CardSource.FromLinkedExile]
     * gathers back.
     */
    fun CollectEvidence(amount: Int, linkToSource: Boolean = false): AbilityCost =
        AbilityCost.Atom(CostAtom.CollectEvidence(amount, linkToSource))

    /**
     * Exile any number of cards matching [filter] from your graveyard whose summed [measure]
     * reaches [minTotal] — the unnamed, filtered generalization of [CollectEvidence]'s shape.
     *
     * Baron Helmut Zemo's boast cost ("Exile any number of black cards from your graveyard with
     * fifteen or more black mana symbols among their mana costs") is
     * `ExileFromGraveyardForTotal(15, CardMeasure.ColoredManaSymbols(listOf(Color.BLACK)),
     * Filters.Unified.withColor(Color.BLACK))`; prefer [ExileFromGraveyardForColoredSymbols], which
     * derives the colour filter from the same colours it counts.
     *
     * Like collect evidence, the count is free and the *sum* is the constraint, and the cost fails
     * closed: an ability whose graveyard can't reach [minTotal] isn't offered at all.
     */
    fun ExileFromGraveyardForTotal(
        minTotal: Int,
        measure: CardMeasure,
        filter: GameObjectFilter = GameObjectFilter.Any,
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.ExileFromGraveyardForTotal(filter = filter, measure = measure, minTotal = minTotal)
    )

    /**
     * "Exile any number of [color] cards from your graveyard with [minSymbols] or more [color] mana
     * symbols among their mana costs" (Baron Helmut Zemo) — [ExileFromGraveyardForTotal] with the
     * pip measure and the matching colour filter derived from one list of colours, so the two can't
     * drift apart.
     *
     * The colour filter and the pip count are *not* redundant: colour is a characteristic while the
     * count reads printed pips, so the filter is what keeps a black card with no black pips (and a
     * blue card with a `{B/U}` pip) on the right side of the printed wording.
     */
    fun ExileFromGraveyardForColoredSymbols(
        minSymbols: Int,
        vararg colors: Color,
    ): AbilityCost {
        require(colors.isNotEmpty()) { "ExileFromGraveyardForColoredSymbols needs at least one color" }
        // `withAnyColor` (union), matching `ManaCost.coloredSymbolCount`'s union over the same
        // colours: a card contributing a pip of *any* requested colour is one the cost may spend.
        val colorFilter = GameObjectFilter.Any.withAnyColor(*colors)
        return ExileFromGraveyardForTotal(
            minTotal = minSymbols,
            measure = CardMeasure.ColoredManaSymbols(colors.toList()),
            filter = colorFilter,
        )
    }

    /**
     * Exile one or more permanents matching [filter] you control (variable count, at least
     * [minCount]); with [excludeSelf] the ability's own source is excluded ("one or more *other*
     * …"). By default the exiled set's **total mana value** becomes the ability's X value — read it
     * with `DynamicAmount.XValue` (e.g. to bound a reanimation target "with mana value X or less");
     * pass [xMeasure] `COUNT` for the "for each permanent exiled this way" shape instead.
     * Backs Fabrication Foundry's "Exile one or more other artifacts you control with total mana
     * value X" activation cost. Pair with a sorcery-speed timing rule where the card demands it.
     */
    fun ExilePermanents(
        filter: GameObjectFilter = GameObjectFilter.Any,
        minCount: Int = 1,
        excludeSelf: Boolean = true,
        xMeasure: VariableCostMeasure = VariableCostMeasure.TOTAL_MANA_VALUE,
        minMeasure: Int = 0,
        maxCount: Int? = null
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.VariablePermanents(
            filter, minCount, excludeSelf, PermanentCostAction.EXILE, xMeasure, minMeasure, maxCount
        )
    )

    /**
     * Sacrifice one or more permanents matching [filter] you control (variable count, at least
     * [minCount]) — the sacrificing twin of [ExilePermanents]. The number sacrificed becomes the
     * ability's X value by default, so the resolving effect can scale with it via
     * `DynamicAmount.XValue` ("for each artifact sacrificed this way" — Radiant Lotus).
     *
     * [excludeSelf] defaults to false: the ability's own source is usually a legal choice for its
     * own cost (Radiant Lotus is an artifact and may sacrifice itself). Pass [xMeasure]
     * `TOTAL_MANA_VALUE` for the "with total mana value X" shape, and `maxCount = 1` with it for
     * "sacrifice an artifact with mana value X" (Scrap Welder) — one permanent, whose own mana
     * value is the X a "mana value less than X" target is measured against.
     */
    fun SacrificePermanents(
        filter: GameObjectFilter = GameObjectFilter.Any,
        minCount: Int = 1,
        excludeSelf: Boolean = false,
        xMeasure: VariableCostMeasure = VariableCostMeasure.COUNT,
        minMeasure: Int = 0,
        maxCount: Int? = null
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.VariablePermanents(
            filter, minCount, excludeSelf, PermanentCostAction.SACRIFICE, xMeasure, minMeasure, maxCount
        )
    )

    /**
     * Tap one or more untapped permanents matching [filter] you control (variable count, at least
     * [minCount]) — the tapping twin of [ExilePermanents] and [SacrificePermanents], and the third
     * value of [PermanentCostAction] the other two already name.
     *
     * Tapping this way is a cost rather than the `{T}` symbol, so summoning sickness (CR 302.6)
     * does not apply and only untapped permanents may be chosen (CR 701.26a). Pass [minMeasure]
     * with [VariableCostMeasure.TOTAL_POWER] for Mossbridge Troll's "tap any number of untapped
     * creatures you control other than this creature with total power 10 or greater"; the
     * additional-cost twin of that shape is [Additional.TapForTotalPower].
     */
    fun TapPermanentsVariable(
        filter: GameObjectFilter = GameObjectFilter.Creature,
        minCount: Int = 1,
        excludeSelf: Boolean = false,
        xMeasure: VariableCostMeasure = VariableCostMeasure.COUNT,
        minMeasure: Int = 0
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.VariablePermanents(
            filter, minCount, excludeSelf, PermanentCostAction.TAP, xMeasure, minMeasure
        )
    )

    // =========================================================================
    // Loyalty Costs
    // =========================================================================

    /**
     * Add loyalty counters (positive) or remove them (negative).
     */
    fun Loyalty(change: Int): AbilityCost =
        AbilityCost.Loyalty(change)

    /** Remove the chosen X loyalty counters from the source (−X). */
    val LoyaltyX: AbilityCost = AbilityCost.LoyaltyX

    // =========================================================================
    // Tap Permanents Costs
    // =========================================================================

    /**
     * Tap permanents you control (e.g., "Tap five untapped Clerics you control").
     * Set [excludeSelf] for "tap N other untapped … you control" (excludes the source permanent),
     * and [sharedCreatureType] for "… that share a creature type" (Weight of Conscience).
     */
    fun TapPermanents(
        count: Int,
        filter: GameObjectFilter = GameObjectFilter.Creature,
        excludeSelf: Boolean = false,
        sharedCreatureType: Boolean = false
    ): AbilityCost = AbilityCost.Atom(CostAtom.TapPermanents(count, filter, excludeSelf, sharedCreatureType))

    /**
     * Untap tapped permanents you control — the mirror of [TapPermanents] ("Untap two tapped
     * creatures you control", Halo Fountain). Not the `{Q}` symbol: it untaps *other* permanents,
     * summoning-sick ones included, and is unpayable with fewer than [count] tapped matches.
     */
    fun UntapPermanents(
        count: Int,
        filter: GameObjectFilter = GameObjectFilter.Creature,
        excludeSelf: Boolean = false
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.TapPermanents(count, filter, excludeSelf, direction = TapCostDirection.UNTAP)
    )

    /**
     * Tap another untapped permanent you control (e.g., "Tap another untapped permanent you control").
     * Excludes the source permanent from the tap candidates.
     * Pass `GameObjectFilter.Creature` to restrict to creatures, etc.
     */
    fun TapAnotherPermanent(filter: GameObjectFilter = GameObjectFilter.Any): AbilityCost =
        AbilityCost.Atom(CostAtom.TapPermanents(count = 1, filter = filter, excludeSelf = true))

    /**
     * Tap X permanents you control, where X is the ability's chosen X value.
     * Example: "Tap X untapped Knights you control" for Aryel, Knight of Windgrace.
     */
    fun TapXPermanents(filter: GameObjectFilter = GameObjectFilter.Creature): AbilityCost =
        AbilityCost.TapXPermanents(filter)

    // =========================================================================
    // Return to Hand Costs
    // =========================================================================

    /**
     * Return a permanent matching the filter to its owner's hand. [youControl] scopes the pool to
     * the payer's own permanents; pass false for a cost whose ruling is control-agnostic.
     */
    fun ReturnToHand(
        filter: GameObjectFilter = GameObjectFilter.Any,
        count: Int = 1,
        youControl: Boolean = true
    ): AbilityCost = AbilityCost.Atom(CostAtom.ReturnToHand(filter, count, youControl))

    // =========================================================================
    // Counter Removal Costs
    // =========================================================================

    /**
     * Remove a fixed number of +1/+1 counters from among permanents you control matching
     * [filter]. Use this for fixed-count costs that aren't creature-only (e.g., Iron Spider:
     * "Remove two +1/+1 counters from among artifacts you control"). Use
     * [RemoveXCounters] for player-chosen X.
     * Delegates to [RemoveCounters].
     */
    fun RemovePlusOnePlusOneCounters(filter: GameObjectFilter, count: Int): AbilityCost =
        AbilityCost.Atom(CostAtom.RemoveCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmount.Fixed(count), filter))

    /**
     * Remove one or more counters of the specified type from this permanent.
     * Used for artifacts with charge/gem counters as activation costs.
     * Delegates to [RemoveCounters] with [self] = true.
     */
    fun RemoveCounterFromSelf(counterType: CounterType?, count: Int = 1): AbilityCost =
        AbilityCost.Atom(CostAtom.RemoveCounters(counterType, DynamicAmount.Fixed(count), self = true))

    /**
     * Put [count] counters of [counterType] on this permanent as part of the activation cost —
     * "{T}, Put a page counter on this artifact: Scry 1" (Mazemind Tome). The accruing mirror of
     * [RemoveCounterFromSelf]; payable whenever counters can be put on this permanent, since it costs
     * the player nothing they must have (Solemnity makes it unpayable — Devoted Druid).
     */
    fun PutCounterOnSelf(counterType: CounterType, count: Int = 1): AbilityCost =
        AbilityCost.Atom(CostAtom.PutCountersOnSelf(counterType, count))

    /** Pay counters from the player paying this cost. */
    fun PayPlayerCounters(counterType: CounterType, amount: Int = 1): AbilityCost =
        PayPlayerCounters(counterType, DynamicAmount.Fixed(amount))

    fun PayPlayerCounters(counterType: CounterType, amount: DynamicAmount): AbilityCost =
        AbilityCost.Atom(CostAtom.PayPlayerCounters(counterType, amount))

    /**
     * Remove [count] counters of the specified [counterType] (or any type when null)
     * from among permanents matching [filter] you control. When [counterType] is null
     * (default), counters of any type may be removed in any combination.
     *
     * Examples:
     * - `Costs.RemoveCounters(count = 2, counterType = CounterType.PLUS_ONE_PLUS_ONE, filter = Filters.Artifact)`
     *   — "Remove two +1/+1 counters from among artifacts you control"
     * - `Costs.RemoveCounters(count = 3, filter = Filters.Creature)`
     *   — "Remove three counters from among creatures you control" (any type)
     * - `Costs.RemoveCounters(counterType = CounterType.TIME, exileFilter = GameObjectFilter.Any.suspended())`
     *   — "Remove a time counter from a permanent you control or suspended card you own"
     *
     * [exileFilter] adds matching cards you own in exile to the pool; null keeps it to permanents.
     */
    fun RemoveCounters(
        count: Int = 1,
        counterType: CounterType? = null,
        filter: GameObjectFilter = GameObjectFilter.Permanent,
        exileFilter: GameObjectFilter? = null,
        allowedTypes: Set<CounterType> = emptySet(),
    ): AbilityCost = AbilityCost.Atom(
        CostAtom.RemoveCounters(
            counterType, DynamicAmount.Fixed(count), filter, exileFilter = exileFilter, allowedTypes = allowedTypes
        )
    )

    /**
     * Remove X counters of any type from among creatures you control.
     * X is the value chosen for this ability's variable cost.
     *
     * Pass [self] for "remove any number of counters from ~" (The Astonishing Ant-Man), where the
     * counters come off the ability's own source. That takes the direct payment path; the default
     * filter-based form instead asks the player to distribute the removal across matching
     * permanents, which is wrong — and unpayable — for a self-scoped cost.
     */
    fun RemoveXCounters(
            counterType: CounterType? = null,
            count: DynamicAmount = DynamicAmount.XValue,
            filter: GameObjectFilter = GameObjectFilter.Permanent,
            self: Boolean = false,
            singleObject: Boolean = false
        ): AbilityCost = AbilityCost.Atom(
            CostAtom.RemoveCounters(counterType, count, filter, self, singleObject = singleObject)
        )

    // =========================================================================
    // Composite Costs
    // =========================================================================

    /**
     * Combine multiple costs.
     */
    fun Composite(vararg costs: AbilityCost): AbilityCost =
        AbilityCost.Composite(costs.toList())

    /**
     * Combine multiple costs from a list.
     */
    fun Composite(costs: List<AbilityCost>): AbilityCost =
        AbilityCost.Composite(costs)

    /**
     * Forage: exile three cards from your graveyard or sacrifice a Food.
     */
    fun Forage(): AbilityCost = AbilityCost.Forage

    /**
     * Blight N: put N -1/-1 counters on a creature you control.
     * Used as part of an activated ability cost (e.g., "{T}, Blight 1: ...").
     */
    fun Blight(amount: Int): AbilityCost = AbilityCost.Blight(amount)

    /**
     * Craft (CR 702.167a) — the "Exile this permanent, Exile [filter] from among permanents
     * you control and/or [filter] cards from your graveyard" portion of the Craft activated
     * ability. Combine with [Mana] inside [Composite] to express the full cost shape:
     *
     * ```kotlin
     * Costs.Composite(Costs.Mana("{4}{R}"), Costs.Craft(GameObjectFilter.Any.withSubtype(Subtype.DINOSAUR)))
     * ```
     */
    fun Craft(filter: GameObjectFilter, minCount: Int = 1, maxCount: Int? = null): AbilityCost =
        AbilityCost.Craft(filter, minCount, maxCount)

    // =========================================================================
    // Additional Costs (paid while casting a spell) — wraps AdditionalCost
    // =========================================================================

    /**
     * Facade for [AdditionalCost] — extra costs declared on a spell and paid as it is cast
     * (sacrifice, discard, pay life, behold, blight, …). Prefer these factories over raw
     * `AdditionalCost.*` construction so the underlying type can evolve behind the facade.
     */
    object additional {

        /** Sacrifice [count] permanents matching [filter] (Natural Order). */
        fun SacrificePermanent(filter: GameObjectFilter = GameObjectFilter.Any, count: Int = 1): AdditionalCost =
            AdditionalCost.Atom(CostAtom.Sacrifice(filter, count))

        /** Count all matching permanents, including those a restriction prevents sacrificing. */
        fun SacrificeHalfRoundedUp(filter: GameObjectFilter): AdditionalCost =
            AdditionalCost.Atom(CostAtom.Sacrifice(filter, halfRoundedUp = true))

        /**
         * Sacrifice **every** permanent you control matching [filter] (Soulblast). Nothing is
         * chosen and controlling none pays it for free; the sacrificed permanents' last-known
         * snapshots feed `DynamicAmounts.totalPowerSacrificedThisWay()`.
         */
        fun SacrificeAll(filter: GameObjectFilter = GameObjectFilter.Creature): AdditionalCost =
            AdditionalCost.Atom(CostAtom.SacrificeAll(filter))

        /**
         * Sacrifice a variable number (at least [minCount]) of permanents matching [filter] — the
         * spell-cost twin of [Costs.SacrificePermanents]. The default floor of 0 is "you may
         * sacrifice any number of Spirits" (Devouring Greed): choosing none is a legal payment.
         * The sacrificed permanents' last-known snapshots feed
         * `DynamicAmounts.permanentsSacrificedThisWay()` ("for each Spirit sacrificed this way")
         * and `DynamicAmounts.totalPowerSacrificedThisWay()`.
         */
        fun SacrificePermanents(
            filter: GameObjectFilter = GameObjectFilter.Creature,
            minCount: Int = 0
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.VariablePermanents(
                filter = filter,
                minCount = minCount,
                excludeSelf = false,
                action = PermanentCostAction.SACRIFICE,
                xMeasure = VariableCostMeasure.COUNT
            )
        )

        /**
         * Sacrifice **X** permanents matching [filter], where X is announced with the spell — "as
         * an additional cost to cast this spell, sacrifice X creatures" (Eliminate the
         * Competition). There is no `{X}` in the mana cost: the cost defines X (CR 601.2b), so the
         * caster announces it before choosing targets ("Destroy X target creatures" is
         * `targets(…, exactly = DynamicAmounts.xValue())`) and then sacrifices exactly that many.
         * X may be 0. The spell reads X as `DynamicAmounts.xValue()`.
         *
         * Not [SacrificePermanents]: "you may sacrifice any number of …" (Devouring Greed) announces
         * nothing, so its count can't size targets.
         */
        fun SacrificeX(filter: GameObjectFilter = GameObjectFilter.Creature): AdditionalCost = AdditionalCost.Atom(
            CostAtom.VariablePermanents(
                filter = filter,
                minCount = 0,
                excludeSelf = false,
                action = PermanentCostAction.SACRIFICE,
                xMeasure = VariableCostMeasure.COUNT,
                exactly = DynamicAmount.XValue
            )
        )

        /**
         * Tap a variable number (at least [minCount]) of untapped permanents matching [filter] you
         * control — the tapping twin of [SacrificePermanents]. The default floor of 0 is "tap any
         * number of untapped creatures you control" (Burn at the Stake): tapping none is a legal
         * payment. The tapped permanents are recorded on the spell, so
         * `DynamicAmounts.permanentsTappedAsCost()` counts them ("for each creature tapped this
         * way") and `EffectTarget.TappedAsCost(i)` / `CardSource.TappedAsCost` name them.
         *
         * Tapping this way is a cost, not the `{T}` symbol, so summoning sickness (CR 302.6)
         * doesn't apply; only untapped permanents may be chosen (CR 701.26a).
         */
        fun TapPermanentsVariable(
            filter: GameObjectFilter = GameObjectFilter.Creature,
            minCount: Int = 0
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.VariablePermanents(
                filter = filter,
                minCount = minCount,
                excludeSelf = false,
                action = PermanentCostAction.TAP,
                xMeasure = VariableCostMeasure.COUNT
            )
        )

        /**
         * Tap any number of permanents matching [filter] you control whose **total projected
         * power** is [totalPower] or more — the "tap creatures for total power N" selection crew
         * and saddle already use, re-exposed as a spell's additional cost (Teamwork N,
         * CR 702.194a). The count is free; the power floor is the constraint.
         *
         * Tapping this way is a cost, not the `{T}` symbol, so summoning sickness (CR 302.6)
         * doesn't apply; only untapped permanents may be chosen (CR 701.26a).
         */
        fun TapForTotalPower(
            totalPower: Int,
            filter: GameObjectFilter = GameObjectFilter.Creature
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.VariablePermanents(
                filter = filter,
                minCount = 0,
                excludeSelf = false,
                action = PermanentCostAction.TAP,
                xMeasure = VariableCostMeasure.TOTAL_POWER,
                minMeasure = totalPower
            )
        )

        /**
         * Return [count] permanents matching [filter] you control to their owner's hand
         * (Fear of Isolation — "As an additional cost to cast this spell, return a permanent
         * you control to its owner's hand").
         */
        fun ReturnToHand(
            filter: GameObjectFilter = GameObjectFilter.Any,
            count: Int = 1,
            youControl: Boolean = true
        ): AdditionalCost = AdditionalCost.Atom(CostAtom.ReturnToHand(filter, count, youControl))

        /** Return exactly the announced X permanents of this kind as a casting cost. */
        fun ReturnXToHand(filter: GameObjectFilter): AdditionalCost = AdditionalCost.Atom(
            CostAtom.ReturnToHand(filter, count = 0, exactly = DynamicAmount.XValue)
        )

        /** Discard [count] cards matching [filter] (Force of Will). */
        fun DiscardCards(
            count: Int = 1,
            filter: GameObjectFilter = GameObjectFilter.Any,
            random: Boolean = false
        ): AdditionalCost = AdditionalCost.Atom(CostAtom.Discard(count, filter, random = random))

        /** Discard the entire remaining hand as a casting cost (Kaervek's Spite). */
        val DiscardHand: AdditionalCost = AdditionalCost.Atom(CostAtom.DiscardHand)

        /** Pay [amount] life. */
        fun PayLife(amount: Int): AdditionalCost = AdditionalCost.Atom(CostAtom.PayLife(amount))

        /**
         * Have an opponent of your choice gain [amount] life (Invigorate), or with [eachOtherPlayer]
         * every other player (Reverent Silence) — the non-mana half of a [SelfAlternativeCost].
         */
        fun OthersGainLife(amount: Int, eachOtherPlayer: Boolean = false): AdditionalCost =
            AdditionalCost.OthersGainLife(amount, eachOtherPlayer)

        /** Pay [amountPerTarget] life for each target chosen by this spell (Phyrexian Purge). */
        fun PayLifePerTarget(amountPerTarget: Int): AdditionalCost =
            AdditionalCost.PayLifePerTarget(amountPerTarget)

        /**
         * Pay life equal to the cast spell's mana value — the substitute cost for "pay life equal
         * to its mana value rather than pay its mana cost" (Valgavoth, Terror Eater). Pair with a
         * play-from-exile grant whose mana cost is waived (`withoutPayingManaCost = true`).
         */
        val PayLifeEqualToManaValueOfSpell: AdditionalCost = AdditionalCost.PayLifeEqualToManaValueOfSpell

        /** Exile [count] cards matching [filter] from [fromZone]. */
        fun ExileCards(
            count: Int = 1,
            filter: GameObjectFilter = GameObjectFilter.Any,
            fromZone: CostZone = CostZone.GRAVEYARD,
            topOnly: Boolean = false,
            linkToSource: Boolean = false,
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.ExileFrom(fromZone.toZone(), filter, count, topOnly = topOnly, linkToSource = linkToSource)
        )

        /**
         * "As an additional cost to cast this spell, put a card an opponent owns from exile into
         * that player's graveyard" — the processor spell cost (Processor Assault). The
         * additional-cost twin of [Costs.PutFromExileIntoGraveyard].
         */
        fun PutFromExileIntoGraveyard(
            count: Int = 1,
            filter: GameObjectFilter = GameObjectFilter.Any.ownedByOpponent(),
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.ExileFrom(Zone.EXILE, filter, count, anyPlayersZone = true, destination = Zone.GRAVEYARD)
        )

        /**
         * "Exile [count] **other** cards matching [filter] from your graveyard" — the non-mana half
         * of an escape cost (CR 702.138, `KeywordAbility.escape`). The card being cast is never
         * part of the pool.
         */
        fun ExileOtherCards(
            count: Int,
            filter: GameObjectFilter = GameObjectFilter.Any,
        ): AdditionalCost = AdditionalCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD, filter, count, excludeSelf = true))

        /**
         * "Exile any number of **other** cards from your graveyard with [minTypes] or more card types
         * among them" — Nethergoyf's escape cost (`KeywordAbility.escape("{2}{B}",
         * Costs.additional.ExileOtherCardsWithCardTypes(4))`). A [CostAtom.ExileFromGraveyardForTotal]
         * under the union measure [CardMeasure.DistinctCardTypes]: the count is free, the card types
         * the chosen cards show between them are the constraint, and the cast isn't offered when the
         * rest of the graveyard can't show that many.
         */
        fun ExileOtherCardsWithCardTypes(
            minTypes: Int,
            filter: GameObjectFilter = GameObjectFilter.Any,
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.ExileFromGraveyardForTotal(
                filter = filter,
                measure = CardMeasure.DistinctCardTypes,
                minTotal = minTypes,
                excludeSelf = true,
            )
        )

        /**
         * Exile X (at least [minCount]) cards matching [filter] from [fromZone] (Chill Haunting). The number
         * exiled is the spell's X (CR 107.3a) — Summons of Saruman's flashback cost.
         */
        fun ExileVariableCards(
            minCount: Int = 1,
            filter: GameObjectFilter = GameObjectFilter.Any,
            fromZone: CostZone = CostZone.GRAVEYARD
        ): AdditionalCost = AdditionalCost.VariableCards(CardCostAction.EXILE, minCount, filter, fromZone)

        /**
         * Discard X (at least [minCount]) cards matching [filter] — "as an additional cost to cast this
         * spell, discard X cards" (Channeled Force). X may be 0 by default; the number discarded is the
         * spell's X, read with `DynamicAmount.XValue`. With [random], "discard X cards at random"
         * (Devastating Dreams): the caster announces X and the engine picks the cards.
         */
        fun DiscardVariableCards(
            minCount: Int = 0,
            filter: GameObjectFilter = GameObjectFilter.Any,
            random: Boolean = false,
        ): AdditionalCost =
            AdditionalCost.VariableCards(CardCostAction.DISCARD, minCount, filter, CostZone.HAND, random)

        /**
         * "You may sacrifice any number of [filter]. This spell costs {[reductionPerUnit]} less to cast
         * for each … sacrificed this way" (Torgaar, Famine Incarnate).
         */
        fun SacrificeAnyNumberForCostReduction(
            filter: GameObjectFilter,
            reductionPerUnit: Int
        ): AdditionalCost = AdditionalCost.AnyNumberForCostReduction(PermanentCostAction.SACRIFICE, filter, reductionPerUnit)

        /**
         * "You may tap any number of untapped [filter] you control. This spell costs {[reductionPerUnit]}
         * less to cast for each … tapped this way" (Explosive Singularity).
         */
        fun TapAnyNumberForCostReduction(
            filter: GameObjectFilter,
            reductionPerUnit: Int
        ): AdditionalCost = AdditionalCost.AnyNumberForCostReduction(PermanentCostAction.TAP, filter, reductionPerUnit)

        /**
         * "You may exile any number of [filter] cards from your hand. This spell costs
         * {[reductionPerUnit]} less to cast for each card exiled this way" (the NEO March cycle).
         */
        fun ExileAnyNumberFromHandForCostReduction(
            filter: GameObjectFilter,
            reductionPerUnit: Int
        ): AdditionalCost =
            AdditionalCost.AnyNumberForCostReduction(PermanentCostAction.EXILE, filter, reductionPerUnit, CostZone.HAND)

        /**
         * "You may exile any number of [filter] cards from your graveyard. This spell costs
         * {[reductionPerUnit]} less to cast for each card exiled this way" (Gorex, the Tombshell). The
         * exiled cards are linked to the permanent the spell becomes — read them back with
         * `CardSource.FromLinkedExile()`.
         */
        fun ExileAnyNumberFromGraveyardForCostReduction(
            filter: GameObjectFilter,
            reductionPerUnit: Int
        ): AdditionalCost =
            AdditionalCost.AnyNumberForCostReduction(PermanentCostAction.EXILE, filter, reductionPerUnit, CostZone.GRAVEYARD)

        /** Forage (exile three cards from your graveyard or sacrifice a Food). */
        val Forage: AdditionalCost = AdditionalCost.Forage

        /**
         * Collect evidence [amount] (CR 701.59a) — exile any number of cards from your graveyard
         * with total mana value [amount] or greater, as an additional cost to cast.
         *
         * This is the **mandatory** shape (Urgent Necropsy's "collect evidence X"). For the far more
         * common *optional linked* shape — "you may collect evidence N", read back by
         * `Conditions.WasEvidenceCollected` — use the `collectEvidence()` DSL helper on
         * [CardBuilder], which wraps this on the optional-additional-cost rail.
         */
        fun CollectEvidence(amount: Int): AdditionalCost =
            AdditionalCost.Atom(CostAtom.CollectEvidence(amount))

        /**
         * "Collect evidence X, where X is the total mana value of the permanents this spell
         * targets" — Urgent Necropsy, the one printed collect-evidence cost whose threshold is
         * derived rather than literal.
         *
         * X is determined once the targets are announced and before the cost is paid (CR 601.2c →
         * 601.2f → 601.2h), and the ruling that follows from CR 701.59b is that a caster who
         * cannot exile that much **can't choose to collect evidence at all** — so a target set the
         * graveyard can't pay for is an illegal cast (CR 601.2e), not a discounted one. The client
         * therefore runs its evidence picker *after* targeting for this cost, priced on what was
         * actually chosen.
         */
        val CollectEvidenceForTargetsTotalManaValue: AdditionalCost =
            AdditionalCost.Atom(CostAtom.CollectEvidence(CostAtom.CollectEvidence.TARGET_SUM))

        /**
         * Cost-vs-cost — the caster pays exactly one of [options] ("discard a card **or** sacrifice a
         * permanent"; Souls of the Lost). For options that are each independently payable non-mana
         * costs; use the `*OrPay` family instead when one branch pays extra *mana*. A pay-life option
         * ("… or pay 4 life"; Dusk Mangler) requires [choiceSlot]. See [AdditionalCost.Choice].
         */
        fun Choice(
            vararg options: AdditionalCost,
            choiceSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null,
        ): AdditionalCost = AdditionalCost.Choice(options.toList(), choiceSlot)

        /** Blight X — put X -1/-1 counters on a creature you control (X declared at cast time, min [minCount]). */
        fun BlightVariable(minCount: Int = 0): AdditionalCost = AdditionalCost.BlightVariable(minCount)

        /**
         * Pay X life — the caster declares X at cast time and pays X life (X declared at cast time,
         * min [minCount]). X is surfaced to the spell's effects via the resolution context's X value
         * (read by `DynamicAmount.XValue` / `manaValueAtMostX()`). A card with an `{X}` in its mana cost
         * announces one X and pays it in both mana and life.
         */
        fun PayXLife(minCount: Int = 0): AdditionalCost = AdditionalCost.PayXLife(minCount)

        /** Blight [blightAmount] or pay [alternativeManaCost] instead. */
        fun BlightOrPay(blightAmount: Int, alternativeManaCost: String): AdditionalCost =
            AdditionalCost.BlightOrPay(blightAmount, alternativeManaCost)

        /** Behold [count] cards matching [filter], recording them under [storeAs]. */
        fun Behold(
            filter: GameObjectFilter = GameObjectFilter.Any,
            count: Int = 1,
            storeAs: String = "beheld"
        ): AdditionalCost = AdditionalCost.Behold(filter, count, storeAs)

        /**
         * Pay [cost] or pay [alternativeManaCost] instead — the general "do X or pay {N}" shape
         * ([AdditionalCost.OrPay]). [cost] must be a selection-carrying cost: a [Behold], or an
         * atom cost over sacrifice / discard / exile-from-a-zone / tap / return-to-hand /
         * reveal-from-hand. The named shapes below are the printed wordings, and a new one is a
         * one-line facade over this.
         */
        fun OrPay(cost: AdditionalCost, alternativeManaCost: String): AdditionalCost =
            AdditionalCost.OrPay(cost, alternativeManaCost)

        /** Reveal every card remaining in the caster's hand, including an empty hand. */
        val RevealHand: AdditionalCost = AdditionalCost.Atom(CostAtom.RevealFromHand(count = 0, entireHand = true))

        /**
         * Reveal [count] cards matching [filter] from your hand. The cards stay in hand
         * (CR 701.20b) — paying publishes them and nothing else.
         *
         * Narrower than [Behold] on purpose: CR 701.4a defines behold as "reveal a [quality] card
         * from your hand **or** choose a [quality] permanent you control", so a behold cost is also
         * payable off the battlefield and this one never is.
         */
        fun RevealFromHand(
            filter: GameObjectFilter = GameObjectFilter.Any,
            count: Int = 1,
        ): AdditionalCost = AdditionalCost.Atom(CostAtom.RevealFromHand(filter, count))

        /**
         * Reveal a [filter] card from your hand, or pay [alternativeManaCost] instead — Lorwyn's
         * tribal "reveal an Elf card from your hand or pay {3}" (Wren's Run Vanquisher, Silvergill
         * Adept, Goldmeadow Stalwart, Squeaking Pie Sneak, Flamekin Bladewhirl).
         *
         * Not [BeholdOrPay]: behold's candidate pool spans the battlefield too (CR 701.4a), which
         * would wrongly let a permanent pay a hand-only reveal.
         */
        fun RevealFromHandOrPay(
            filter: GameObjectFilter = GameObjectFilter.Any,
            alternativeManaCost: String,
            count: Int = 1,
        ): AdditionalCost = OrPay(RevealFromHand(filter, count), alternativeManaCost)

        /** Behold a [filter] card or pay [alternativeManaCost] instead (Lys Alana Dignitary). */
        fun BeholdOrPay(
            filter: GameObjectFilter = GameObjectFilter.Any,
            alternativeManaCost: String,
            storeAs: String = "beheld"
        ): AdditionalCost = OrPay(
            AdditionalCost.Behold(filter, count = 1, storeAs = storeAs),
            alternativeManaCost
        )

        /**
         * Exile [exileCount] cards matching [filter] from your graveyard, or pay
         * [alternativeManaCost] instead (Soaring Stoneglider).
         */
        fun ExileFromGraveyardOrPay(
            exileCount: Int,
            alternativeManaCost: String,
            filter: GameObjectFilter = GameObjectFilter.Any,
        ): AdditionalCost = OrPay(
            AdditionalCost.Atom(CostAtom.ExileFrom(Zone.GRAVEYARD, filter, exileCount)),
            alternativeManaCost
        )

        /**
         * Sacrifice [count] permanent(s) matching [filter] you control, or pay
         * [alternativeManaCost] instead (Louisoix's Sacrifice).
         */
        fun SacrificeOrPay(
            filter: GameObjectFilter = GameObjectFilter.Any,
            alternativeManaCost: String,
            count: Int = 1,
        ): AdditionalCost = OrPay(
            AdditionalCost.Atom(CostAtom.Sacrifice(filter, count)),
            alternativeManaCost
        )

        /**
         * Discard [count] card(s) matching [filter] from your hand, or pay
         * [alternativeManaCost] instead (Pumpkin Bombardment — "discard a card or pay {2}").
         */
        fun DiscardOrPay(
            alternativeManaCost: String,
            filter: GameObjectFilter = GameObjectFilter.Any,
            count: Int = 1,
        ): AdditionalCost = OrPay(
            AdditionalCost.Atom(CostAtom.Discard(count, filter)),
            alternativeManaCost
        )

        /** "Behold a [filter] and exile it" — [Behold] + [ExileFromStorage] composed. */
        fun BeholdAndExile(
            filter: GameObjectFilter,
            count: Int = 1,
            storeAs: String = "beheld"
        ): AdditionalCost = AdditionalCost.BeholdAndExile(filter, count, storeAs)

        /** Exile cards from pipeline storage key [from], optionally linking them to the source. */
        fun ExileFromStorage(from: String, linkToSource: Boolean = false): AdditionalCost =
            AdditionalCost.ExileFromStorage(from, linkToSource)

        /** Group multiple additional costs into one logical cost (steps run in order). */
        fun Composite(steps: List<AdditionalCost>): AdditionalCost = AdditionalCost.Composite(steps)

        /** Pay counters from the player paying this cost. */
        fun PayPlayerCounters(counterType: CounterType, amount: Int = 1): AdditionalCost =
            PayPlayerCounters(counterType, DynamicAmount.Fixed(amount))

        fun PayPlayerCounters(counterType: CounterType, amount: DynamicAmount): AdditionalCost =
            AdditionalCost.Atom(CostAtom.PayPlayerCounters(counterType, amount))

        /**
         * Remove [count] counters of the specified [counterType] (or any type when null)
         * from among permanents matching [filter] you control, as an additional cost to
         * cast a spell.
         */
        fun RemoveCounters(
            count: Int = 1,
            counterType: CounterType? = null,
            filter: GameObjectFilter = GameObjectFilter.Permanent
        ): AdditionalCost = AdditionalCost.Atom(CostAtom.RemoveCounters(counterType, DynamicAmount.Fixed(count), filter))

        /**
         * "Remove X [counterType] counters from among [filter]s you control" as an additional cost
         * to cast a spell (Light Up the Night's flashback). The caster announces X with the cast,
         * independent of any `{X}` in the mana cost, and the counters removed must total exactly X;
         * X is bounded by the matching counters on those permanents and becomes the spell's X.
         */
        fun RemoveXCounters(
            counterType: CounterType? = null,
            filter: GameObjectFilter = GameObjectFilter.Permanent,
            reductionPerCounter: Int = 0,
        ): AdditionalCost = AdditionalCost.Atom(
            CostAtom.RemoveCounters(counterType, DynamicAmount.XValue, filter, reductionPerCounter = reductionPerCounter)
        )

        /**
         * Put [count] [counterType] counters on a [filter] permanent you control — "As an additional
         * cost to cast this spell, put a -1/-1 counter on a creature you control" (Lethal Sting).
         * The caster picks the permanent; one that can't take the counters can't pay. Not blight:
         * [com.wingedsheep.sdk.scripting.conditions.BlightWasPaid] stays false.
         */
        fun PutCountersOnPermanent(
            counterType: CounterType,
            count: Int = 1,
            filter: GameObjectFilter = GameObjectFilter.Creature,
        ): AdditionalCost = AdditionalCost.Atom(CostAtom.PutCountersOnPermanent(counterType, count, filter))

        /** Tap [count] untapped permanents matching [filter] you control. */
        fun TapPermanents(count: Int = 1, filter: GameObjectFilter = GameObjectFilter.Creature): AdditionalCost =
            AdditionalCost.Atom(CostAtom.TapPermanents(count, filter))

        /** Choose one entity across [zoneFilters] without moving it, recording it under [storeAs] (Close Encounter). */
        fun ChooseEntity(
            zoneFilters: Map<Zone, GameObjectFilter> = mapOf(Zone.BATTLEFIELD to GameObjectFilter.Any),
            storeAs: String = "chosen",
            captureSnapshot: Boolean = false,
            descriptionOverride: String? = null
        ): AdditionalCost = AdditionalCost.ChooseEntity(zoneFilters, storeAs, captureSnapshot, descriptionOverride)
    }

    // =========================================================================
    // Payable Costs ("unless you …", morph, choice) — wraps PayCost
    // =========================================================================

    /**
     * Facade for [PayCost] — a payable cost used by morph face-up costs, "unless you …"
     * mechanics, and player-choice costs. Prefer these factories over raw `PayCost.*`.
     */
    object pay {

        /**
         * Any shared payable thing, lifted into this context — the generic wrapper the other two
         * cost contexts already publish (`AbilityCost.Atom`, `AdditionalCost.Atom`). Reach for a
         * named factory below where one exists; this is what a caller holding a [CostAtom] it did
         * not construct itself needs, and what keeps [CostAtom]'s "one cost language" reachable
         * from "unless you …" without a factory per atom.
         */
        fun Atom(atom: CostAtom): PayCost = PayCost.Atom(atom)

        /** Pay a mana cost. */
        fun Mana(cost: ManaCost): PayCost = PayCost.Atom(CostAtom.Mana(cost))

        /** Pay a mana cost parsed from a string (e.g. "{2}{U}"). */
        fun Mana(cost: String): PayCost = PayCost.Atom(CostAtom.Mana(ManaCost.parse(cost)))

        /** Pay the source permanent's own mana cost (Essence Leak). */
        val OwnManaCost: PayCost = PayCost.OwnManaCost

        /** Discard [count] cards matching [filter] (optionally [random]). */
        fun Discard(
            filter: GameObjectFilter = GameObjectFilter.Any,
            count: Int = 1,
            random: Boolean = false
        ): PayCost = PayCost.Atom(CostAtom.Discard(count, filter, random))

        /** Discard your entire hand — "unless its controller discards their hand" (Perplex). */
        val DiscardHand: PayCost = PayCost.Atom(CostAtom.DiscardHand)

        /**
         * Sacrifice [count] permanents matching [filter]. The source is a legal choice when it
         * matches — "sacrifice it unless you sacrifice an artifact" on an artifact creature lets
         * you name the creature itself. Use [SacrificeAnother] for a printed "another".
         */
        fun Sacrifice(filter: GameObjectFilter = GameObjectFilter.Any, count: Int = 1): PayCost =
            PayCost.Atom(CostAtom.Sacrifice(filter, count))

        /** Sacrifice [count] permanents matching [filter] **other than the source** ("another"). */
        fun SacrificeAnother(filter: GameObjectFilter = GameObjectFilter.Any, count: Int = 1): PayCost =
            PayCost.Atom(CostAtom.Sacrifice(filter, count, excludeSelf = true))

        /** Pay [amount] life. */
        fun PayLife(amount: Int): PayCost = PayCost.Atom(CostAtom.PayLife(amount))

        /**
         * Pay life equal to a value computed when the cost is offered — "unless they pay life equal
         * to its mana value" (Wand of Ith). PayOrSuffer only; see [PayCost.DynamicLife].
         */
        fun PayDynamicLife(amount: DynamicAmount): PayCost = PayCost.DynamicLife(amount)

        /**
         * Put [count] counters of [counterType] on a permanent matching [filter] the payer
         * controls — Tourach's Chant's "unless they put a -1/-1 counter on a creature they
         * control". Unpayable when they control no matching permanent.
         */
        fun PutCountersOnPermanent(
            counterType: CounterType,
            count: Int = 1,
            filter: GameObjectFilter = GameObjectFilter.Permanent
        ): PayCost = PayCost.Atom(CostAtom.PutCountersOnPermanent(counterType, count, filter))

        /** Exile [count] cards matching [filter] from [zone]. */
        fun Exile(
            filter: GameObjectFilter = GameObjectFilter.Any,
            zone: Zone = Zone.HAND,
            count: Int = 1
        ): PayCost = PayCost.Atom(CostAtom.ExileFrom(zone, filter, count))

        /** Reveal [count] cards matching [filter] from hand. */
        fun RevealCard(filter: GameObjectFilter = GameObjectFilter.Any, count: Int = 1): PayCost =
            PayCost.Atom(CostAtom.RevealFromHand(filter, count))

        /** Choose one of [options] to pay. */
        fun Choice(options: List<PayCost>): PayCost = PayCost.Choice(options)

        /**
         * Return [count] permanents matching [filter] to their owner's hand.
         *
         * [youControl] scopes the pool to the payer's own permanents. Drake Familiar passes false:
         * its ruling is explicit that any enchantment on the battlefield qualifies, an opponent's
         * included, and that an untargetable one does too because the ability doesn't target.
         */
        fun ReturnToHand(
            filter: GameObjectFilter = GameObjectFilter.Any,
            count: Int = 1,
            youControl: Boolean = true
        ): PayCost = PayCost.Atom(CostAtom.ReturnToHand(filter, count, youControl))

        /**
         * Tap [count] untapped permanents matching [filter] you control. The source is a legal
         * choice when it matches and is untapped — Public Thoroughfare's and Command Bridge's
         * rulings both allow tapping the land itself. Use [TapAnother] for a printed "another".
         */
        fun Tap(filter: GameObjectFilter = GameObjectFilter.Any, count: Int = 1): PayCost =
            PayCost.Atom(CostAtom.TapPermanents(count, filter))

        /** Tap [count] untapped permanents matching [filter] **other than the source** ("another"). */
        fun TapAnother(filter: GameObjectFilter = GameObjectFilter.Any, count: Int = 1): PayCost =
            PayCost.Atom(CostAtom.TapPermanents(count, filter, excludeSelf = true))

        /** A fixed counter payment from the player being asked to pay. */
        fun PayPlayerCounters(counterType: CounterType, amount: Int = 1): PayCost =
            PayCost.Atom(CostAtom.PayPlayerCounters(counterType, DynamicAmount.Fixed(amount)))

        /**
         * Remove [count] counters of the specified [counterType] (or any type when null)
         * from among permanents matching [filter] you control.
         */
        fun RemoveCounters(
            count: Int = 1,
            counterType: CounterType? = null,
            filter: GameObjectFilter = GameObjectFilter.Permanent
        ): PayCost = PayCost.Atom(CostAtom.RemoveCounters(counterType, DynamicAmount.Fixed(count), filter))
    }
}
