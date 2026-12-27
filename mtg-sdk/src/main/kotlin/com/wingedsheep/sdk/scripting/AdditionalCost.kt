package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.costs.PermanentCostAction
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents an additional cost that must be paid when casting a spell.
 * This is separate from mana costs and includes things like:
 * - Sacrifice a creature (Natural Order)
 * - Discard a card (Force of Will)
 * - Pay life (Phyrexian mana)
 *
 * Additional costs are declared in the CardScript and validated/paid during casting.
 *
 * The payable things shared with the other cost contexts (sacrifice, discard, pay life, exile from a
 * zone, tap permanents) live in the [CostAtom] vocabulary and are carried here by [Atom]. The remaining
 * subtypes are genuinely casting-context-specific: the "X or pay mana" wrapper ([OrPay], plus
 * [BlightOrPay] which has no standalone cost to wrap), pipeline-storage flow
 * (Behold/ExileFromStorage/Composite), per-target life, variable exile/discard, and the cross-zone
 * [ChooseEntity] pick.
 */
@Serializable
sealed interface AdditionalCost : TextReplaceable<AdditionalCost> {
    /** Human-readable description of the cost */
    val description: String

    companion object {
        /** "behold a [filter] and exile it" — Behold + ExileFromStorage composed as one cost. */
        fun BeholdAndExile(
            filter: GameObjectFilter,
            count: Int = 1,
            storeAs: String = "beheld"
        ): Composite = Composite(listOf(
            Behold(filter = filter, count = count, storeAs = storeAs),
            ExileFromStorage(from = storeAs, linkToSource = true)
        ))
    }

