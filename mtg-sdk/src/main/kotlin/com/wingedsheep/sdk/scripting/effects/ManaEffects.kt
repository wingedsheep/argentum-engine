package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Mana Effects
// =============================================================================

/**
 * Non-optional mana payment during resolution.
 * Auto-taps lands and deducts the cost from the controller's mana pool.
 *
 * @property waterbend When true this is a **waterbend** payment (Avatar: The Last Airbender):
 *   while paying the generic portion the payer may tap their untapped artifacts and creatures to
 *   help, each paying {1} (the shared waterbend tap-to-help path). Only meaningful as the cost of
 *   a [Gate.MayPay] resolved during resolution — e.g. "discard a card unless you waterbend {2}"
 *   ([com.wingedsheep.sdk.dsl.Effects.UnlessYouWaterbend]) — where the gated executor surfaces a
 *   tap-to-help mana-source decision and routes payment through the shared waterbend machinery.
 *   Defaults to false (an ordinary mana payment; auto-tap only). Waterbend is generic-only, so the
 *   flagged cost should carry no colored pips.
 */
@SerialName("PayManaCost")
@Serializable
data class PayManaCostEffect(
    val cost: ManaCost,
    val waterbend: Boolean = false,
    val manaCostOf: EffectTarget? = null,
    val genericReduction: Int = 0,
) : Effect {
    override val description: String = when {
        manaCostOf != null -> "Pay its mana cost" + if (genericReduction > 0) " reduced by {$genericReduction}" else ""
        waterbend -> "Waterbend $cost"
        else -> "Pay $cost"
    }
}

/**
 * Non-optional payment of [costPerUnit] a *dynamically computed* number of times during resolution —
 * the dynamic, payer-parametric twin of [PayManaCostEffect].
 *
 * [amount] is evaluated at resolution and multiplies [costPerUnit] ({1} by default, so generic mana), which is auto-tapped
 * and deducted from [payer]'s pool. This is the building block for "pay {N} for each X" templating:
 * compose it with a pipeline selection and read the selection size, e.g.
 * `PayDynamicManaCostEffect(DynamicAmount.Multiply(DynamicAmount.VariableReference("chosen_count"), 4),
 * Player.TriggeringPlayer)` for "pay {4} for each creature chosen this way", paid by the player whose
 * upkeep it is. An evaluated amount of 0 pays nothing and succeeds.
 *
 * Unlike [PayManaCostEffect] (which always pays from the resolving ability's controller), [payer] lets
 * a *different* player foot the bill — the common shape for each-player triggers ("that player may
 * pay ..."). When wrapped in a [Gate.MayPay], pair it with a matching `decisionMaker` so the same
 * player is prompted and charged.
 *
 * @property amount How many times [costPerUnit] is paid, computed at resolution.
 * @property payer Who pays. Defaults to the controller ([Player.You]); use [Player.TriggeringPlayer]
 *   etc. for cross-player payments.
 */
@SerialName("PayDynamicManaCost")
@Serializable
data class PayDynamicManaCostEffect(
    val amount: DynamicAmount,
    val payer: com.wingedsheep.sdk.scripting.references.Player =
        com.wingedsheep.sdk.scripting.references.Player.You,
    /**
     * The mana paid for each unit of [amount], all in one payment: `{1}` for a generic amount,
     * `{G}` for "pay {G} for each wind counter" (Cyclone), `{U}{R}` for a mixed cumulative upkeep
     * (Firestorm Hellkite).
     */
    val costPerUnit: ManaCost = GENERIC_UNIT,
    /** Identifies the payment to mana with a restricted use, including on a granted trigger. */
    val cumulativeUpkeep: Boolean = false,
    /**
     * One or two colors a payoff counts ("for each {B} or {R} spent this way", Balduvian Fallen).
     * Under a [Gate.MayPay] the payer picks which sources to tap, and generic mana is paid with
     * these colors first wherever the engine picks: from floating mana, on auto-pay, or for a
     * source that makes several colors.
     */
    val rewardedColors: Set<com.wingedsheep.sdk.core.Color> = emptySet()
) : Effect {
    init {
        require(rewardedColors.size <= 2) { "PayDynamicManaCost rewards at most two colors" }
    }

    override val description: String =
        if (costPerUnit == GENERIC_UNIT) "Pay {${amount.description}}"
        else "Pay $costPerUnit for each (${amount.description})"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }

    companion object {
        /** `{1}` — the unit of an ordinary generic payment. */
        val GENERIC_UNIT: ManaCost = ManaCost.parse("{1}")
    }
}

