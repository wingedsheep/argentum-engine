package com.wingedsheep.sdk.scripting.costs

import com.wingedsheep.sdk.scripting.values.ContextPropertyKey
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.util.quantify
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One shared vocabulary of *atomic* payable things — the things you can be asked to pay
 * regardless of which cost *context* asks for them.
 *
 * MTG has three parallel cost contexts: an activated-ability cost ([com.wingedsheep.sdk.scripting.AbilityCost]),
 * an additional cost paid while casting a spell ([com.wingedsheep.sdk.scripting.AdditionalCost]), and a
 * "payable cost" used by morph / "unless you …" / player-choice mechanics
 * ([PayCost]). Before [CostAtom] existed, each context redefined the *same* payable things — "sacrifice
 * a creature", "discard a card", "pay N life", "exile from a zone", … — so a new payable thing had to be
 * implemented once per context and could land in one but not the others. This is the **§3.2 "one cost
 * language"** vocabulary: each payable concept is declared *once*, here, and each context carries it via
 * its own `Atom` wrapper.
 *
 * **What lives here:** payable things whose meaning is identical across contexts — the *what* is paid,
 * not the *when* or *why*. Most counts are plain [Int]s because most shared costs have a fixed count.
 *
 * **The line is context-dependence, not variability.** A cost belongs on a wrapper when its *meaning*
 * changes with the context that asks for it — Echo's timing, kicker's linkage, Forage's mode choice
 * wired into cast-time action enumeration. Being *variable* is not by itself disqualifying: an atom
 * whose count is a player choice is still the same payable thing everywhere, and [VariablePermanents]
 * ("exile/sacrifice one or more … with total mana value X") and [CollectEvidence] (CR 701.59 — "exile
 * any number of cards from your graveyard with total mana value N or greater") both live here for that
 * reason. What stays off them is the context-specific *rider*: [CollectEvidence] carries the payment
 * but not the "if evidence was collected" linkage, which belongs to the optional-additional-cost
 * wrapper. Costs that are variable *and* context-bound — pay X life, blight X, kicker linkage — remain
 * subtypes on the wrapper that owns that behavior.
 *
 * Each atom's [description] is a canonical, lower-case-leading phrase ("sacrifice a Goblin"); the wrapper
 * adapts casing for its context (mid-sentence "unless you sacrifice a Goblin" vs. leading "Sacrifice a
 * Goblin").
 */
@Serializable
sealed interface CostAtom : TextReplaceable<CostAtom> {
    /** Canonical, lower-case-leading human phrase for this atom (e.g. "sacrifice a Goblin"). */
    val description: String

    /**
     * Number of distinct entities the payer must select for this atom, or 0 for atoms that take no
     * selection (mana, life, random discard). Used by every context to drive selection prompts and
     * affordability checks against the same number.
     */
    val selectionCount: Int
        get() = 0

    /** Pay a mana cost. */
    @SerialName("AtomMana")
    @Serializable
    data class Mana(val cost: ManaCost) : CostAtom {
        override val description: String get() = cost.toString()
    }

    /**
     * Pay [amount] life (CR 119.4 — payable only while life total ≥ amount; CR 119.4b — paying
     * 0 life is always allowed).
     *
     * [amount] is a [DynamicAmount] so a printed cost can be priced from game state as it is
     * paid — War Room's "pay life equal to the number of colors in your commanders' color
     * identity" is `PayLife(DynamicAmount.CommanderColorIdentityCount())`. Every
     * pricing site goes through the engine's `CostAtomAmounts.evaluate` with the payer, so the
     * legal-action enumerator and the activation validator see the same number. The whitelist in
     * `init` admits only amounts that price from game state alone (no X, no targets): a
     * nonnegative [DynamicAmount.Fixed], or a [DynamicAmount.CommanderColorIdentityCount] or a
     * `DynamicAmounts.count` for `Player.You` (a cost is priced for its payer alone) — Hand of
     * Vecna's "Equip—Pay 1 life for each card in your hand" is
     * `PayLife(DynamicAmounts.cardsInYourHand())`. A fraction of your life total ("pay half your
     * life, rounded up") is a [DynamicAmount.Divide] of [DynamicAmount.LifeTotal] by a positive
     * [DynamicAmount.Fixed], rounded either way. A price per counter on the source
     * is a positive multiple of `DynamicAmounts.countersOnSelf(type)`.
     */
    @SerialName("AtomPayLife")
    @Serializable
    data class PayLife(val amount: DynamicAmount) : CostAtom {
        constructor(amount: Int) : this(DynamicAmount.Fixed(amount))

        init {
            require(amount is DynamicAmount.Fixed && amount.amount >= 0 ||
                amount is DynamicAmount.CommanderColorIdentityCount && amount.player == Player.You ||
                amount is DynamicAmount.Aggregate && amount.aggregation == Aggregation.COUNT && amount.player == Player.You ||
                lifeFraction(amount) != null || sourceCounterPrice(amount) != null) {
                "Life costs require a nonnegative fixed amount, your commanders' color-identity count, " +
                    "a count of your own objects, a fraction of your life total, or a price per counter on the source"
            }
        }

        /** The amount when it is a printed constant, else null — for callers that only price fixed costs. */
        val fixedAmount: Int? get() = (amount as? DynamicAmount.Fixed)?.amount

        override val description: String get() = when (amount) {
            is DynamicAmount.Fixed -> "pay ${amount.amount} life"
            // "the number of cards in your hand" -> "pay 1 life for each card in your hand"
            is DynamicAmount.Aggregate -> "pay 1 life for each " + amount.description.removePrefix("the number of ")
                .replaceFirst(DynamicAmount.pluralize(amount.filter.description), amount.filter.description.ifEmpty { "card" })
            is DynamicAmount.Divide -> {
                val divisor = lifeFraction(amount)
                val share = if (divisor == 2) "half your life" else "your life divided by $divisor"
                "pay $share, rounded ${if (amount.roundUp) "up" else "down"}"
            }
            else -> sourceCounterPrice(amount)?.let { (n, counter) ->
                val type = counter.counterType?.let { "${it.printed} " }.orEmpty()
                "pay $n life for each ${type}counter on this permanent"
            } ?: "pay life equal to ${amount.description}"
        }

        companion object {
            /** The divisor of a price that is a fraction of the payer's own life total, else null. */
            fun lifeFraction(amount: DynamicAmount): Int? {
                if (amount !is DynamicAmount.Divide || amount.numerator != DynamicAmount.LifeTotal(Player.You)) return null
                return (amount.denominator as? DynamicAmount.Fixed)?.amount?.takeIf { it > 0 }
            }

            /** A price per counter on the source. Targets and resolution-only amounts cannot be priced. */
            fun sourceCounterPrice(amount: DynamicAmount): Pair<Int, EntityNumericProperty.CounterCount>? {
                val factor = (amount as? DynamicAmount.Multiply)?.multiplier ?: 1
                val value = (amount as? DynamicAmount.Multiply)?.amount ?: amount
                if (factor <= 0 || value !is DynamicAmount.EntityProperty || value.entity != EffectTarget.Self) return null
                return factor to (value.numericProperty as? EntityNumericProperty.CounterCount ?: return null)
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this
            else copy(amount = newAmount)
        }
    }

    /**
     * Mill [count] cards — put that many cards from the top of your library into your graveyard
     * (CR 701.17a).
     *
     * Takes no selection: the cards milled are the top [count], not a player choice. Per CR 701.17b
     * a player *can't pay a cost that includes milling more cards than their library holds*, so
     * affordability is a plain library-size check — unlike the mill *effect*, which mills as many as
     * possible. A mill `ModifyKeywordActionAmount` replacement (Bruvac) still applies to the announced number when
     * the cost is actually paid, and the resulting library→graveyard zone changes fire mill triggers
     * exactly as an effect's mill does.
     */
    @SerialName("AtomMill")
    @Serializable
    data class Mill(val count: Int = 1) : CostAtom {
        override val description: String get() =
            if (count == 1) "mill a card" else "mill $count cards"
    }

    /**
     * Exile the top [count] cards of your library — Arc-Slogger's "{R}, Exile the top ten cards of
     * your library".
     *
     * The exile twin of [Mill], and takes no selection for the same reason: the cards are the top
     * of the library, not a player choice. Affordability is a plain library-size check (CR 118.3 —
     * a player can't pay a cost without the resources to pay it fully), so a nine-card library
     * can't pay a ten-card exile at all rather than exiling as many as possible. That is the split
     * from the exile *effect*, which takes what it finds.
     *
     * Distinct from [ExileFrom], which is a *chosen-cards* cost ("exile two cards from your
     * graveyard") and so means "choose N" rather than "the top N". The resulting library→exile zone
     * changes are ordinary ones, and no mill replacement applies: exiling from the top is not
     * milling (CR 701.17a), so nothing enlarges the announced count.
     */
    @SerialName("AtomExileTopOfLibrary")
    @Serializable
    data class ExileTopOfLibrary(val count: Int) : CostAtom {
        override val description: String get() =
            if (count == 1) "exile the top card of your library"
            else "exile the top $count cards of your library"
    }

    /**
     * Sacrifice [count] permanents matching [filter].
     *
     * @property excludeSelf when true the cost's source permanent is excluded from the candidate
     *   pool — "sacrifice another [filter]" (an activated-ability shape; spell additional costs
     *   have no single source permanent to exclude, so they leave this false).
     * @property distinctNames when true the [count] sacrificed permanents must all have different
     *   names — "sacrifice three artifact tokens with different names" (Transmutation Font). The
     *   cost is only payable when at least [count] candidates with distinct names exist, and the
     *   payment is rejected unless the chosen permanents are pairwise distinctly named.
     */
    @SerialName("AtomSacrifice")
    @Serializable
    data class Sacrifice(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val count: Int = 1,
        val excludeSelf: Boolean = false,
        val distinctNames: Boolean = false,
        /** For spell costs only. Fixed before the caster selects payments (CR 601.2f). */
        val halfRoundedUp: Boolean = false,
    ) : CostAtom {
        override val selectionCount: Int get() = count
        override val description: String get() = buildString {
            append("sacrifice ")
            if (halfRoundedUp) append("half the ${filter.description}s you control, rounded up")
            else if (excludeSelf && count == 1) append("another ${filter.description}")
            else append(quantify(count, filter.description))
            if (distinctNames) append(" with different names")
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Sacrifice **every** permanent you control matching [filter] — "as an additional cost to cast
     * this spell, sacrifice all creatures you control" (Soulblast).
     *
     * Distinct from [Sacrifice] rather than a count on it, for the same reason [DiscardHand] is
     * distinct from [Discard]: the number is whatever the payer controls when the cost is paid, and
     * there is nothing to *select*. Controlling none pays it for free (CR 118.3), so affordability
     * is unconditionally true. The sacrificed permanents are snapshotted as they last existed on the
     * battlefield, so the spell's "the sacrificed creatures' total power" reads
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.TotalPowerSacrificedThisWay].
     */
    @SerialName("AtomSacrificeAll")
    @Serializable
    data class SacrificeAll(
        val filter: GameObjectFilter = GameObjectFilter.Creature
    ) : CostAtom {
        // Every matching permanent goes, so the payer picks nothing.
        override val selectionCount: Int get() = 0
        override val description: String get() = "sacrifice all ${filter.description}s you control"

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Put one or more permanents matching [filter] you control into another zone — a
     * *variable-count* cost: the payer chooses how many (at least [minCount]). Unlike the
     * fixed-count [Sacrifice] / [ExileFrom] atoms, the number is a player choice made as the ability
     * is activated (CR 601.2b — the value of a variable defined by a cost choice is announced at
     * activation), and the resolving ability reads it as its X value
     * ([com.wingedsheep.sdk.scripting.values.DynamicAmount.XValue]).
     *
     * Three orthogonal axes cover the printed shapes:
     *
     *  - [action] — what happens to the chosen permanents. `EXILE` for "exile one or more …"
     *    (Fabrication Foundry), `SACRIFICE` for "sacrifice one or more …" (Radiant Lotus), `TAP`
     *    for "tap any number of …" (Teamwork N, CR 702.194a). A sacrifice fires "whenever you
     *    sacrifice" triggers; an exile and a tap do not.
     *  - [xMeasure] — how the choice is measured. `TOTAL_MANA_VALUE` for "… with total mana value X"
     *    (bounds a "mana value X or less" target); `COUNT` for "… for each permanent chosen this
     *    way", where X is simply how many were chosen; `TOTAL_POWER` for "… with total power N or
     *    more" (Teamwork). The measure doubles as the ability's X when it resolves.
     *  - [minMeasure] — a *floor on the measure* rather than on the count: "with total power N or
     *    more". 0 means unbounded, in which case only [minCount] constrains the choice.
     *  - [maxCount] — a *cap on the count*. `null` (the default) leaves it open ("one or more");
     *    `minCount = maxCount = 1` is the single-permanent shape whose own measure is X: "sacrifice
     *    an artifact with mana value X" (Scrap Welder) — still a variable cost, because which
     *    artifact is chosen is what announces X (CR 601.2b) and so bounds a "mana value less than X"
     *    target, which a fixed-count [Sacrifice] atom has no X to do.
     *
     * @property filter which permanents you control may be chosen.
     * @property minCount minimum number to choose (default 1 — "one or more"). Set 0 alongside a
     *   [minMeasure] for "any number … with total power N or more", where the count itself is free.
     * @property excludeSelf when true the cost's source permanent is excluded — "exile one or more
     *   *other* [filter] you control" (Fabrication Foundry). Leave false when the source may pay for
     *   itself (Radiant Lotus is an artifact and may sacrifice itself to its own cost), and for
     *   spell additional costs, which have no source permanent on the battlefield to exclude.
     * @property action what the cost does with the chosen permanents.
     * @property xMeasure how the chosen set is measured.
     * @property minMeasure minimum total the chosen set's [xMeasure] must reach (0 = no floor).
     * @property maxCount maximum number to choose, or `null` for no cap.
     * @property exactly the whole count, fixed to an amount announced *before* the cost is paid —
     *   "as an additional cost to cast this spell, sacrifice X creatures" (Eliminate the
     *   Competition) is `exactly = DynamicAmount.XValue`. The caster announces X with the spell
     *   (CR 601.2b) — there is no `{X}` in the mana cost, the cost itself defines it — so X is known
     *   when targets are chosen (601.2c: "Destroy X target creatures" needs exactly X) and the
     *   payment at 601.2h must then choose exactly X permanents, no more and no fewer. X may be 0.
     *   Distinct from the free count of "you may sacrifice any number of …" (Devouring Greed),
     *   where nothing is announced and the number chosen is only read back as "sacrificed this
     *   way". Like a target's `exactly` it stands alone: it is the whole count, so [minCount],
     *   [maxCount] and [minMeasure] stay at their open defaults. Only [DynamicAmount.XValue] is
     *   accepted — a fixed number of permanents is the fixed-count [Sacrifice] atom. On an
     *   activated ability the chosen count already *is* the X, so this axis is a spell-cost one.
     */
    @SerialName("AtomVariablePermanents")
    @Serializable
    data class VariablePermanents(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val minCount: Int = 1,
        val excludeSelf: Boolean = true,
        val action: PermanentCostAction = PermanentCostAction.EXILE,
        val xMeasure: VariableCostMeasure = VariableCostMeasure.TOTAL_MANA_VALUE,
        val minMeasure: Int = 0,
        val maxCount: Int? = null,
        val exactly: DynamicAmount? = null
    ) : CostAtom {
        init {
            require(maxCount == null || maxCount >= maxOf(minCount, 1)) { "maxCount must be at least minCount and 1" }
            require(exactly == null || exactly == DynamicAmount.XValue) { "exactly supports only the announced X" }
            require(exactly == null || (minCount <= 0 && maxCount == null && minMeasure == 0 && xMeasure == VariableCostMeasure.COUNT)) {
                "exactly is the whole count: measure by COUNT and leave minCount, maxCount and minMeasure open"
            }
        }

        // Variable count — the floor the payer must at least select. The picker's max is the number
        // of eligible permanents, resolved by the engine at activation time.
        override val selectionCount: Int get() = minCount
        override val description: String get() = buildString {
            append(when (action) {
                PermanentCostAction.EXILE -> "exile "
                PermanentCostAction.SACRIFICE -> "sacrifice "
                PermanentCostAction.TAP -> "tap "
            })
            if (minCount == 1 && maxCount == 1) {
                append(if (excludeSelf) "another ${filter.description}" else quantify(1, filter.description))
                append(" you control")
                when {
                    minMeasure > 0 && xMeasure == VariableCostMeasure.TOTAL_MANA_VALUE -> append(" with mana value $minMeasure or more")
                    minMeasure > 0 && xMeasure == VariableCostMeasure.TOTAL_POWER -> append(" with power $minMeasure or more")
                    xMeasure == VariableCostMeasure.TOTAL_MANA_VALUE -> append(" with mana value X")
                    xMeasure == VariableCostMeasure.TOTAL_POWER -> append(" with power X")
                    else -> {}
                }
                return@buildString
            }
            append(when {
                exactly != null -> "X "
                maxCount != null && maxCount == minCount -> "$minCount "
                maxCount != null && minCount <= 0 -> "up to $maxCount "
                maxCount != null -> "$minCount to $maxCount "
                minCount <= 0 -> "any number of "
                minCount == 1 -> "one or more "
                else -> "$minCount or more "
            })
            if (excludeSelf) append("other ")
            // Only untapped permanents can be tapped (CR 701.26a), and the printed text says so.
            if (action == PermanentCostAction.TAP) append("untapped ")
            append("${filter.description}s you control")
            if (minMeasure > 0) when (xMeasure) {
                VariableCostMeasure.TOTAL_POWER -> append(" with total power $minMeasure or more")
                VariableCostMeasure.TOTAL_MANA_VALUE -> append(" with total mana value $minMeasure or more")
                VariableCostMeasure.COUNT -> {}
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            val newExactly = exactly?.applyTextReplacement(replacer)
            return if (newFilter === filter && newExactly === exactly) this
            else copy(filter = newFilter, exactly = newExactly)
        }
    }

    /**
     * Discard [count] cards matching [filter].
     *
     * @property random when true the discard is at random (no player selection — e.g. Pillaging Horde).
     * @property sameName when true the [count] discarded cards must all have the same name —
     *   "discard two nonland cards with the same name" (Sphinx of the Chimes). The
     *   [TapPermanents.sharedCreatureType] twin over names: payable only when some name is held by at
     *   least [count] matching cards in hand, and a payment whose cards' names differ is rejected.
     *   Wired for activated-ability costs; the spell additional-cost and "unless you pay" rails
     *   report it unpayable. A chosen-card constraint, so it can't combine with [random].
     */
    @SerialName("AtomDiscard")
    @Serializable
    data class Discard(
        val count: Int = 1,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val random: Boolean = false,
        val sameName: Boolean = false,
        /** Choose at most one of each name (Ormos). Same activation-only scope as [sameName]. */
        val distinctNames: Boolean = false
    ) : CostAtom {
        init {
            require(!(sameName && distinctNames)) { "Conflicting name requirements" }
            require(!random || (!sameName && !distinctNames)) { "A name-constrained discard must be chosen" }
        }

        // A random discard is paid without the player choosing which cards, so it takes no selection.
        override val selectionCount: Int get() = if (random) 0 else count
        override val description: String get() = buildString {
            append("discard ")
            append(quantify(count, filter.description))
            if (random) append(" at random")
            if (sameName) append(" with the same name")
            if (distinctNames) append(" with different names")
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Discard your entire hand — "unless its controller discards their hand" (Perplex).
     *
     * Distinct from [Discard] rather than a count on it: the number is whatever the payer holds
     * when the cost is paid, so there is no count to write down, and there is nothing to *select* —
     * every card goes. An empty hand pays it for free (CR 118.3, a cost of nothing is a cost you
     * can pay), which is why affordability is unconditionally true rather than "has a card".
     *
     * The shared-vocabulary twin of [com.wingedsheep.sdk.scripting.AbilityCost.DiscardHand], which
     * is the same payable thing in the activated-ability context.
     */
    @SerialName("AtomDiscardHand")
    @Serializable
    data object DiscardHand : CostAtom {
        // The whole hand goes, so the payer picks nothing.
        override val selectionCount: Int get() = 0
        override val description: String get() = "discard your hand"

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom = this
    }

    /**
     * Exile [count] cards matching [filter] from [zone] — or, with [destination] set to
     * [Zone.GRAVEYARD], put them into their owners' graveyards instead.
     *
     * The second shape is the BFZ *processor* cost, "put a card an opponent owns from exile into
     * that player's graveyard" (Cryptic Cruiser's activated cost, Processor Assault's additional
     * cost): `zone = EXILE`, `destination = GRAVEYARD`, `anyPlayersZone = true` and an
     * `ownedByOpponent()` filter. It is the same payable thing as every other ExileFrom — choose
     * [count] matching cards from a zone, move each out of its owner's copy of that zone — with only
     * where the cards land differing, so it is an axis here rather than a sibling atom that would
     * re-wire the selection, affordability and pause plumbing a second time. The neighbours that
     * don't take it: [PutOnLibrary] moves the payer's own cards to a library position, and [Sacrifice] moves permanents, not cards.
     *
     * [zone] = [Zone.STACK] reads "exile an instant or sorcery spell **you control**" (Nivmagus
     * Elemental): the pool is the spells on the stack the payer controls that match [filter], and
     * each chosen spell is exiled the way "exile target spell" exiles one — removed from the stack
     * without being countered, so it never resolves. Abilities on the stack are never in the pool.
     * Wired for activated-ability costs only.
     */
    @SerialName("AtomExileFrom")
    @Serializable
    data class ExileFrom(
        val zone: Zone,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val count: Int = 1,
        /**
         * Widen the pool from the payer's own [zone] to *every* player's — "exile two creature
         * cards from a single graveyard" (Night Soil). Each card leaves from and is exiled by its
         * own owner's zone; the payer only chooses.
         */
        val anyPlayersZone: Boolean = false,
        /**
         * With [anyPlayersZone], require all [count] cards to come from the *same* player's zone.
         * That is the whole restriction on Night Soil: two lone creatures in two graveyards can't
         * be combined, so a board with one creature card in each graveyard pays nothing.
         */
        val singleZone: Boolean = false,
        /**
         * Leave the cost's own source out of the pool — "exile **another** creature card from your
         * graveyard" (Gallia, Tragic Host), whose ability is activated from that same graveyard.
         * The [Sacrifice.excludeSelf] twin; spell additional costs have no source and leave it false.
         */
        val excludeSelf: Boolean = false,
        /**
         * The [count] exiled objects must all have different names — the [Sacrifice.distinctNames]
         * twin. "Exile … artifacts you control named Eye of Vecna and Hand of Vecna" (The Book of
         * Vile Darkness) is `count = 2` over a filter matching either name, with different names, so
         * it takes exactly one of each. Payable only when [count] distinctly named candidates exist;
         * a selection that repeats a name is rejected.
         */
        val distinctNames: Boolean = false,
        /**
         * Where the chosen cards go: [Zone.EXILE] (the exile cost this type is named for) or
         * [Zone.GRAVEYARD] — each card into its **owner's** graveyard, through the ordinary zone
         * transition, so a graveyard replacement still applies (a Rest in Peace effect leaves the
         * card in exile as a new object; the processor rulings say the cost is still paid). A card
         * moved this way was not "exiled as a cost", so `CardSource.ExiledAsCost` doesn't name it;
         * `EffectTarget.PutIntoGraveyardAsCost` does.
         * Wired for activated-ability costs and spell additional costs; the resolution-time
         * "unless you pay" rails report a non-exile destination unpayable.
         */
        val destination: Zone = Zone.EXILE,
        /** Exile the uppermost [count] matching cards of your graveyard, without choosing among matches. */
        val topOnly: Boolean = false,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val linkToSource: Boolean = false,
    ) : CostAtom {
        init {
            require(!topOnly || (zone == Zone.GRAVEYARD && count > 0 && !anyPlayersZone && !excludeSelf && !distinctNames)) {
                "A top-only cost reads the top matching card of your own graveyard"
            }
            require(destination == Zone.EXILE || destination == Zone.GRAVEYARD) {
                "ExileFrom destination must be EXILE or GRAVEYARD, was $destination"
            }
            require(destination != zone) { "ExileFrom can't move cards from $zone into $zone" }
            // The one non-exile shape that is wired: the processor cost, exile → graveyard.
            require(destination == Zone.EXILE || zone == Zone.EXILE) {
                "ExileFrom into $destination is wired only from EXILE, was from $zone"
            }
            // A spell is controlled, not "in a player's stack": there is one stack to widen to.
            require(zone != Zone.STACK || !anyPlayersZone) { "ExileFrom(STACK) is always the payer's spells" }
        }

        /** True when the cards really are exiled (the default), false for a processor-style move. */
        val exiles: Boolean get() = destination == Zone.EXILE

        override val selectionCount: Int get() = count
        override val description: String get() {
            if (!exiles) return movedDescription()
            if (zone == Zone.STACK) return "exile ${quantify(count, "${filter.description} spell".trim())} you control"
            // A colour-only filter describes itself as "green"; off the battlefield it's a card.
            val noun = filter.description.let {
                if (zone != Zone.BATTLEFIELD && !CARD_NOUN.containsMatchIn(it)) "$it card" else it
            }
            if (topOnly) {
                val card = if (filter == GameObjectFilter.Any) "card" else noun
                val top = if (count == 1) card else quantify(count, card)
                return "exile the top $top of your graveyard"
            }
            val what = when {
                excludeSelf && count == 1 -> "another $noun"
                // "Exile five other cards from your graveyard" (escape, CR 702.138).
                excludeSelf -> quantify(count, "other $noun")
                else -> quantify(count, noun)
            } + if (distinctNames) " with different names" else ""
            return when {
                anyPlayersZone && singleZone -> "exile $what from a single ${zone.name.lowercase()}"
                anyPlayersZone -> "exile $what from a ${zone.name.lowercase()}"
                else -> "exile $what from your ${zone.name.lowercase()}"
            }
        }

        // "put a card an opponent owns from exile into that player's graveyard" (Cryptic Cruiser);
        // several cards may come from different opponents, so a plural names each owner.
        private fun movedDescription(): String {
            val filterText = filter.description
            val noun = if (CARD_NOUN.containsMatchIn(filterText)) filterText else "card $filterText".trim()
            val what = quantify(count, noun)
            // "a card exiled with this artifact" already says where it is.
            val from = when {
                zone == Zone.EXILE && "exiled with" in filterText -> ""
                anyPlayersZone || zone == Zone.EXILE -> " from ${zone.name.lowercase()}"
                else -> " from your ${zone.name.lowercase()}"
            }
            val into = when {
                filter.description.contains("an opponent owns") && count == 1 -> "that player's"
                count == 1 -> "its owner's"
                else -> "their owners'"
            }
            val zoneWord = destination.name.lowercase() + if (count > 1) "s" else ""
            return "put $what$from into $into $zoneWord"
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Tap [count] untapped permanents matching [filter] you control.
     *
     * @property excludeSelf when true the cost's source permanent is excluded from the candidate
     *   pool — "tap another untapped [filter] you control".
     * @property sharedCreatureType when true the [count] tapped permanents must all have at least
     *   one creature type in common — "tap two untapped creatures you control that share a creature
     *   type" (Weight of Conscience). The [Sacrifice.distinctNames] twin: the cost is only payable
     *   when some creature type is held by at least [count] candidates, and a payment whose chosen
     *   permanents have no common creature type is rejected.
     * @property direction which way the chosen permanents turn. [TapCostDirection.TAP] (the default)
     *   taps [count] *untapped* permanents; [TapCostDirection.UNTAP] is the mirror cost, "untap
     *   [count] *tapped* creatures you control" (Halo Fountain). Either way the cost is not the
     *   `{T}`/`{Q}` symbol, so summoning sickness (CR 302.6) does not restrict which creatures are
     *   chosen. The untap direction is wired for activated-ability costs only; the spell
     *   additional-cost, "unless you pay" and mana-ability paths report it unpayable.
     */
    @SerialName("AtomTapPermanents")
    @Serializable
    data class TapPermanents(
        val count: Int = 1,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val excludeSelf: Boolean = false,
        val sharedCreatureType: Boolean = false,
        val direction: TapCostDirection = TapCostDirection.TAP
    ) : CostAtom {
        override val selectionCount: Int get() = count

        /** True for the untap mirror ("untap N tapped … you control"). */
        val untaps: Boolean get() = direction == TapCostDirection.UNTAP

        val opponentControlled: Boolean get() =
            untaps && filter.controllerPredicate == com.wingedsheep.sdk.scripting.predicates.ControllerPredicate.ControlledByOpponent

        override val description: String get() = buildString {
            val verb = if (untaps) "untap" else "tap"
            val state = if (untaps) "tapped" else "untapped"
            append("$verb ")
            // "you control" is this cost's own suffix; a filter that also carries it would render
            // it twice, once as its leading prefix ("2 untapped you control Halfling creatures
            // you control").
            val noun = filter.copy(controllerPredicate = null).description
            when {
                count == 1 && excludeSelf -> append("another $state $noun")
                count == 1 -> append("${if (untaps) "a" else "an"} $state $noun")
                else -> append(quantify(count, "${if (excludeSelf) "other " else ""}$state $noun"))
            }
            append(if (opponentControlled) " an opponent controls" else " you control")
            if (sharedCreatureType) append(" that share a creature type")
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Return [count] permanents matching [filter] to their owner's hand.
     *
     * [youControl] scopes the pool. The default is the common case — "return a creature you
     * control" — but the axis is real: Drake Familiar's "sacrifice it unless you return an
     * enchantment to its owner's hand" has a 2005-10-01 ruling saying *any* enchantment on the
     * battlefield qualifies, an opponent's included. The pool is the payer's choice either way;
     * the cost never targets, so an untargetable permanent is still a legal payment.
     */
    @SerialName("AtomReturnToHand")
    @Serializable
    data class ReturnToHand(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val count: Int = 1,
        val youControl: Boolean = true,
        /** For a spell's "return X …" cost the announced X replaces the fixed count. */
        val exactly: DynamicAmount? = null
    ) : CostAtom {
        init {
            require(exactly == null || (exactly == DynamicAmount.XValue && count == 0 && youControl)) {
                "A variable return cost needs X and an open count of permanents you control"
            }
        }
        fun countForCast(x: Int?) = if (exactly != null) x ?: 0 else count
        override val selectionCount: Int get() = count
        override val description: String get() = buildString {
            append("return ")
            append(if (exactly != null) "X ${filter.description}s" else quantify(count, filter.description))
            if (youControl) append(" you control")
            append(if (exactly != null) " to their owner's hand" else " to its owner's hand")
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            val newExactly = exactly?.applyTextReplacement(replacer)
            return if (newFilter === filter && newExactly === exactly) this
            else copy(filter = newFilter, exactly = newExactly)
        }
    }

    /** Pay counters from the paying player, before the spell or ability resolves.
     * Amounts are fixed, announced X, the announced targets' total mana value, or the cost's own
     * source's mana value ([SOURCE_MANA_VALUE] — the spell being cast: Amped Raptor's "by paying an
     * amount of {E} equal to its mana value rather than paying its mana cost"). Every one of those
     * is known at CR 601.2f, when the total cost is determined. [SOURCE_MANA_VALUE] is priced on
     * spell costs only; on an activated ability's cost it is unpayable rather than free.
     * A resolution-pipeline amount is not a cost and must not silently price as zero.
     */
    @SerialName("AtomPayPlayerCounters")
    @Serializable
    data class PayPlayerCounters(
        val counterType: CounterType,
        val amount: DynamicAmount = DynamicAmount.Fixed(1),
    ) : CostAtom {
        init {
            require(amount is DynamicAmount.Fixed && amount.amount >= 0 ||
                amount is DynamicAmount.XValue ||
                amount == SOURCE_MANA_VALUE ||
                amount == DynamicAmount.ContextProperty(
                    ContextPropertyKey.TARGETS_TOTAL_MANA_VALUE
                )) { "Player-counter costs require a nonnegative fixed amount, X, its source's mana value, or target mana value" }
        }
        override val description: String get() = if (counterType == CounterType.ENERGY) {
            // Energy is printed as its symbol: "pay {E}{E}", "pay an amount of {E} equal to …".
            when (amount) {
                is DynamicAmount.Fixed -> if (amount.amount == 0) "pay 0 {E}" else "pay ${"{E}".repeat(amount.amount)}"
                is DynamicAmount.XValue -> "pay X {E}"
                SOURCE_MANA_VALUE -> "pay an amount of {E} equal to its mana value"
                else -> "pay the targets' total mana value in {E}"
            }
        } else when (amount) {
            is DynamicAmount.Fixed -> "pay ${amount.amount} ${counterType.printed} " +
                if (amount.amount == 1) "counter" else "counters"
            is DynamicAmount.XValue -> "pay X ${counterType.printed} counters"
            SOURCE_MANA_VALUE -> "pay an amount of ${counterType.printed} counters equal to its mana value"
            else -> "pay the targets' total mana value in ${counterType.printed} counters"
        }

        companion object {
            /**
             * "Equal to its mana value" — the mana value of the spell the cost is paid for. The same
             * value as `DynamicAmounts.sourceManaValue()`, which is how cards spell it.
             */
            val SOURCE_MANA_VALUE: DynamicAmount = DynamicAmount.EntityProperty(
                com.wingedsheep.sdk.scripting.targets.EffectTarget.Self,
                com.wingedsheep.sdk.scripting.values.EntityNumericProperty.ManaValue,
            )
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this
            else copy(amount = newAmount)
        }
    }

    /**
     * Remove [count] counter(s) from among permanents matching [filter] you control,
     * or from this permanent when [self] is true.
     *
     * When [counterType] is non-null, only counters of that type are removed
     * (e.g. "Remove two +1/+1 counters from among artifacts you control").
     * When null, counters of any type may be removed in any combination
     * (e.g. Tayam's "Remove three counters from among creatures you control").
     *
     * [count] accepts [DynamicAmount] — use [DynamicAmount.Fixed] for a fixed number
     * or [DynamicAmount.XValue] for a player-chosen X.
     *
     * The player distributes the removal across eligible permanents, choosing
     * which counter types to remove where.
     *
     * [exileFilter] widens the pool beyond the battlefield: cards the payer *owns in exile* that
     * match it may supply counters too. "Remove a time counter from a permanent you control or
     * suspended card you own" (Rift Elemental) passes `GameObjectFilter.Any.suspended()`. Null (the
     * default) keeps the pool to permanents. It is a separate axis rather than part of [filter]
     * because the two halves read ownership differently: control on the battlefield, ownership in exile.
     */
    @SerialName("AtomRemoveCounters")
    @Serializable
    data class RemoveCounters(
        val counterType: CounterType? = null,
        val count: DynamicAmount = DynamicAmount.Fixed(1),
        val filter: GameObjectFilter = GameObjectFilter.Permanent,
        val self: Boolean = false,
        val exileFilter: GameObjectFilter? = null,
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val reductionPerCounter: Int = 0,
        /** Restrict a distributed payment to a choice of kinds. Empty keeps the single/any-kind rule. */
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val allowedTypes: Set<CounterType> = emptySet(),
        /** "From an object" allows mixing counter kinds but never mixing objects. */
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
        val singleObject: Boolean = false,
    ) : CostAtom {
        fun accepts(type: CounterType): Boolean =
            if (allowedTypes.isNotEmpty()) type in allowedTypes else counterType == null || counterType == type

        init {
            require(allowedTypes.isEmpty() || (!self && counterType == null))
            require(reductionPerCounter >= 0 && (reductionPerCounter == 0 || count == DynamicAmount.XValue && !self))
            require(!self || exileFilter == null) {
                "A cost paid only from its own source (self = true) has no exile pool"
            }
        }

        override val selectionCount: Int get() = when (val c = count) {
            is DynamicAmount.Fixed -> if (self) 0 else c.amount
            else -> 0
        }
        override val description: String get() = buildString {
            append("remove ")
            val counterTypeString = when {
                allowedTypes.isNotEmpty() -> allowedTypes.joinToString(" or ") { it.printed } + " counter"
                counterType != null -> "${counterType.printed} counter"
                else -> "counter"
            }
            val isSingle = count is DynamicAmount.Fixed && count.amount == 1
            when (count) {
                is DynamicAmount.XValue -> append("X ${counterTypeString}s")
                is DynamicAmount.Fixed -> append(quantify(count.amount, counterTypeString))
                else -> throw IllegalArgumentException("Unsupported DynamicAmount type: ${count::class.simpleName}")
            }
            if (self) append(" from this permanent")
            else if (isSingle || singleObject) {
                append(" from ${filter.indefiniteArticle} ${filter.description} you control")
                if (exileFilter != null) append(" or ${exiledNoun(exileFilter)} you own")
            } else {
                append(" from among ")
                append(filter.description)
                append("s you control")
                if (exileFilter != null) append(" and ${exiledNoun(exileFilter)}s you own")
            }
            if (reductionPerCounter > 0) append(". This spell costs {$reductionPerCounter} less for each counter removed this way")
        }

        /** Oracle text calls an object in exile a "card", which a filter's own description leaves out. */
        private fun exiledNoun(filter: GameObjectFilter): String =
            filter.description.let { if (it.endsWith("card")) it else "$it card" }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            val newExileFilter = exileFilter?.applyTextReplacement(replacer)
            val newCount = count.applyTextReplacement(replacer)
            return if (newFilter !== filter || newExileFilter !== exileFilter || newCount !== count)
                copy(filter = newFilter, exileFilter = newExileFilter, count = newCount) else this
        }
    }

    /**
     * Put [count] counters of [counterType] on the permanent the cost belongs to — "Put a page
     * counter on this artifact" (Mazemind Tome), the *accruing* mirror of [RemoveCounters] with
     * `self = true`.
     *
     * Self-scoped by design: every printed counter-adding cost puts the counters on the very
     * permanent whose ability is being activated, so there is nothing to select and nothing to
     * choose ([selectionCount] stays 0). It takes nothing away, so it is payable even on the
     * activation that finishes the permanent off (Mazemind Tome stays activatable right up to the
     * counter that exiles it). The one exception is a permanent that can't have counters put on it
     * (Solemnity): the event can't happen, so the cost can't be paid (CR 614.17b) — Devoted
     * Druid's untap is then unactivatable. A replacement that merely shrinks the placement
     * (Vizier of Remedies) leaves it payable.
     */
    @SerialName("AtomPutCountersOnSelf")
    @Serializable
    data class PutCountersOnSelf(
        val counterType: CounterType,
        val count: Int = 1,
    ) : CostAtom {
        override val description: String get() = buildString {
            append("put ")
            append(quantify(count, "${counterType.printed} counter"))
            append(" on this permanent")
        }
    }

    /**
     * Put [count] counters of [counterType] on a permanent matching [filter] that the *payer*
     * controls — the selected-permanent sibling of [PutCountersOnSelf].
     *
     * Fallen Empires' Chants print it as the way out of a punisher clause: Tourach's Chant deals 3
     * damage to a player "unless the player puts a -1/-1 counter on a creature they control". The
     * payer picks which of their creatures takes it, and a player controlling no matching permanent
     * simply cannot pay — unlike [PutCountersOnSelf], which needs no selection.
     */
    @SerialName("AtomPutCountersOnPermanent")
    @Serializable
    data class PutCountersOnPermanent(
        val counterType: CounterType,
        val count: Int = 1,
        val filter: GameObjectFilter = GameObjectFilter.Permanent,
    ) : CostAtom {
        override val selectionCount: Int get() = 1
        override val description: String get() = buildString {
            append("put ")
            append(quantify(count, "${counterType.printed} counter"))
            append(" on ")
            append(filter.indefiniteArticle)
            append(" ")
            append(filter.description)
            append(" you control")
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Collect evidence [amount] — exile any number of cards from your graveyard with total mana
     * value [amount] or greater (CR 701.59a, Murders at Karlov Manor).
     *
     * An atom rather than a per-wrapper subtype because the *payable thing* means exactly the same
     * in all three cost contexts, and every one of them has printed cards: an activated-ability
     * cost ([com.wingedsheep.sdk.scripting.AbilityCost.Atom] — Cryptex, Polygraph Orb, Forensic
     * Researcher, Hedge Whisperer, Tenth District Hero, Kylox's Voltstrider), a cast-time
     * additional cost ([com.wingedsheep.sdk.scripting.AdditionalCost.Atom] — Extract a Confession,
     * Vitu-Ghazi Inspector, …), and a payable cost ([PayCost.Atom] — Axebane Ferox's
     * "Ward—Collect evidence 4"). Splitting it per wrapper would have re-created the exact
     * duplication this vocabulary exists to prevent.
     *
     * **What is deliberately *not* here:** the CR 701.59c *linkage* — "if evidence was collected".
     * That is a property of the optional-additional-cost wrapper, not of the payable thing, and
     * rides the existing rail
     * ([com.wingedsheep.sdk.scripting.KeywordAbility.OptionalAdditionalCost] stamping
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.EVIDENCE_COLLECTED], read back through
     * `Conditions.WasEvidenceCollected`) exactly as bargain's linkage does. Keeping the linkage
     * off the atom is what lets the same atom serve the six *unlinked* contexts above.
     *
     * **Variable by nature, like [VariablePermanents].** The payer chooses *how many* cards; the
     * constraint is a floor on their **total mana value**, not on their count, so [selectionCount]
     * is only the floor of 1 card and the real gate is [amount]. Exiling more than [amount] worth
     * is legal, and land cards (mana value 0) are legal selections that contribute nothing.
     *
     * Per CR 701.59b a player who cannot reach [amount] **can't choose to collect evidence** — the
     * option must be *hidden*, not offered and refused. Every affordability check therefore fails
     * closed on "sum of available mana values < [amount]".
     *
     * **[amount] is a [DynamicAmount], not an [Int]**, because one printed card prices the
     * threshold off the spell it is paying for: Urgent Necropsy's "collect evidence X, where X is
     * the total mana value of the permanents this spell targets". That X is a *derived* quantity —
     * unlike [com.wingedsheep.sdk.scripting.effects.CollectEvidenceChosenAmountEffect]'s X, which
     * is a player *decision* and so is deliberately its own effect rather than a `DynamicAmount`.
     * The atom accepts only the three shapes the corpus prints, enforced below, so a cost can
     * never carry an amount the cost-time evaluator has no context to read:
     *
     *  - [DynamicAmount.Fixed] — every literal "collect evidence 3";
     *  - [DynamicAmount.XValue] — the cast's chosen X;
     *  - [DynamicAmount.ContextProperty] of
     *    [com.wingedsheep.sdk.scripting.values.ContextPropertyKey.TARGETS_TOTAL_MANA_VALUE] — the
     *    summed mana value of the targets, read from the announced targets at CR 601.2f.
     *
     * @property amount The mana-value floor N — the total the exiled cards must meet or exceed.
     * @property linkToSource When true, the cards exiled to pay this cost join the *source
     *   permanent's* linked-exile pile
     *   ([com.wingedsheep.engine.state.components.battlefield.LinkedExileComponent]), so a later
     *   ability on that same permanent can say "cards exiled **with it**"
     *   ([com.wingedsheep.sdk.scripting.effects.CardSource.FromLinkedExile]). Kylox's Voltstrider's
     *   "Collect evidence 6" feeds the pile its attack trigger casts from. Off by default: an
     *   ordinary collect evidence exiles the cards and forgets them, and an unread pile is state
     *   the UI would otherwise tether to the permanent for no reason.
     */
    @SerialName("AtomCollectEvidence")
    @Serializable
    data class CollectEvidence(
        val amount: DynamicAmount,
        val linkToSource: Boolean = false,
    ) : CostAtom {
        init {
            require(amount is DynamicAmount.Fixed || amount is DynamicAmount.XValue || amount == TARGET_SUM) {
                "CollectEvidence's amount must be a literal, XValue, or the summed mana value of " +
                    "the spell's targets — the three shapes a cost can be priced from before it " +
                    "is paid. Got ${amount::class.simpleName}: ${amount.description}"
            }
        }

        /** Convenience for the overwhelmingly common literal "collect evidence N". */
        constructor(amount: Int, linkToSource: Boolean = false) :
            this(DynamicAmount.Fixed(amount), linkToSource)

        // Variable count: at least one card must be exiled, but the binding constraint is the
        // total mana value, carried separately to the picker.
        override val selectionCount: Int get() = 1

        // "Collect evidence 3" for a literal; "collect evidence X" for either derived shape —
        // which is how both printed cards word it.
        override val description: String get() =
            if (amount is DynamicAmount.Fixed) "collect evidence ${amount.amount}"
            else "collect evidence X"

        companion object {
            /**
             * "X, where X is the total mana value of the permanents this spell targets" — the one
             * derived threshold in print (Urgent Necropsy). Named here so a card never has to
             * spell the `ContextProperty` out and the `init` guard has one thing to compare to.
             */
            val TARGET_SUM: DynamicAmount = DynamicAmount.ContextProperty(
                com.wingedsheep.sdk.scripting.values.ContextPropertyKey.TARGETS_TOTAL_MANA_VALUE
            )
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newAmount = amount.applyTextReplacement(replacer)
            return if (newAmount === amount) this
            else copy(amount = newAmount)
        }
    }

    /**
     * Exile **any number** of cards matching [filter] from your graveyard whose combined
     * [measure] is [minTotal] or more — the unnamed, filtered generalization of the shape
     * [CollectEvidence] names: a variable-size graveyard exile gated on a *sum* rather than a
     * count.
     *
     * Baron Helmut Zemo: "Exile any number of black cards from your graveyard with fifteen or more
     * black mana symbols among their mana costs" is
     * `ExileFromGraveyardForTotal(Filters.blackCard, CardMeasure.ColoredManaSymbols([BLACK]), 15)`.
     *
     * Two axes distinguish it from [CollectEvidence], which is otherwise the identical mechanic:
     *  - [filter] — collect evidence spends *any* graveyard card (CR 701.59a); this cost restricts
     *    which cards may be chosen, and non-matching cards are not offered at all;
     *  - [measure] — collect evidence's threshold is always total mana value; this one names the
     *    per-card quantity that is summed, so the same cost shape serves a pip total.
     *
     * **The threshold is a floor on the measure, not on the count** ([selectionCount] is only the
     * floor of one card). Over-paying is legal, and a matching card whose measure is 0 is a legal
     * selection contributing nothing — so "enough cards" never implies "enough total".
     *
     * **Fails closed**, the way CR 701.59b makes collect evidence fail closed: a player whose
     * matching graveyard cards cannot reach [minTotal] can't choose to pay, so the ability is not
     * offered at all rather than offered and refused.
     *
     * The same shape also carries a *union* measure — [CardMeasure.DistinctCardTypes], Nethergoyf's
     * escape cost "exile any number of other cards from your graveyard with four or more card types
     * among them" — where the chosen cards' measure is the size of the union of their card types
     * rather than a sum. The measure decides how the selection is totalled; everything else
     * (variable count, fail-closed gate, overpay legal) is identical.
     *
     * @property filter which graveyard cards may be chosen.
     * @property measure the per-card quantity that is totalled toward [minTotal].
     * @property minTotal the floor the chosen cards' totalled [measure] must meet or exceed.
     * @property excludeSelf "any number of **other** cards" — the object paying the cost is never in
     *   the pool. For a spell this only changes the wording (the spell is on the stack by the time
     *   costs are paid, CR 601.2a before 601.2h); for an ability whose source sits in the graveyard it
     *   also drops that source from the pool.
     */
    @SerialName("AtomExileFromGraveyardForTotal")
    @Serializable
    data class ExileFromGraveyardForTotal(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val measure: CardMeasure,
        val minTotal: Int,
        val excludeSelf: Boolean = false,
    ) : CostAtom {
        init {
            require(minTotal >= 1) {
                "ExileFromGraveyardForTotal needs minTotal >= 1, got $minTotal (a floor of 0 is " +
                    "satisfied by exiling nothing, which is not a cost)"
            }
        }

        // Variable count, like CollectEvidence: at least one card, with the real gate carried to
        // the picker as a running total of [measure].
        override val selectionCount: Int get() = 1
        override val description: String get() = buildString {
            append("exile any number of ")
            // `filter.description` is a noun phrase without the head noun ("black", "artifact"),
            // and reads "card" for the unfiltered case — so append "cards" only when it isn't
            // already the head noun itself.
            if (excludeSelf) append("other ")
            if (filter != GameObjectFilter.Any) append("${filter.description} ")
            append("cards from your graveyard with ")
            append(measure.thresholdPhrase(minTotal))
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            val newMeasure = measure.applyTextReplacement(replacer)
            return if (newFilter !== filter || newMeasure !== measure)
                copy(filter = newFilter, measure = newMeasure) else this
        }
    }

    /** Publish the source's private opponent choice and bind it to the activation. */
    @SerialName("AtomRevealChosenOpponent")
    @Serializable
    data object RevealChosenOpponent : CostAtom {
        override val description: String get() = "reveal the player you chose"
    }

    /**
     * "Reveal the creature type you chose" — turn the source permanent's *secret* noted creature
     * type (see [com.wingedsheep.sdk.scripting.effects.NoteCreatureTypeEffect] with `secret = true`)
     * into public information, and carry it into the resolution of the ability whose cost this is.
     *
     * This is the reveal half of the hidden-agenda pair (CR 702.106c-d — turning the face-down
     * conspiracy face up reveals the chosen name, and the two abilities are linked per CR 607.2d).
     * A Killer Among Us's "Sacrifice this enchantment, Reveal the creature type you chose:" is the
     * shape it is named for.
     *
     * **Only the player who made the note can pay it.** A player who gained control of the
     * permanent never saw the choice, so the cost is unpayable for them and the ability is not
     * offered at all — the ruling that card spells out. A permanent with no secret note (nothing
     * chosen, or already revealed) likewise can't pay.
     *
     * Paying it costs nothing material: it publishes the note and emits a `CreatureTypeRevealedEvent`.
     * The revealed type reaches the ability's effect as
     * `EffectContext.chosenValues["chosenCreatureType"]`, so a condition can test the ability's
     * target against it with
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasSubtypeFromVariable] — the same
     * read path a mid-pipeline `ChooseOption` write uses. The type is captured when the cost is
     * paid, so a cost that also sacrifices the source (CR 113.7a) still resolves against it.
     */
    @SerialName("AtomRevealNotedCreatureType")
    @Serializable
    data object RevealNotedCreatureType : CostAtom {
        override val description: String get() = "reveal the creature type you chose"
    }

    /**
     * Unattach the ability's source — or, with [ofGrantingPermanent], the permanent that granted the
     * ability — from what it is attached to (CR 701.3d) — "Unattach this Equipment" (Sunforger). The cost twin of
     * [com.wingedsheep.sdk.scripting.effects.UnattachEquipmentEffect]: the *effect* has existed for
     * a while (Stolen Uniform's rider), the *cost* had not.
     *
     * Payable only while the source is actually attached to something, per Sunforger's own ruling
     * ("You can't pay the cost of unattaching Sunforger unless Sunforger is attached to a
     * creature") — which is what makes this a real cost rather than a free rider. It moves nothing
     * between zones, so unlike sacrifice there is no last-known-information question, and unlike a
     * tap cost there is nothing to restore.
     *
     * Ability-scoped: a spell on the stack is not attached to anything, so this is never a spell
     * additional cost or a "unless you …" [com.wingedsheep.sdk.scripting.PayCost].
     *
     * [ofGrantingPermanent] moves the cost from the ability's source to the permanent whose static
     * ability *granted* it — Toralf's Hammer gives the equipped creature "{1}{R}, {T}, Unattach
     * Toralf's Hammer: …", where `{T}` taps the creature and the unattach detaches the Equipment.
     * Per CR 201.5a the name refers only to that specific granter (resolved at activation, like
     * [com.wingedsheep.sdk.scripting.AbilityCost.TapGrantingPermanent]), and the same ruling-backed
     * gate applies to it: the ability isn't offered unless the granter is attached to something.
     */
    @SerialName("AtomUnattach")
    @Serializable
    data class Unattach(val ofGrantingPermanent: Boolean = false) : CostAtom {
        override val description: String
            get() = if (ofGrantingPermanent) "unattach the granting Equipment" else "unattach this Equipment"
    }

    /**
     * Put [count] cards matching [filter] from your [zone] on the top or bottom of your library.
     *
     * The payer chooses both the cards and their order. The default puts hand cards on top
     * (Leashling), without discarding them. The wire name preserves that original shape.
     */
    @SerialName("AtomPutFromHandOnTopOfLibrary")
    @Serializable
    data class PutOnLibrary(
        val count: Int = 1,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val zone: Zone = Zone.HAND,
        val placement: ZonePlacement = ZonePlacement.Top
    ) : CostAtom {
        init {
            require(zone == Zone.HAND || zone == Zone.GRAVEYARD)
            require(placement == ZonePlacement.Top || placement == ZonePlacement.Bottom)
        }

        override val selectionCount: Int get() = count
        override val description: String get() {
            val noun = filter.description.let { if (CARD_NOUN.containsMatchIn(it)) it else "$it card" }
            val where = if (placement == ZonePlacement.Bottom) "on the bottom" else "on top"
            return "put ${quantify(count, noun)} from your ${zone.noun} $where of your library"
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Reveal [count] cards matching [filter] from your hand (the cards stay in hand).
     *
     * @property sharedColor when true the [count] revealed cards must all have at least one color
     *   in common — "reveal two cards from your hand that share a color" (Illuminated Folio). The
     *   [TapPermanents.sharedCreatureType] twin over colors: payable only when some color is held by
     *   at least [count] matching cards in hand, and a payment whose cards have no common color is
     *   rejected; a colorless card shares a color with nothing. Wired for activated-ability costs;
     *   the spell additional-cost and "unless you pay" rails report it unpayable.
     */
    @SerialName("AtomRevealFromHand")
    @Serializable
    data class RevealFromHand(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val count: Int = 1,
        val sharedColor: Boolean = false,
        /** The complete hand is revealed automatically when paying a spell cost. */
        val entireHand: Boolean = false,
    ) : CostAtom {
        init {
            require(!entireHand || (filter == GameObjectFilter.Any && !sharedColor && count == 0))
        }
        override val selectionCount: Int get() = count
        override val description: String get() = if (entireHand) "reveal your hand" else buildString {
            append("reveal ")
            append(quantify(count, filter.description))
            append(" in your hand")
            if (sharedColor) append(" that share a color")
        }

        override fun applyTextReplacement(replacer: TextReplacer): CostAtom {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }
}


/** Which way a [CostAtom.TapPermanents] cost turns the permanents it picks. */
@Serializable
enum class TapCostDirection {
    /** "Tap N untapped … you control" — the common case. */
    TAP,

    /** "Untap N tapped … you control" (Halo Fountain). */
    UNTAP
}

/**
 * What a [CostAtom.VariablePermanents] cost does with the permanents the payer chose.
 *
 * The distinction is not cosmetic: a sacrifice puts the permanents into their owners' graveyards
 * and fires "whenever you sacrifice a permanent" triggers (CR 701.17), while an exile moves them
 * to exile and fires none of those.
 */
@Serializable
enum class PermanentCostAction {
    /** "Exile one or more artifacts you control …" (Fabrication Foundry). */
    EXILE,

    /** "Sacrifice one or more artifacts …" (Radiant Lotus). */
    SACRIFICE,

    /**
     * "Tap any number of creatures you control …" (Teamwork N, CR 702.194a). Only untapped
     * permanents may be chosen (CR 701.26a); this is a cost, not the `{T}` symbol, so summoning
     * sickness (CR 302.6) does not apply — the same rule crew and saddle already follow.
     */
    TAP
}

/**
 * How a [CostAtom.VariablePermanents] choice is measured — both as the ability's X (CR 601.2b) and
 * as the quantity a [CostAtom.VariablePermanents.minMeasure] floor is compared against — and how an
 * [com.wingedsheep.sdk.scripting.AbilityCost.DiscardX] reads X off its discards: COUNT for "discard X
 * cards", TOTAL_MANA_VALUE for "discard a card with mana value X" (Kozilek, the Great Distortion).
 * TOTAL_POWER measures permanents only.
 */
@Serializable
enum class VariableCostMeasure {
    /**
     * X is the sum of the chosen permanents' mana values — "… with total mana value X"
     * (Fabrication Foundry, whose reanimation target is then bounded "mana value X or less").
     */
    TOTAL_MANA_VALUE,

    /**
     * X is simply how many permanents were chosen — the "… for each permanent sacrificed this way"
     * shape (Radiant Lotus adds three mana per artifact sacrificed).
     */
    COUNT,

    /**
     * The measure is the sum of the chosen permanents' **projected** power — "… with total power N
     * or more" (Teamwork N, CR 702.194a; the same quantity crew and saddle sum). Read from
     * projected state so a lord bonus or a +1/+1 counter counts toward the threshold.
     */
    TOTAL_POWER
}

/**
 * A per-card quantity that a variable-size *card* selection is totalled against (summed, or for
 * [DistinctCardTypes] unioned) —
 * the graveyard-side counterpart of [VariableCostMeasure] (which measures battlefield permanents).
 *
 * Kept separate rather than folded into [VariableCostMeasure] because the two answer different
 * questions about different objects: [VariableCostMeasure] reads *projected* battlefield state
 * (a lord bonus counts toward total power), while a card in a graveyard has only its printed,
 * intrinsic characteristics (CR 202.3) — there is no projection to read, and TOTAL_POWER has no
 * meaning for a card that isn't a permanent. Sharing one enum would offer every variant to both
 * sites and make half of them nonsense.
 *
 * Used by [CostAtom.ExileFromGraveyardForTotal] and — through the shared resolver — by
 * [CostAtom.CollectEvidence].
 */
@Serializable
sealed interface CardMeasure : TextReplaceable<CardMeasure> {
    /**
     * How the "N or more" threshold reads in this measure's own words, appended after
     * "… from your graveyard with ".
     */
    fun thresholdPhrase(minTotal: Int): String

    /**
     * What one unit of this measure is called, for a running total the player watches while
     * picking ("3 / 6 mana value"). The bare noun phrase only — the numbers around it belong to
     * whoever renders the tally, and [thresholdPhrase] is the sentence form.
     */
    val unitLabel: String

    /** Projected power for a battlefield object, or its printed power elsewhere. */
    @SerialName("MeasurePower")
    @Serializable
    data object Power : CardMeasure {
        override fun thresholdPhrase(minTotal: Int): String = "total power $minTotal or greater"
        override val unitLabel: String get() = "power"
    }

    @SerialName("MeasureToughness")
    @Serializable
    data object Toughness : CardMeasure {
        override fun thresholdPhrase(minTotal: Int): String = "total toughness $minTotal or greater"
        override val unitLabel: String get() = "toughness"
    }

    /**
     * The card's mana value (CR 202.3) — the measure collect evidence N uses
     * ("with total mana value N or greater", CR 701.59a).
     */
    @SerialName("MeasureManaValue")
    @Serializable
    data object ManaValue : CardMeasure {
        override fun thresholdPhrase(minTotal: Int): String = "total mana value $minTotal or greater"
        override val unitLabel: String get() = "mana value"
    }

    /**
     * How many mana symbols of [colors] appear in the card's **printed** mana cost — Baron Helmut
     * Zemo's "fifteen or more black mana symbols among their mana costs".
     *
     * Counted by [com.wingedsheep.sdk.core.ManaCost.coloredSymbolCount], the single counting rule
     * shared with [com.wingedsheep.sdk.scripting.predicates.CardPredicate.ColoredManaSymbolsAtLeast]
     * (the per-object filter) and
     * [com.wingedsheep.sdk.scripting.values.EntityNumericProperty.ColoredManaSymbolCount] (the
     * per-object amount), so the group total and the per-card reads can never disagree: hybrid and
     * Phyrexian pips count for their colour(s) (CR 107.4e/f); generic, `{C}` and `{X}` count for
     * none; a pip that is two of the requested colours counts once.
     *
     * **Not the same as counting *black cards*** — colour is a characteristic, this is the pips
     * printed on the card. Pair it with a colour filter when the printed cost restricts both, as
     * Zemo's does.
     */
    @SerialName("MeasureColoredManaSymbols")
    @Serializable
    data class ColoredManaSymbols(val colors: List<Color>) : CardMeasure {
        init {
            require(colors.isNotEmpty()) { "ColoredManaSymbols needs at least one color" }
        }

        override fun thresholdPhrase(minTotal: Int): String =
            "$minTotal or more ${colors.joinToString(" or ") { it.displayName.lowercase() }} " +
                "mana symbols among their mana costs"

        override val unitLabel: String
            get() = "${colors.joinToString(" or ") { it.displayName.lowercase() }} mana symbols"

        override fun applyTextReplacement(replacer: TextReplacer): CardMeasure {
            val newColors = colors.replaceColorWords(replacer)
            return if (newColors != colors) copy(colors = newColors) else this
        }
    }

    /**
     * How many distinct card types (CR 205.2a; on a graveyard card: artifact, battle, creature, enchantment, instant,
     * kindred, land, planeswalker, sorcery; never supertypes or subtypes) appear **among** the
     * chosen cards — Nethergoyf's "with four or more card types among them".
     *
     * **A union, not a sum.** An artifact creature and a second creature together show two card
     * types, not three: each card contributes its *set* of card types, and the selection's measure
     * is the size of their union. That is why this measure can't be expressed by summing per-card
     * weights, and why the engine ships each card's types to the picker rather than a number.
     * Read off the card's printed type line, like every other graveyard measure.
     */
    @SerialName("MeasureDistinctCardTypes")
    @Serializable
    data object DistinctCardTypes : CardMeasure {
        override fun thresholdPhrase(minTotal: Int): String = "$minTotal or more card types among them"
        override val unitLabel: String get() = "card types"
    }
}

/** Whether an exile-cost filter description already names its head noun ("creature card"). */
private val CARD_NOUN = Regex("""\bcards?\b""")