    /**
     * A single shared payable thing — see [CostAtom]. Covers the additional costs that mean the same
     * here as in any other context: sacrifice a permanent (Natural Order), discard cards (Force of
     * Will), pay life (Phyrexian mana), exile cards from a zone, tap permanents. Additional-cost text
     * leads a clause, so the description is the atom's phrase with its first letter capitalized.
     */
    @SerialName("AdditionalAtom")
    @Serializable
    data class Atom(val atom: CostAtom) : AdditionalCost {
        override val description: String get() = atom.description.replaceFirstChar { it.uppercase() }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newAtom = atom.applyTextReplacement(replacer)
            return if (newAtom !== atom) copy(atom = newAtom) else this
        }
    }

    /**
     * Pay [amountPerTarget] life for each target chosen by this spell.
     * Example: "This spell costs 3 life more to cast for each target." (Phyrexian Purge)
     *
     * Always payable at enumeration time — if the player has too little life, they can
     * still cast the spell by choosing zero targets (when the spell's target requirement
     * is `optional = true`). The actual amount is computed from `action.targets.size` at
     * cast resolution.
     */
    @SerialName("PayLifePerTarget")
    @Serializable
    data class PayLifePerTarget(
        val amountPerTarget: Int
    ) : AdditionalCost {
        override val description: String = "This spell costs $amountPerTarget life more to cast for each target"
    }

    /**
     * Exile or discard a variable number of cards as an additional cost. The player chooses how many
     * matching cards (at least [minCount]).
     *  - `EXILE` — "exile X creature cards from your graveyard" (Chill Haunting), from [fromZone].
     *  - `DISCARD` — "discard X cards" (Channeled Force), always from the hand; a real discard, so
     *    discard triggers and madness see it.
     *
     * The number chosen is the spell's X (CR 107.3a), stamped onto its X value — so a flashback cost
     * of this shape gives a `{X}` spell its X without paying the `{X}` (Summons of Saruman), and a
     * spell with no `{X}` reads it as `DynamicAmount.XValue` (Channeled Force). The card being cast
     * is never in its own pool: it's on the stack before costs are paid (CR 601.2a).
     *
     * @property action what is done with each chosen card.
     * @property minCount Minimum number of cards (default 1; `0` when X may be 0)
     * @property filter Which cards can be chosen
     * @property fromZone Zone the cards come from — `HAND` for `DISCARD`
     * @property random for `DISCARD`: "discard X cards at random" (Devastating Dreams). The caster
     *   announces X but picks no cards; the engine draws them as the cost is paid, after the mana (CR 601.2h).
     */
    @SerialName("VariableCards")
    @Serializable
    data class VariableCards(
        val action: CardCostAction = CardCostAction.EXILE,
        val minCount: Int = 1,
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val fromZone: CostZone = CostZone.GRAVEYARD,
        val random: Boolean = false
    ) : AdditionalCost {
        init {
            require(action != CardCostAction.DISCARD || fromZone == CostZone.HAND) {
                "A discard cost takes cards from the hand"
            }
            require(!random || action == CardCostAction.DISCARD) { "Only a discard cost is paid at random" }
        }

        override val description: String = when (action) {
            CardCostAction.EXILE -> "Exile X ${filter.description}s from your ${fromZone.description}"
            CardCostAction.DISCARD ->
                (if (filter == GameObjectFilter.Any) "Discard X cards" else "Discard X ${filter.description}s") +
                    if (random) " at random" else ""
        }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * "As an additional cost to cast this spell, you may <action> any number of <filter>. This spell
     * costs {N} less to cast for each <one> <action>ed this way." The caster chooses how many (zero
     * included), and each one takes [reductionPerUnit] generic mana off the total cost (CR 601.2f —
     * the announced X is generic mana in that total, so the discount keeps paying into an {X}).
     *
     *  - `SACRIFICE` — permanents you control (Torgaar, Famine Incarnate; Rottenmouth Viper).
     *  - `TAP` — untapped permanents you control; a cost, not the {T} symbol, so summoning sickness
     *    doesn't matter (Explosive Singularity).
     *  - `EXILE` with [fromZone] `HAND` — cards in your hand other than the spell itself (the
     *    Kamigawa: Neon Dynasty March cycle) — or `GRAVEYARD` — cards in your graveyard (Gorex, the
     *    Tombshell). Exiling permanents for a discount isn't printed, so `EXILE` is hand/graveyard
     *    only. The exiled cards are *exiled with* the spell (CR 607.2q linked abilities): they join the
     *    linked-exile pile of the permanent it becomes, so "a card exiled with Gorex" reads them.
     *
     * Closest neighbours: [CostAtom.VariablePermanents] (a variable-count cost whose count becomes
     * the ability's X, never a discount, and battlefield-only) and [VariableCards] (the count is
     * the spell's X). Here the count is a *price*, not a value the effect reads.
     *
     * @property action what is done with each chosen object.
     * @property filter which objects may be chosen.
     * @property reductionPerUnit generic mana taken off per object chosen.
     * @property fromZone where the chosen objects are: `BATTLEFIELD`, or `HAND` / `GRAVEYARD` for `EXILE`.
     */
    @SerialName("AnyNumberForCostReduction")
    @Serializable
    data class AnyNumberForCostReduction(
        val action: PermanentCostAction,
        val filter: GameObjectFilter,
        val reductionPerUnit: Int,
        val fromZone: CostZone = CostZone.BATTLEFIELD
    ) : AdditionalCost {
        init {
            require(
                if (action == PermanentCostAction.EXILE) fromZone == CostZone.HAND || fromZone == CostZone.GRAVEYARD
                else fromZone == CostZone.BATTLEFIELD
            ) { "AnyNumberForCostReduction: $action from $fromZone is not supported" }
        }

        override val description: String get() =
            "You may ${choice.replaceFirstChar { it.lowercase() }}. This spell costs {$reductionPerUnit} " +
                "less to cast for each ${if (fromZone == CostZone.BATTLEFIELD) singular() else "card"} " +
                "${when (action) {
                    PermanentCostAction.SACRIFICE -> "sacrificed"
                    PermanentCostAction.TAP -> "tapped"
                    PermanentCostAction.EXILE -> "exiled"
                }} this way."

        /** The choice on its own — "Tap any number of untapped creatures you control" — for a picker prompt. */
        val choice: String get() = when (action) {
            PermanentCostAction.SACRIFICE -> "Sacrifice any number of ${plural()}"
            PermanentCostAction.TAP -> "Tap any number of untapped ${plural()} you control"
            PermanentCostAction.EXILE -> "Exile any number of ${cardsNoun()} from your ${fromZone.description}"
        }

        private fun singular(): String = filter.copy(controllerPredicate = null).description

        private fun plural(): String = com.wingedsheep.sdk.scripting.util.pluralNounPhrase(singular())

        // A colour-only filter describes itself as "white"; a hand or graveyard pick is always of cards.
        private fun cardsNoun(): String = filter.description.let {
            if (it.endsWith("card")) com.wingedsheep.sdk.scripting.util.pluralNounPhrase(it) else "$it cards"
        }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Forage: exile three cards from your graveyard or sacrifice a Food.
     * Used by Bloomburrow cards as an additional cost.
     */
    @SerialName("Forage")
    @Serializable
    data object Forage : AdditionalCost {
        override val description: String = "Forage (Exile three cards from your graveyard or sacrifice a Food)"
    }

    /**
     * Cost-vs-cost: the caster chooses **exactly one** of [options] and pays it — "as an additional
     * cost to cast this spell, discard a card **or** sacrifice a permanent" (Souls of the Lost). Each
     * option is itself a fully-formed [AdditionalCost] paid through the normal cast machinery, so the
     * options compose the same atoms every other cost uses (Sacrifice / Discard / ExileFrom / …).
     *
     * **Boundary — what this is *not*:** [Choice] is for options that are each *independently payable
     * non-mana costs*. Options where one branch instead pays *additional mana* ("… or pay {2}") are
     * [OrPay] (and [BlightOrPay], the one shape it can't wrap) — those fold the alternative into the
     * spell's mana cost, which [Choice] never does.
     * [Forage] (CR 701.59a) is the named keyword shortcut for a fixed two-option cost-vs-cost (exile
     * three from your graveyard / sacrifice a Food); [Choice] is its open, parameterized generalization.
     *
     * Each option surfaces as its own cast-time legal action (the same multi-action pattern the OrPay
     * costs and Forage use), so the caster picks the option by choosing which action to play and the
     * existing per-cost picker drives the selection — no new client UI. At payment time the chosen
     * option is recovered from which [AdditionalCostPayment] field the client populated; options that
     * consume *different* payment fields (sacrifice vs. discard vs. exile) disambiguate cleanly. Two
     * options that consume the *same* field (e.g. two different Sacrifice filters) are not
     * distinguishable by payment alone — declare [Choice.choiceSlot] to require an explicit
     * branch selection and retain it for later effects. An option that consumes *no* payment field
     * — pay N life (Dusk Mangler: "sacrifice a creature, discard a card, or pay 4 life") — can't be
     * recovered from the payment at all, so a [Choice] with a pay-life option must name its branch
     * slot (enforced at construction).
     */
    @SerialName("ChoiceCost")
    @Serializable
    data class Choice(
        val options: List<AdditionalCost>,
        /** Store the explicitly chosen zero-based branch in this durable cast-choice slot. */
        val choiceSlot: ChoiceSlot? = null,
    ) : AdditionalCost {
        init {
            require(choiceSlot != null || options.none { (it as? Atom)?.atom is CostAtom.PayLife }) {
                "A Choice with a pay-life option must declare a choiceSlot: paying life fills no payment field"
            }
        }

        override val description: String get() = options.joinToString(" or ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newOptions = options.applyTextReplacement(replacer)
            return if (newOptions !== options) copy(options = newOptions) else this
        }
    }

    /**
     * Blight X (variable): the caster declares X at cast time, puts X -1/-1
     * counters on a creature they control, and X is exposed to the spell's
     * effects via `DynamicAmount.CastChoice(ChoiceSlot.BLIGHT_AMOUNT)`.
     *
     * X is bounded by the greatest toughness among creatures the caster controls
     * (per CR text on Soul Immolation). The cap is computed at cast-enumeration
     * time; if the caster controls no creatures, the only legal X is [minCount]
     * (default 0 — i.e., the cost is silently zero, no creature choice required).
     *
     * @property minCount Minimum X (default 0 — caster may always declare X = 0)
     */
    @SerialName("BlightVariable")
    @Serializable
    data class BlightVariable(
        val minCount: Int = 0
    ) : AdditionalCost {
        override val description: String =
            "blight X. X can't be greater than the greatest toughness among creatures you control"
    }

    /**
     * Pay X life (variable): the caster declares X at cast time and pays X life as an additional
     * cost. X is exposed to the spell's effects via the resolution context's X value (the same slot
     * read by `DynamicAmount.XValue` and `manaValueAtMostX()` / `manaValueEqualsX()`), so a
     * card like Vicious Rivalry ("pay X life; destroy all artifacts and creatures with mana value X
     * or less") sources its single X from this one cost.
     *
     * X is bounded by the caster's current life total (you can never pay more life than you have).
     * The cap is computed at cast-enumeration time; the only forced minimum is [minCount] (default 0
     * — the caster may always declare X = 0).
     *
     * On a card whose mana cost has an `{X}` too (Bond of Agony), both are the one X the caster
     * announces (CR 107.3a, 107.3i): it is capped by the mana *and* the life they can pay.
     * Cast without paying that mana cost, X is 0 and no life is paid (CR 107.3b).
     *
     * @property minCount Minimum X (default 0 — caster may always declare X = 0)
     */
    @SerialName("PayXLife")
    @Serializable
    data class PayXLife(
        val minCount: Int = 0
    ) : AdditionalCost {
        override val description: String = "Pay X life"
    }

    /**
     * Have other players gain life as the cost — "rather than pay this spell's mana cost, you may
     * have **an opponent** gain 3 life" (Invigorate) or "… have **each other player** gain 6 life"
     * (Reverent Silence). Only ever printed as the non-mana half of a [SelfAlternativeCost].
     *
     * With [eachOtherPlayer] false the caster names one opponent as the cost is paid (CR 601.2h); the
     * engine offers one cast per opponent who could gain life, and the pick travels in
     * [AdditionalCostPayment.lifeGainRecipient]. A player who *can't* gain life can't be made to gain
     * it to pay, but one whose gain would be *replaced* (Sulfuric Vortex) still can — the cost's
     * action is then replaced like any other life gain (Invigorate ruling, 2020-08-07).
     *
     * @property amount Life each recipient gains
     * @property eachOtherPlayer Every other player gains [amount], rather than one opponent of the
     *           caster's choice
     */
    @SerialName("OthersGainLife")
    @Serializable
    data class OthersGainLife(
        val amount: Int,
        val eachOtherPlayer: Boolean = false
    ) : AdditionalCost {
        override val description: String =
            if (eachOtherPlayer) "Have each other player gain $amount life" else "Have an opponent gain $amount life"
    }

    /**
     * Pay life equal to the mana value of the spell being cast. Auto-paid (no player choice).
     * Used as the substitute cost in "pay life equal to its mana value rather than pay its
     * mana cost" permissions — Valgavoth, Terror Eater (paired with a play-from-exile grant
     * whose mana cost is waived), and Bolas's Citadel-style effects. The amount is computed at
     * cast time from the cast card's [com.wingedsheep.sdk.model.CardDefinition] mana value.
     */
    @SerialName("PayLifeEqualToManaValueOfSpell")
    @Serializable
    data object PayLifeEqualToManaValueOfSpell : AdditionalCost {
        override val description: String = "pay life equal to its mana value"
    }

    /**
     * Blight N or pay additional mana: the caster must either put N -1/-1 counters on a creature
     * they control, or pay extra mana on top of the spell's base mana cost.
     * Used by Lorwyn Eclipsed cards (e.g., Wild Unraveling).
     *
     * The enumerator produces two legal actions: one for the blight path (base cost + creature selection)
     * and one for the pay path (base cost + [alternativeManaCost]).
     *
     * Its own type rather than an [OrPay] leg because there is no standalone blight [AdditionalCost]
     * for [OrPay] to wrap: blighting places counters on a chosen creature and exposes the amount to
     * the spell's effects (`ChoiceSlot.BLIGHT_AMOUNT`), and only ever appears as this or-pay shape
     * and as [BlightVariable]. Give it one and this collapses into [OrPay] too.
     *
     * @property blightAmount Number of -1/-1 counters to place
     * @property alternativeManaCost Extra mana to pay instead of blighting (e.g., "{1}")
     */
    @SerialName("BlightOrPay")
    @Serializable
    data class BlightOrPay(
        val blightAmount: Int,
        val alternativeManaCost: String
    ) : AdditionalCost {
        override val description: String =
            if (alternativeManaCost.isBlank()) "you may blight $blightAmount"
            else "Blight $blightAmount or pay $alternativeManaCost"
    }

    /**
     * Behold: choose a matching permanent you control or reveal a matching card from your hand.
     * Used by Lorwyn Eclipsed cards.
     *
     * Stores the chosen card IDs in [AdditionalCostPayment.beheldCards] and populates
     * pipeline storage under [storeAs] so downstream costs (e.g., [ExileFromStorage])
     * or effects can reference them.
     *
     * @property filter Which cards/permanents can be beheld (e.g., Elf, Kithkin, Goblin)
     * @property count Number of cards to behold
     * @property storeAs Pipeline storage key for the chosen cards
     */
    @SerialName("Behold")
    @Serializable
    data class Behold(
        val filter: GameObjectFilter = GameObjectFilter.Any,
        val count: Int = 1,
        val storeAs: String = "beheld"
    ) : AdditionalCost {
        override val description: String = buildString {
            append("Behold ")
            if (count == 1) {
                val filterDesc = filter.description
                val article = if (filterDesc.firstOrNull()?.lowercase() in listOf("a", "e", "i", "o", "u")) "an" else "a"
                append("$article ")
                append(filterDesc)
            } else {
                append("$count ")
                append(filter.description)
                append("s")
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * Pay [cost], **or** pay [alternativeManaCost] on top of the spell's mana cost — the whole
     * "do X or pay {N}" shape, parameterized by the cost on the non-mana leg. One type covers every
     * printed variant: Louisoix's Sacrifice ("sacrifice a legendary creature or pay {2}"), Pumpkin
     * Bombardment ("discard a card or pay {2}"), Soaring Stoneglider ("exile two cards from your
     * graveyard or pay {1}{W}") and Lys Alana Dignitary ("behold an Elf or pay {2}") differ only in
     * which cost sits on that leg.
     *
     * The enumerator produces up to two legal actions: the **leg path** (base cost + [cost]'s
     * ordinary selection prompt — the same picker that cost uses on its own, so no new client UI)
     * and the **pay path** (base cost + [alternativeManaCost] folded in). The leg path is offered
     * only when the board actually affords it — with nothing to sacrifice / discard / exile /
     * behold, only the pay path is castable. The pay path is always available, so the cost as a
     * whole is always payable.
     *
     * Which leg the caster took is recovered at payment time from **which
     * [AdditionalCostPayment] field the client populated** — the same disambiguation [Choice] uses.
     * Two consequences:
     *
     *  - [cost] must be a *selection-carrying* cost, i.e. one whose payment lands in its own field:
     *    [Behold], or an [Atom] over [CostAtom.Sacrifice], [CostAtom.Discard], [CostAtom.ExileFrom],
     *    [CostAtom.TapPermanents], [CostAtom.ReturnToHand], [CostAtom.RevealFromHand]. Costs that are auto-paid with no
     *    selection ([CostAtom.PayLife], [CostAtom.Mill]) leave no trace to read the choice from, so
     *    they can't sit on this leg.
     *  - Don't pair it on one card with another additional cost that consumes the *same* payment
     *    field (e.g. a mandatory discard cost alongside a "discard a card or pay {2}") — the two
     *    would be indistinguishable.
     *
     * Once the leg is known, it is paid through [cost]'s own ordinary machinery (`CastSpellHandler`
     * reduces this to plain `cost`), so validation, payment, LKI snapshots, behold's pipeline
     * storage and the turn's discard tracking (CR 701.8) all behave exactly as for that cost
     * standing alone.
     *
     * @property cost The non-mana leg — what the caster pays instead of the extra mana.
     * @property alternativeManaCost Extra mana to pay instead of [cost] (e.g. "{2}", "{1}{W}").
     */
    @SerialName("OrPay")
    @Serializable
    data class OrPay(
        val cost: AdditionalCost,
        val alternativeManaCost: String,
    ) : AdditionalCost {
        // Both Atom and Behold already lead with a capital, as additional-cost clauses do.
        override val description: String get() = "${cost.description} or pay $alternativeManaCost"

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newCost = cost.applyTextReplacement(replacer)
            return if (newCost !== cost) copy(cost = newCost) else this
        }
    }

    /**
     * Exile cards from a named pipeline collection and optionally link them to the
     * source spell/permanent via LinkedExileComponent.
     *
     * General-purpose: consumes whatever a preceding cost stored under [from].
     * Example: Behold stores as "beheld", then ExileFromStorage("beheld") exiles those cards.
     *
     * @property from Pipeline storage key to read card IDs from
     * @property linkToSource Whether to add LinkedExileComponent (for LTB return patterns)
     */
    @SerialName("ExileFromStorage")
    @Serializable
    data class ExileFromStorage(
        val from: String,
        val linkToSource: Boolean = false
    ) : AdditionalCost {
        override val description: String = "Exile the chosen card"
    }

    /**
     * A composite additional cost that groups multiple atomic costs into a single logical cost.
     * The engine processes the steps in order, with pipeline storage flowing between them.
     *
     * Example: "behold an Elf and exile it" is [Behold] + [ExileFromStorage] composed together.
     */
    @SerialName("Composite")
    @Serializable
    data class Composite(
        val steps: List<AdditionalCost>
    ) : AdditionalCost {
        override val description: String = steps.joinToString(", ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            val newSteps = steps.applyTextReplacement(replacer)
            return if (newSteps !== steps) copy(steps = newSteps) else this
        }
    }

    /**
     * Choose one entity from any of the zones declared in [zoneFilters], applying
     * the matching filter for that zone, without moving it. The chosen entity ID
     * is recorded in [AdditionalCostPayment.beheldCards] and surfaced to the
     * resolution context under [storeAs] via the spell's pipeline storage.
     * Downstream effects can reference the chosen entity via
     * [com.wingedsheep.sdk.scripting.targets.EffectTarget.PipelineTarget].
     *
     * This is the silent sibling of [Behold]: same general shape (filter the
     * candidates, record one pick under a `storeAs` key) but **no reveal
     * semantics** for hand-zone choices, and the caller decides which zones to
     * search and which filter applies in each zone. Use it for cost shapes like
     * "choose a creature you control or a warped creature card you own in
     * exile" (Close Encounter, CR 702.185b), where Behold's hand-reveal
     * baggage doesn't apply and the per-zone filters differ.
     *
     * Per-zone iteration already restricts to the caster's slice of each zone
     * (`getBattlefieldControlledBy(playerId)` for the battlefield, `ZoneKey(playerId, zone)`
     * for hidden / card zones), so the filters don't need to redundantly assert
     * "you control" / "you own".
     *
     * @property zoneFilters Map from each zone to search to the filter that
     *   gates candidates from that zone. An empty map means there are no
     *   valid choices (the cost is unpayable).
     * @property storeAs Pipeline-storage key under which the chosen entity ID
     *   is exposed at resolution time.
     * @property captureSnapshot When true and the chosen entity is on the
     *   battlefield at cost-pay time, capture a [EntitySnapshot] so power /
     *   toughness / subtypes / controller can still be read after the entity
     *   leaves between cost-pay and resolution (Rule 113.7a; ruling on Close
     *   Encounter).
     */
    @SerialName("ChooseEntity")
    @Serializable
    data class ChooseEntity(
        val zoneFilters: Map<Zone, GameObjectFilter> =
            mapOf(Zone.BATTLEFIELD to GameObjectFilter.Any),
        val storeAs: String = "chosen",
        val captureSnapshot: Boolean = false,
        /**
         * Override the auto-generated player-facing description. Cross-zone
         * unions often have naturalized oracle text ("a creature you control
         * or a warped creature card you own in exile") that the
         * filter-description machinery can't reconstruct from
         * [zoneFilters] alone — pass the oracle wording verbatim here.
         */
        val descriptionOverride: String? = null,
    ) : AdditionalCost {
        override val description: String = descriptionOverride ?: buildString {
            append("choose ")
            val parts = zoneFilters.entries.map { (_, filter) ->
                val filterDesc = filter.description
                val article = if (filterDesc.firstOrNull()?.lowercase() in listOf("a", "e", "i", "o", "u")) "an" else "a"
                "$article $filterDesc"
            }
            append(parts.joinToString(" or "))
        }

        override fun applyTextReplacement(replacer: TextReplacer): AdditionalCost {
            var changed = false
            val replaced = zoneFilters.mapValues { (_, filter) ->
                val new = filter.applyTextReplacement(replacer)
                if (new !== filter) changed = true
                new
            }
            return if (changed) copy(zoneFilters = replaced) else this
        }
    }
}

/** What [AdditionalCost.VariableCards] does with each card the caster chooses. */
@Serializable
enum class CardCostAction { EXILE, DISCARD }

/**
 * Zones that cards can be exiled from as an additional cost.
 */
@Serializable
enum class CostZone(val description: String) {
    HAND("hand"),
    GRAVEYARD("graveyard"),
    LIBRARY("library"),
    BATTLEFIELD("battlefield");

    /** The engine [Zone] this cost-zone maps to. */
    fun toZone(): Zone = when (this) {
        HAND -> Zone.HAND
        GRAVEYARD -> Zone.GRAVEYARD
        LIBRARY -> Zone.LIBRARY
        BATTLEFIELD -> Zone.BATTLEFIELD
    }
}

/**
 * Represents the payment of additional costs.
 * This is included in the cast spell action to record what was paid.
 */
@Serializable
data class AdditionalCostPayment(
    /** Permanents that were sacrificed */
    val sacrificedPermanents: List<EntityId> = emptyList(),

    /** Cards that were discarded */
    val discardedCards: List<EntityId> = emptyList(),

    /** Life that was paid */
    val lifePaid: Int = 0,

    /** Cards that were exiled */
    val exiledCards: List<EntityId> = emptyList(),

    /**
     * Permanents chosen for a [com.wingedsheep.sdk.scripting.costs.CostAtom.VariablePermanents]
     * variable-count cost — "exile/sacrifice **one or more** [filter] you control".
     *
     * Its own channel rather than [exiledCards] / [sacrificedPermanents] because the count is the
     * payer's choice (CR 601.2b) and the same ability may also carry a fixed-count sacrifice or
     * exile cost: mixing them into one list would make "which permanents paid which leg" ambiguous.
     * The engine derives the ability's X from this list — its size, or the total mana value of its
     * members, per the atom's `xMeasure`.
     *
     * `null` means the payer hasn't chosen yet, so an activation pauses to ask; an empty list is the
     * answer "none", legal for an "any number of" cost (minCount 0). Without the distinction a
     * zero pick read back as "not chosen" and re-raised the same prompt forever.
     */
    val variableCostPermanents: List<EntityId>? = null,

    /** Cards chosen via Behold (from battlefield or hand) */
    val beheldCards: List<EntityId> = emptyList(),

    /**
     * Cards revealed from hand for a [com.wingedsheep.sdk.scripting.costs.CostAtom.RevealFromHand]
     * cost — "reveal an Elf card from your hand" (Wren's Run Vanquisher).
     *
     * Its own channel rather than [beheldCards] because behold is the strictly *wider* action:
     * CR 701.4a defines "behold a [quality]" as "reveal a [quality] card from your hand **or**
     * choose a [quality] permanent you control", so a behold payment can be a battlefield
     * permanent and a reveal payment never can. Sharing the field would let a caster satisfy a
     * hand-only reveal cost with a permanent, and would make the two indistinguishable on the
     * [AdditionalCost.OrPay] leg, whose whole disambiguation is which field the client populated.
     *
     * The cards stay in hand (CR 701.20b — revealing doesn't move a card), so paying emits a
     * `CardsRevealedEvent` and changes no zone.
     */
    val revealedCards: List<EntityId> = emptyList(),

    /**
     * Cards chosen for [com.wingedsheep.sdk.scripting.costs.CostAtom.PutOnLibrary], in placement
     * order. The last card goes on the indicated end of the library.
     */
    val cardsPutOnLibrary: List<EntityId> = emptyList(),

    /** Permanents that were tapped */
    val tappedPermanents: List<EntityId> = emptyList(),

    /** Permanents that were returned to hand */
    val bouncedPermanents: List<EntityId> = emptyList(),

    /** Creature that received -1/-1 counters via Blight */
    val blightTargets: List<EntityId> = emptyList(),

    /**
     * The permanent chosen to take the counters of a
     * [com.wingedsheep.sdk.scripting.costs.CostAtom.PutCountersOnPermanent] spell cost — "put a
     * -1/-1 counter on a creature you control" (Lethal Sting). Its own channel rather than
     * [blightTargets]: blight is a keyword action a later "if the blight cost was paid" reads, and
     * this cost is not blight even when it places the same counter.
     */
    val counterPlacementTargets: List<EntityId> = emptyList(),

    /**
     * X chosen for [AdditionalCost.BlightVariable] — the number of -1/-1
     * counters placed on [blightTargets] (singular target). Zero when no
     * variable-blight cost is in play, or when the player chose X = 0.
     */
    val blightAmount: Int = 0,

    /**
     * X chosen for [AdditionalCost.PayXLife] — the amount of life paid as the cost.
     * Zero when no pay-X-life cost is in play, or when the player chose X = 0. A spell with an `{X}`
     * in its mana cost announces that X once, with the cast, and pays it from there: this may stay 0.
     */
    val payXLifeAmount: Int = 0,

    /**
     * Distributed counter removals for costs where each entry removes [count]
     * counters of `counterType` from `entityId`. The engine validates that the sum
     * matches the cost's totalCount and that each creature has enough of each type.
     */
    val distributedCounterRemovals: List<DistributedCounterRemoval> = emptyList(),

    /**
     * The opponent the caster named to gain life for an [AdditionalCost.OthersGainLife] "an
     * opponent gains N life" cost. Pre-filled on each per-opponent cast the engine offers; `null`
     * is accepted only when exactly one opponent could gain the life.
     */
    val lifeGainRecipient: EntityId? = null,

    /**
     * How many cards a [com.wingedsheep.sdk.scripting.costs.CostAtom.Mill] cost mills, chosen by the
     * payer when the order of the mill replacements that apply to them changes the count (a doubler
     * next to a "+4", CR 616.1). `null` when there was no order to choose; the engine accepts only a
     * count some order actually produces.
     */
    val millCount: Int? = null,

    /** Payment counts in ability order for a spell with three or more instances of replicate. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val replicatePayments: List<Int> = emptyList(),
) {
    /** Check if any costs were paid */
    val isEmpty: Boolean
        get() = sacrificedPermanents.isEmpty() &&
                discardedCards.isEmpty() &&
                lifePaid == 0 &&
                exiledCards.isEmpty() &&
                variableCostPermanents.isNullOrEmpty() &&
                beheldCards.isEmpty() &&
                revealedCards.isEmpty() &&
                cardsPutOnLibrary.isEmpty() &&
                tappedPermanents.isEmpty() &&
                bouncedPermanents.isEmpty() &&
                blightTargets.isEmpty() &&
                counterPlacementTargets.isEmpty() &&
                blightAmount == 0 &&
                payXLifeAmount == 0 &&
                distributedCounterRemovals.isEmpty() &&
                lifeGainRecipient == null &&
                replicatePayments.isEmpty()

    companion object {
        val NONE = AdditionalCostPayment()
    }
}

/**
 * A single removal entry for distributed counter-removal costs.
 * Remove [count] counters of [counterType] from [entityId].
 *
 * `counterType` is the printed spelling ([CounterType.printed] — `"+1/+1"`, `"stun"`), the same
 * string keys the client is offered in `CounterRemovalCreatureInfo.availableCountersByType` and
 * echoes back here. The engine reads it back with [CounterType.of] when paying the cost.
 */
@Serializable
data class DistributedCounterRemoval(
    val entityId: EntityId,
    val counterType: String,
    val count: Int
)