/**
 * "Pay [cost] up to [maxTimes] times" / "…any number of times" — a **repeatable** optional mana
 * payment made during resolution, whose payoff scales with *how many times* it was paid
 * (Hawkeye, Master Marksman; Tranquil Frillback; the Innistrad Adversary cycle).
 *
 * The payer names a number of repetitions and pays `cost` that many times in one go — one payment,
 * and (CR 603.12a) one reflexive trigger, not one per repetition. The cap is the smaller of
 * [maxTimes] and how many repetitions they can actually afford, computed color-aware from `cost * n`
 * through the same auto-tap predicate the payment itself uses — so the prompt never offers a count
 * the payment would then fail on. Paying is not optional *within* this effect: the number is
 * chosen from `1..cap`, and the effect **fails** when the payer cannot afford a single repetition.
 * The decline path belongs to the wrapper:
 *
 *  - `ReflexiveTriggerEffect(action = this, optional = true, reflexiveEffect = …)` — "you **may**
 *    pay {1} up to three times. **When you do**, …" (CR 603.12). The yes/no is the decline, the
 *    number chooser is the count, and the reflexive half never triggers when either is refused.
 *  - `GatedEffect(Gate.MayPay(this), then = …)` for the "if you do" templating.
 *
 * The number of repetitions is written into the resolution pipeline under [storeCountAs], read
 * back with `DynamicAmount.VariableReference` ([com.wingedsheep.sdk.dsl.DynamicAmounts.timesPaid]).
 * A stored *number* rather than an X value, because an effect result carries no X channel: a
 * sub-effect can hand its outputs back up as collections, stored numbers and chosen values, and
 * that is the whole list — there is no way for this effect to *write* an X that the reflexive
 * ability would later read. (A trigger's own `xValue` does survive the CR 603.12 round-trip; it
 * rides the carried trigger context. It just isn't something a sub-effect can set.) Feeding the
 * stored number to a modal's [ModalEffect.dynamicChooseCount] is the "choose up to **that many** —"
 * payoff.
 *
 * Distinct from [Gate.MayPayX], which is one *variable-size* generic payment binding X (no cap, no
 * repeat unit; coloured pips only in its once-paid `additionalManaCost`): here the unit cost is fixed and repeated, so `{G}` three times
 * costs `{G}{G}{G}` and cannot be paid with three colorless.
 *
 * @property cost One repetition's cost. Repeated with `ManaCost.times`, so colored pips repeat too.
 * @property maxTimes Cap on repetitions; `null` is the uncapped "any number of times" wording.
 * @property storeCountAs Pipeline variable the repetition count is written to.
 */
@SerialName("PayManaCostRepeatedly")
@Serializable
data class PayManaCostRepeatedlyEffect(
    val cost: ManaCost,
    val maxTimes: Int? = null,
    val storeCountAs: String = TIMES_PAID
) : Effect {
    init {
        require(maxTimes == null || maxTimes >= 1) {
            "maxTimes must be at least 1 when set, was $maxTimes"
        }
    }

    override val description: String = buildString {
        append("Pay $cost ")
        append(
            if (maxTimes == null) "any number of times"
            else "up to ${com.wingedsheep.sdk.scripting.util.numberToWord(maxTimes)} times"
        )
    }

    companion object {
        /** Default [storeCountAs] name — the count of repetitions actually paid. */
        const val TIMES_PAID: String = "times_paid"
    }
}

/**
 * Add mana effect.
 * "Add {G}" or "Add {R}{R}" or "Add {R} for each Goblin on the battlefield."
 *
 * Supports both fixed and dynamic amounts via [DynamicAmount].
 */
@SerialName("AddMana")
@Serializable
data class AddManaEffect(
    val color: Color,
    val amount: DynamicAmount = DynamicAmount.Fixed(1),
    val restriction: ManaRestriction? = null,
    /**
     * When this mana leaves the pool. [ManaExpiry.END_OF_TURN] (the default) is ordinary
     * mana; [ManaExpiry.END_OF_COMBAT] is firebending-style mana that the pool keeps through
     * combat and discards when combat ends; [ManaExpiry.KEPT_UNTIL_END_OF_TURN] survives every
     * step/phase boundary this turn (Brazen Collector).
     */
    val expiry: ManaExpiry = ManaExpiry.END_OF_TURN,
    /**
     * Side-effects attached to the produced mana — what happens to the *spell* this mana is
     * eventually spent on (Pyromancer's Goggles: "When that mana is spent to cast a red instant or
     * sorcery spell, copy that spell"). When non-empty, the mana is stored as restricted-mana
     * entries so the rider set survives in the pool; with [restriction] null,
     * [ManaRestriction.AnySpend] is used as a no-op marker so the mana still spends on anything.
     * Mirrors [AddManaOfChoiceEffect.riders].
     */
    val riders: Set<ManaSpellRider> = emptySet()
) : Effect {
    constructor(color: Color, amount: Int, restriction: ManaRestriction? = null, expiry: ManaExpiry = ManaExpiry.END_OF_TURN) :
        this(color, DynamicAmount.Fixed(amount), restriction, expiry)

    override val description: String = buildString {
        append(when (val a = amount) {
            is DynamicAmount.Fixed -> "Add ${"{${color.symbol}}".repeat(a.amount)}"
            else -> "Add an amount of {${color.symbol}} equal to ${a.description}"
        })
        if (restriction != null) append(". ${restriction.description}")
        when (expiry) {
            ManaExpiry.END_OF_COMBAT -> append(". Until end of combat, you don't lose this mana as steps and phases end")
            ManaExpiry.KEPT_UNTIL_END_OF_TURN -> append(". Until end of turn, you don't lose this mana as steps and phases end")
            ManaExpiry.END_OF_TURN -> Unit
        }
        for (rider in riders) append(". ${rider.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        val newRiders = riders.mapTo(linkedSetOf()) { it.applyTextReplacement(replacer) }
        return if (newAmount === amount && newRestriction === restriction && newRiders == riders) this
        else copy(amount = newAmount, restriction = newRestriction, riders = newRiders)
    }
}

/**
 * Add colorless mana effect.
 * "Add {C}{C}" or "Add an amount of {C} equal to..."
 *
 * Supports both fixed and dynamic amounts via [DynamicAmount].
 */
@SerialName("AddColorlessMana")
@Serializable
data class AddColorlessManaEffect(
    val amount: DynamicAmount,
    val restriction: ManaRestriction? = null,
    /**
     * Side-effects attached to the produced mana — what happens to the *spell* this mana is
     * eventually spent on (Boseiju, Who Shelters All: "If that mana is spent on an instant or
     * sorcery spell, that spell can't be countered"). Mirrors [AddManaEffect.riders]: when
     * non-empty the mana is stored as colorless restricted-mana entries so the riders survive in
     * the pool, under [ManaRestriction.AnySpend] when [restriction] is null.
     */
    val riders: Set<ManaSpellRider> = emptySet(),
    /** When the produced mana expires, independently of its spending restriction and riders. */
    val expiry: ManaExpiry = ManaExpiry.END_OF_TURN,
    val recipient: EffectTarget = EffectTarget.Controller
) : Effect {
    constructor(amount: Int, restriction: ManaRestriction? = null, expiry: ManaExpiry = ManaExpiry.END_OF_TURN) :
        this(DynamicAmount.Fixed(amount), restriction, expiry = expiry)

    override val description: String = buildString {
        append(when (val a = amount) {
            is DynamicAmount.Fixed -> "Add ${"{C}".repeat(a.amount)}"
            else -> "Add an amount of {C} equal to ${a.description}"
        })
        if (restriction != null) append(". ${restriction.description}")
        when (expiry) {
            ManaExpiry.END_OF_COMBAT -> append(". Until end of combat, you don't lose this mana as steps and phases end")
            ManaExpiry.KEPT_UNTIL_END_OF_TURN -> append(". Until end of turn, you don't lose this mana as steps and phases end")
            ManaExpiry.END_OF_TURN -> Unit
        }
        for (rider in riders) append(". ${rider.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        val newRiders = riders.mapTo(linkedSetOf()) { it.applyTextReplacement(replacer) }
        return if (newAmount === amount && newRestriction === restriction && newRiders == riders) this
        else copy(amount = newAmount, restriction = newRestriction, riders = newRiders)
    }
}

/**
 * Add mana of a color the player chooses from a [ManaColorSet] resolved at resolution time.
 *
 * This is the atomic "add mana of a constrained-choice color" primitive — it replaces a
 * family of older monolithic effects (AnyColor, CommanderIdentity, AmongPermanents,
 * LandsCouldProduce, SourceChosenColor) with one effect composed from a [ManaColorSet]
 * and a [DynamicAmount].
 *
 * Resolution:
 *   1. The engine resolves [colorSet] to a concrete `Set<Color>`. If empty, no mana
 *      is produced.
 *   2. If the resolved set has exactly one color, that color is used directly.
 *   3. Otherwise, the engine reads `EffectContext.manaColorChoice` (set by activated
 *      mana abilities when the player picked at activation time) or
 *      `EffectContext.chosenColor` (set by a wrapping `ChooseColorThenEffect`). If
 *      neither is present, the engine pauses for a `ChooseManaColorContinuation`.
 *   4. The chosen color is added to [recipient]'s mana pool [amount] times.
 *
 * Example bindings:
 *   - "Add one mana of any color" → `AddManaOfChoiceEffect(ManaColorSet.AnyColor)`
 *   - Command Tower → `AddManaOfChoiceEffect(ManaColorSet.CommanderIdentity)`
 *   - Mox Amber → `AddManaOfChoiceEffect(ManaColorSet.AmongPermanents(filter))`
 *   - Fellwar Stone → `AddManaOfChoiceEffect(ManaColorSet.LandsCouldProduce(OPPONENTS))`
 *   - Uncharted Haven → `AddManaOfChoiceEffect(ManaColorSet.SourceChosenColor)`
 *   - Radiant Lotus → `AddManaOfChoiceEffect(..., recipient = EffectTarget.ContextTarget(0))`
 */
@SerialName("AddManaOfChoice")
@Serializable
data class AddManaOfChoiceEffect(
    val colorSet: ManaColorSet = ManaColorSet.AnyColor,
    val amount: DynamicAmount = DynamicAmount.Fixed(1),
    val restriction: ManaRestriction? = null,
    /**
     * Side-effects attached to the produced mana. When non-empty, the mana is stored
     * as restricted-mana entries so the rider set is preserved through the pool;
     * if [restriction] is null, [ManaRestriction.AnySpend] is used as a no-op marker
     * (the mana remains spendable on anything).
     */
    val riders: Set<ManaSpellRider> = emptySet(),
    /**
     * Whose pool the mana lands in. Defaults to the ability's controller — the only shape a *mana
     * ability* can have (CR 605.1a), and what every land/rock produces. Point it at a player
     * reference or a chosen target for "**target player** adds …" (Radiant Lotus), which is by
     * definition not a mana ability because it targets.
     *
     * The *color* is still chosen by the ability's controller, not by the recipient: "Choose a
     * color. Target player adds three mana of the chosen color …" names no other chooser, so the
     * choice falls to the controller (CR 608.2). Only the pool the mana is added to moves —
     * unless [colorChosenByRecipient] hands the choice over too.
     *
     * A non-targeting recipient keeps a mana ability a mana ability: Spectral Searchlight's
     * "Choose a player. That player adds one mana of any color they choose" points this at a
     * player picked mid-resolution (`EffectTarget.PipelineTarget`).
     */
    val recipient: EffectTarget = EffectTarget.Controller,
    /**
     * When `true`, the [recipient] — not the ability's controller — chooses the color: "that player
     * adds one mana of any color **they choose**" (Spectral Searchlight). The choice is then made
     * at resolution by the recipient, never pre-supplied at activation, so an activation-time
     * `manaColorChoice` is ignored for such an ability. Irrelevant while [recipient] is the
     * controller (the same player chooses either way).
     */
    val colorChosenByRecipient: Boolean = false,
    /**
     * The mana added instead of the chosen color, once that choice has settled the amount (Nykthos under
     * Hall of Gemstone or Ritual of Subdual). Set by a mana replacement, never by a card.
     */
    val output: ManaSymbol? = null,
    val expiry: ManaExpiry = ManaExpiry.END_OF_TURN,
) : Effect {
    constructor(colorSet: ManaColorSet, amount: Int, restriction: ManaRestriction? = null) :
        this(colorSet, DynamicAmount.Fixed(amount), restriction)

    override val description: String = buildString {
        val amountText = when (val a = amount) {
            is DynamicAmount.Fixed -> if (a.amount == 1) "one mana of" else "${a.amount} mana of"
            else -> "${a.description} mana of"
        }
        if (recipient == EffectTarget.Controller) append("Add $amountText ${colorSet.description}")
        else append("${recipient.description} adds $amountText ${colorSet.description}")
        if (colorChosenByRecipient && recipient != EffectTarget.Controller) append(" they choose")
        if (restriction != null && restriction.description.isNotEmpty()) append(". ${restriction.description}")
        for (rider in riders) append(". ${rider.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount.applyTextReplacement(replacer)
        val newColorSet = colorSet.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        val newRiders = riders.mapTo(linkedSetOf()) { it.applyTextReplacement(replacer) }
        return if (newAmount === amount && newColorSet === colorSet && newRestriction === restriction &&
            newRiders == riders) this
        else copy(amount = newAmount, colorSet = newColorSet, restriction = newRestriction, riders = newRiders)
    }
}

/**
 * Add dynamic mana effect where the amount is determined at resolution time.
 * "Add X mana in any combination of {G} and/or {W}, where X is the number of other creatures you control."
 *
 * Distinct from [AddManaOfChoiceEffect]: this effect distributes the entire X total
 * across allowed colors per the player's choice (e.g., 2{G} + 1{W} for X=3), rather
 * than producing X copies of a single chosen color.
 *
 * @property amountSource What determines the amount of mana to add
 * @property allowedColors The colors of mana that can be produced (player chooses distribution)
 * @property expiry When the produced mana leaves the pool — [ManaExpiry.KEPT_UNTIL_END_OF_TURN] for
 *   "Until end of turn, you don't lose this mana as steps and phases end" (Klauth, Unrivaled Ancient).
 *   Mirrors [AddManaEffect.expiry].
 * @property differentColors "Add two mana of different colors" (Firemind Vessel, Guild Globe,
 *   Interplanar Beacon): every unit must be a different color from [allowedColors], so one
 *   resolution can never add two of the same color. The executor prompts pip-by-pip and drops each
 *   chosen color from the next prompt; the auto-payer treats the excess units as "any color not
 *   already made by this activation". Requires `amount <= allowedColors.size` to produce the full
 *   amount; any units past that are lost (no colors remain to choose).
 */
@SerialName("AddDynamicMana")
@Serializable
data class AddDynamicManaEffect(
    val amountSource: DynamicAmount,
    val allowedColors: Set<Color>,
    val restriction: ManaRestriction? = null,
    val expiry: ManaExpiry = ManaExpiry.END_OF_TURN,
    val differentColors: Boolean = false,
) : Effect {
    override val description: String = buildString {
        if (differentColors) {
            val amountText = (amountSource as? DynamicAmount.Fixed)?.let { com.wingedsheep.sdk.scripting.util.numberToWord(it.amount) }
                ?: amountSource.description
            append("Add $amountText mana of different colors")
            if (allowedColors.size < Color.entries.size) {
                append(" among ")
                append(allowedColors.sorted().joinToString(", ") { "{${it.symbol}}" })
            }
        } else {
            append("Add X mana in any combination of ")
            append(allowedColors.joinToString(" and/or ") { "{${it.symbol}}" })
            append(", where X is ${amountSource.description}")
        }
        if (restriction != null && restriction.description.isNotEmpty()) append(". ${restriction.description}")
        when (expiry) {
            ManaExpiry.END_OF_COMBAT -> append(". Until end of combat, you don't lose this mana as steps and phases end")
            ManaExpiry.KEPT_UNTIL_END_OF_TURN -> append(". Until end of turn, you don't lose this mana as steps and phases end")
            ManaExpiry.END_OF_TURN -> Unit
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amountSource.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        return if (newAmount !== amountSource || newRestriction !== restriction)
            copy(amountSource = newAmount, restriction = newRestriction) else this
    }
}

/**
 * "Until end of turn, you don't lose unspent [colors] mana as steps and phases end."
 *
 * The colour-filtered, single-player, turn-scoped counterpart of the permanent-static
 * [com.wingedsheep.sdk.scripting.PreventManaPoolEmptying] (Upwelling). Where that ability,
 * while its permanent is on the battlefield, stops *every* player from emptying *any* mana,
 * this one-shot effect protects only the resolving controller's mana of the named [colors]
 * for the rest of the turn — every other colour (and other players) empties as usual.
 *
 * Built for The Last Agni Kai's "Until end of turn, you don't lose unspent red mana as steps
 * and phases end" ([colors] = `{RED}`). The engine empties pools at end-of-turn cleanup, so the
 * retention manifests there: the retained colours survive that emptying once, then the turn-scoped
 * marker is cleared.
 *
 * "You don't lose *this* mana" is the added mana's own [ManaExpiry.KEPT_UNTIL_END_OF_TURN] instead.
 *
 * @property colors Mana colours the controller keeps through mana-pool emptying this turn. They are color words.
 */
@SerialName("RetainUnspentMana")
@Serializable
data class RetainUnspentManaEffect(
    val colors: Set<Color>
) : Effect {
    override val description: String = buildString {
        append("Until end of turn, you don't lose unspent ")
        append(colors.joinToString(" and ") { it.displayName.lowercase() })
        append(" mana as steps and phases end")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newColors = colors.replaceColorWords(replacer)
        return if (newColors != colors) copy(colors = newColors) else this
    }
}

/**
 * Add one mana of each color found among a set of game objects.
 * "{T}: For each color among permanents you control, add one mana of that color."
 *
 * At resolution, the executor takes the union of the objects' colors and adds one mana of
 * each color in that set (0–5 mana total). No player choice — all colors present produce
 * one mana each simultaneously. Which objects contribute colors is picked by [colorSource]:
 *  - [ManaColorSource.MatchingPermanents] (default): battlefield permanents matching
 *    [filter], colors read from projected state so recolor effects are honored.
 *  - [ManaColorSource.CraftedMaterials]: the exiled cards recorded on the source's
 *    `CraftedFromExiledComponent` (Sunbird Effigy's "for each color among the exiled cards
 *    used to craft this creature"); printed colors, [filter] is ignored.
 *
 * @property filter The filter to match permanents whose colors determine which manas are produced
 */
@SerialName("AddOneManaOfEachColorAmong")
@Serializable
data class AddOneManaOfEachColorAmongEffect(
    val filter: GameObjectFilter,
    val restriction: ManaRestriction? = null,
    val colorSource: ManaColorSource = ManaColorSource.MatchingPermanents
) : Effect {
    override val description: String = buildString {
        when (colorSource) {
            ManaColorSource.MatchingPermanents ->
                append("For each color among matching permanents, add one mana of that color")
            ManaColorSource.MilledSymbols ->
                append("For each colored mana symbol in the milled card's mana cost, add one mana of that color")
            ManaColorSource.CraftedMaterials ->
                append("For each color among the exiled cards used to craft this permanent, add one mana of that color")
        }
        if (restriction != null) append(". ${restriction.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newRestriction = restriction?.applyTextReplacement(replacer)
        return if (newFilter === filter && newRestriction === restriction) this
        else copy(filter = newFilter, restriction = newRestriction)
    }
}

/** Which objects contribute colors to [AddOneManaOfEachColorAmongEffect]. */
@Serializable
enum class ManaColorSource {
    /** Battlefield permanents matching the effect's filter (projected colors). */
    MatchingPermanents,

    /** The exiled cards used to craft the source (`CraftedFromExiledComponent`, printed colors). */
    CraftedMaterials,

    /** One unit per colored symbol in the card(s) milled for this activation, including repeated symbols. */
    MilledSymbols,
}

/**
 * Lose every unit of unspent mana, including restricted and combat-duration mana.
 *
 * [transferTo], when set, names the player who then adds exactly the mana lost this way
 * ("…loses all unspent mana and you add the mana lost this way", Drain Power). Each unit keeps its
 * colour, restriction, riders, expiry, snow mark and provenance; mana a replacement converted
 * instead of losing was never lost, so it doesn't move.
 */
@SerialName("LoseUnspentMana")
@Serializable
data class LoseUnspentManaEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val transferTo: EffectTarget? = null,
    /** Number of units actually lost after applying mana-retention replacements. */
    val storeAmountAs: String? = null
) : Effect {
    override val description: String = "${target.description} loses all unspent mana" +
        (transferTo?.let { ", and ${it.description} adds the mana lost this way" } ?: "")
}

/**
 * "<Its controller> activates a mana ability of [permanent]" — a mandatory activation made during
 * resolution; the mana ability resolves immediately, off the stack (CR 605.3b).
 *
 * The permanent's controller activates one of its mana abilities whose costs they can pay; if it has
 * none (a tapped land with only `{T}` abilities, a land with no mana ability), nothing happens. When
 * it has several, or one with a choice of colour or amount, the controller makes those choices.
 * Compose with `ForEachInCollection` for "activates a mana ability of each land they control"
 * (Drain Power).
 */
@SerialName("ActivateManaAbility")
@Serializable
data class ActivateManaAbilityEffect(
    val permanent: EffectTarget
) : Effect {
    override val description: String = "its controller activates a mana ability of ${permanent.description}"
}

/** Remember this activation's actual payment, optionally associated with a card just exiled. */
@SerialName("NoteManaSpent")
@Serializable
data class NoteManaSpentEffect(val linkedCard: String? = null) : Effect {
    override val description: String = "Note the type and amount of mana spent to pay this activation cost"
}

/**
 * Add the mana [NoteManaSpentEffect] last noted on this permanent. [justOne] adds a single mana of the
 * noted type instead of the whole payment (Jeweled Amulet), asking which when several were noted.
 */
@SerialName("AddNotedMana")
@Serializable
data class AddNotedManaEffect(val onlyToCastLinkedCard: Boolean = false, val justOne: Boolean = false) : Effect {
    override val description: String = (if (justOne) "Add one mana of this permanent's last noted type"
        else "Add this permanent's last noted type and amount of mana") +
        if (onlyToCastLinkedCard) ". Spend this mana only to cast the card exiled with it" else ""
}

/**
 * "Add mana equal to [of]'s mana cost" (Elemental Resonance): one unit of mana for everything in that
 * object's mana cost, colors included.
 *
 * Each symbol adds what the rules say it adds: a colored symbol its color, {C} one colorless, a generic
 * symbol that much colorless (CR 106.10), {S} one colorless (CR 106.11), a Phyrexian symbol its color
 * (CR 106.9). The effect's controller picks one half of each hybrid symbol as this resolves (CR 106.8), so
 * {2/W} is {W} or two colorless and {W/U}{W/U} any split of white and blue. {X} is 0 except on a spell on
 * the stack, where it is the announced number (CR 107.3a, 107.3g). An object without a mana cost — a land,
 * most tokens, a face-down permanent, the back of a transformed card — adds nothing.
 *
 * [of] is read as the object is when this resolves, copy effects included, or as it last existed if it has
 * left (CR 608.2h).
 *
 * Its own type because one resolution makes several kinds of mana in amounts, and with choices, that only
 * the object's cost knows: [AddManaEffect] and [AddManaOfChoiceEffect] each make one kind, and
 * [AddOneManaOfEachColorAmongEffect] adds only colored mana: its milled-symbols form reads repeated and
 * hybrid symbols, but drops generic, {C} and {S}, and reads the mill payment rather than an object.
 */
@SerialName("AddManaEqualToManaCost")
@Serializable
data class AddManaEqualToManaCostEffect(val of: EffectTarget.SingleEntity) : Effect {
    override val description: String = "Add mana equal to ${of.description}'s mana cost"
}
