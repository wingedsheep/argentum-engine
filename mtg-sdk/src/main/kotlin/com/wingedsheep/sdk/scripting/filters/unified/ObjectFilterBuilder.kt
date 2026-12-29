package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.ManaSymbolKind
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.predicates.BlockDirection
import com.wingedsheep.sdk.scripting.predicates.BlockHistoryWindow
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.predicates.CombatDeed
import com.wingedsheep.sdk.scripting.predicates.ControlMark
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.values.CardNumericProperty

/**
 * The one fluent builder surface for narrowing an object filter — "tapped", "you control",
 * "with flying", "mana value 3 or less".
 *
 * Implemented by [GameObjectFilter] itself and by the wrappers that carry one as their base —
 * [com.wingedsheep.sdk.scripting.filters.unified.TargetFilter] (adds a zone and target
 * exclusions) and [com.wingedsheep.sdk.scripting.filters.unified.GroupFilter] (adds a scope and
 * group exclusions) — so every builder reads the same on all three and returns the receiver's own
 * type: `TargetFilter.Creature.tapped()` is still a `TargetFilter`.
 *
 * Every builder here only *appends a predicate* to the wrapped [GameObjectFilter], through the
 * three primitives [withCardPredicate], [withStatePredicate] and [withControllerPredicate], which
 * in turn go through [mapObjectFilter]. Operations whose meaning depends on the wrapper — `and` /
 * `or` unions, `other()` (the wrapper's own "exclude the source"), zones and scopes — stay on the
 * type they belong to.
 *
 * Not serialized: this is authoring vocabulary only, and adds nothing to any card's compiled tree.
 */
interface ObjectFilterBuilder<out Self> {

    /** Rebuild the receiver with its underlying [GameObjectFilter] replaced by [transform]'s result. */
    fun mapObjectFilter(transform: (GameObjectFilter) -> GameObjectFilter): Self

    // =============================================================================
    // Fluent Builder Methods - Card Predicates
    // =============================================================================

    /** Add a color requirement. [fixedColor]: the card prints no word for it ([CardPredicate.HasColor.fixedColor]). */
    fun withColor(color: Color, fixedColor: Boolean = false) = withCardPredicate(CardPredicate.HasColor(color, fixedColor))

    /** Match any of the specified colors (OR logic) */
    fun withAnyColor(vararg colors: Color, fixedColor: Boolean = false) =
        withCardPredicate(CardPredicate.Or(colors.map { CardPredicate.HasColor(it, fixedColor) }))

    /** Exclude a color. [fixedColor]: as for [withColor]. */
    fun notColor(color: Color, fixedColor: Boolean = false) = withCardPredicate(CardPredicate.NotColor(color, fixedColor))

    /**
     * Match the color chosen during the current effect's resolution (e.g. via ChooseColorThen); in a
     * static ability or a prevention shield's source filter, the color the source chose as it entered.
     */
    fun withChosenColor() = withCardPredicate(CardPredicate.HasChosenColor)

    fun inDraftRecord(ability: com.wingedsheep.sdk.model.DraftAbility, field: com.wingedsheep.sdk.model.DraftField) =
        withCardPredicate(CardPredicate.InDraftRecord(ability, field))

    /** Restrict to monocolored objects (exactly one color). Colorless objects do not match. */
    fun monocolored() = withCardPredicate(CardPredicate.IsMonocolored)

    /** Restrict to objects that are exactly [count] colors (CR 105.2). */
    fun exactlyColors(count: Int) = withCardPredicate(CardPredicate.HasExactlyColors(count))

    /**
     * Restrict to objects that are exactly [amount] colors, resolved when the filter is checked —
     * "a creature card that's exactly that many colors plus one" (Evolving Door). A fixed amount
     * collapses to the static [exactlyColors] so both spellings build the same predicate.
     */
    fun exactlyColors(amount: DynamicAmount) =
        if (amount is DynamicAmount.Fixed) exactlyColors(amount.amount)
        else compareNumericProperty(CardNumericProperty.COLOR_COUNT, ComparisonOperator.EQ, amount)

    /** Restrict to objects that are *not* exactly [count] colors — "that isn't exactly two colors". */
    fun notExactlyColors(count: Int) =
        withCardPredicate(CardPredicate.Not(CardPredicate.HasExactlyColors(count)))

    /** Match a permanent's current mana abilities, including intrinsic and granted abilities. */
    fun withManaAbility() = withStatePredicate(StatePredicate.HasManaAbility)

    /**
     * "With an activated ability" / "with activated abilities that aren't mana abilities" — counts
     * the object's current activated abilities, granted ones included (see
     * [StatePredicate.HasActivatedAbilities]). "That has an activated ability with {T} in its cost" is
     * `withActivatedAbilities(tapInCost = TapSymbolInCost.WITH)`.
     */
    fun withActivatedAbilities(
        atLeast: Int = 1,
        excludeManaAbilities: Boolean = false,
        tapInCost: TapSymbolInCost? = null,
    ) = withStatePredicate(StatePredicate.HasActivatedAbilities(atLeast, excludeManaAbilities, tapInCost))

    /** Add a subtype requirement. [fixedWord]: the card doesn't print it ([CardPredicate.HasSubtype.fixedWord]). */
    fun withSubtype(subtype: Subtype, fixedWord: Boolean = false) = withCardPredicate(CardPredicate.HasSubtype(subtype, fixedWord))

    /** Add a subtype requirement by string */
    fun withSubtype(subtype: String, fixedWord: Boolean = false) = withSubtype(Subtype(subtype), fixedWord)

    /** Match any of the specified subtypes (OR logic). */
    fun withAnySubtype(vararg subtypes: String) =
        withCardPredicate(CardPredicate.Or(subtypes.map { CardPredicate.HasSubtype(Subtype(it)) }))

    /** Exclude a subtype */
    fun notSubtype(subtype: Subtype) = withCardPredicate(CardPredicate.NotSubtype(subtype))

    /** Restrict to nonartifact objects ("nonartifact creature", the Terror template). */
    fun nonartifact() = withCardPredicate(CardPredicate.IsNonartifact)

    /** Exclude creatures ("noncreature artifact", e.g. Guardian Beast). */
    fun notCreature() = withCardPredicate(CardPredicate.Not(CardPredicate.IsCreature))

    /**
     * Restrict to spells/abilities on the stack that target at least one object matching
     * [subfilter]. Used for "an instant or sorcery spell that targets a creature" (Repartee —
     * Forum Necroscribe, Lecturing Scornmage) and "target spell that targets a land you control"
     * (Teferi's Response). Player targets are skipped (CR — they have no game-object filter).
     */
    fun targetsMatching(subfilter: GameObjectFilter) =
        withCardPredicate(CardPredicate.TargetsMatching(subfilter))

    /**
     * Restrict to spells/abilities on the stack whose every target is one and the same object, and
     * that object matches [subfilter]: `targetsOnly(GameObjectFilter.Creature)` is "target spell
     * that targets only a single creature" (Muck Drubb), `targetsOnly(GameObjectFilter.Permanent.sourceItself())`
     * "… that targets only this creature" (Torchling). See [CardPredicate.TargetsMatching.only].
     */
    fun targetsOnly(subfilter: GameObjectFilter, includePlayers: Boolean = false) =
        withCardPredicate(CardPredicate.TargetsMatching(subfilter, only = true, includePlayers = includePlayers))

    /**
     * Restrict to spells/abilities on the stack that target at least one player [player] names —
     * `targetsPlayer(Player.You)` is "an instant or sorcery spell that targets you" (Shell of the
     * Last Kappa). The player half of [targetsMatching]. See [CardPredicate.TargetsPlayer].
     */
    fun targetsPlayer(player: Player) =
        withCardPredicate(CardPredicate.TargetsPlayer(player))

    /**
     * Restrict to spells/abilities on the stack that would destroy a permanent matching
     * [subfilter] if they resolved right now — "if it would destroy a land you control"
     * (Equinox). See [CardPredicate.WouldDestroy].
     */
    fun wouldDestroy(subfilter: GameObjectFilter) =
        withCardPredicate(CardPredicate.WouldDestroy(subfilter))

    /**
     * Restrict to activated/triggered abilities on the stack whose *source* (CR 113.7) matches
     * [subfilter] — "from a creature source" (Echo, Perceptive Prodigy), "from an artifact source"
     * (Scientist Supreme of A.I.M.). Read with last known information when the source has already
     * left the battlefield. See [CardPredicate.AbilitySourceMatches].
     */
    fun abilitySourceMatches(subfilter: GameObjectFilter) =
        withCardPredicate(CardPredicate.AbilitySourceMatches(subfilter))

    /**
     * Add an arbitrary [CardPredicate] requirement. General-purpose combinator for predicates that
     * don't have a dedicated helper — e.g. `GameObjectFilter.Any.withCardPredicate(
     * CardPredicate.HasActivatedAbility)` for Zirda's companion condition.
     */
    fun withCardPredicate(predicate: CardPredicate): Self =
        mapObjectFilter { it.copy(cardPredicates = it.cardPredicates + predicate) }

    /** Restrict to cards with a cycling ability, typecycling included ("card with a cycling ability"). */
    fun withCycling() = withCardPredicate(CardPredicate.HasCycling)
    fun withKicker() = withCardPredicate(CardPredicate.HasKicker)

    /** Restrict to lands that could produce colorless mana ("a land you control could produce {C}"). */
    fun couldProduceColorlessMana() = withCardPredicate(CardPredicate.CouldProduceColorlessMana)

    /** Add a keyword requirement. [fixedWord]: as for [withSubtype]. */
    fun withKeyword(keyword: Keyword, fixedWord: Boolean = false) = withCardPredicate(CardPredicate.HasKeyword(keyword, fixedWord))

    /** Exclude a keyword */
    fun withoutKeyword(keyword: Keyword) = withCardPredicate(CardPredicate.NotKeyword(keyword))

    /** Match by exact card name */
    fun named(name: String) = withCardPredicate(CardPredicate.NameEquals(name))

    /** A spell-specific counting exception. Does not change either card's actual name. */
    fun namedInGraveyard(name: String, alsoCounts: String) =
        withCardPredicate(CardPredicate.NameEquals(name, alsoCountsInGraveyard = alsoCounts))

    /** Match cards whose name is **not** [name] — e.g. "creatures … that don't have the same name". */
    fun notNamed(name: String) = withCardPredicate(CardPredicate.Not(CardPredicate.NameEquals(name)))

    /** Match cards whose name is the one chosen into [slot]. */
    fun namedFromVariable(slot: com.wingedsheep.sdk.dsl.ChosenSlot) = namedFromVariable(slot.key)

    /** Match cards whose name equals the card name stored in chosenValues[variableName] */
    fun namedFromVariable(variableName: String) =
        withCardPredicate(CardPredicate.NameEqualsChosen(variableName))

    /**
     * Match Room cards whose name isn't shared with a Room the evaluating player controls
     * (CR 709, by unlocked door names) — "a Room card that doesn't have the same name as a
     * Room you control" (Central Elevator).
     */
    fun nameNotSharedWithControlledRoom() = withCardPredicate(CardPredicate.NameNotSharedWithControlledRoom)


    /**
     * Match cards whose name equals the name durably chosen by the *source permanent* as it
     * entered (its [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent] under
     * [slot]). Static-projection / activation-legality safe — use this in static-ability filters
     * (Petrified Hamlet), where [namedFromVariable] would fail closed.
     */
    fun namedFromChosenComponent(slot: ChoiceSlot = ChoiceSlot.CARD_NAME) =
        withCardPredicate(CardPredicate.NameEqualsChosenComponent(slot))

    /**
     * Match cards whose *card type* equals the card type durably chosen by the *source permanent*
     * as it entered (its [com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent]
     * under [slot]). Static-projection / cost-calculation safe — use this in cost-static filters
     * (Arachne, Psionic Weaver's "spells of the chosen type cost {1} more").
     */
    fun ofChosenCardTypeComponent(slot: ChoiceSlot = ChoiceSlot.CARD_TYPE) =
        withCardPredicate(CardPredicate.CardTypeEqualsChosenComponent(slot))

    /**
     * Match cards with the card type stored in chosenValues[variableName] by an earlier
     * `ChooseOption(OptionType.CARD_TYPE)` step — `CardPredicate.CardTypeEqualsChosen`.
     */
    fun ofChosenCardTypeFromVariable(variableName: String) =
        withCardPredicate(CardPredicate.CardTypeEqualsChosen(variableName))

    /** Mana value equals */
    fun manaValue(value: Int) = withCardPredicate(CardPredicate.ManaValueEquals(value))

    /** Mana value at most */
    fun manaValueAtMost(max: Int) = withCardPredicate(CardPredicate.ManaValueAtMost(max))

    /** Mana value at most the X chosen for the source spell/ability */
    fun manaValueAtMostX() =
        compareNumericProperty(CardNumericProperty.MANA_VALUE, ComparisonOperator.LTE, DynamicAmount.XValue)

    /** Mana value less than the X chosen for the source spell/ability (Scrap Welder) */
    fun manaValueLessThanX() =
        compareNumericProperty(CardNumericProperty.MANA_VALUE, ComparisonOperator.LT, DynamicAmount.XValue)

    /** Mana value exactly equal to the number chosen for the source spell/ability (Void) */
    fun manaValueEqualsX() =
        compareNumericProperty(CardNumericProperty.MANA_VALUE, ComparisonOperator.EQ, DynamicAmount.XValue)

    /** Mana value at least */
    fun manaValueAtLeast(min: Int) = withCardPredicate(CardPredicate.ManaValueAtLeast(min))

    /** Mana value at most that of a referenced entity (triggering, source, etc.) */
    fun manaValueAtMostEntity(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.ManaValueAtMostEntity(reference))

    /** Mana value at most the mana actually spent to cast a referenced entity (source, etc.) */
    fun manaValueAtMostEntityManaSpent(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.ManaValueAtMostEntityManaSpent(reference))

    /** Mana value at most the number of colors of mana spent to cast a referenced entity (Converge). */
    fun manaValueAtMostColorsSpent(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.ManaValueAtMostColorsSpent(reference))

    /**
     * Mana cost payable with some or all of the mana spent on the resolving ability or spell
     * (Illusionary Mask). Resolution-only.
     */
    fun manaCostPayableWithManaSpent() =
        withCardPredicate(CardPredicate.ManaCostPayableWithManaSpent)

    /**
     * Mana value at most a resolved [DynamicAmount] (e.g. "X or less, where X is the life you gained
     * this turn"). On a target filter the cap is re-read both when targets are chosen and again on
     * resolution (CR 608.2b) — Spellstutter Sprite.
     */
    fun manaValueAtMostDynamic(amount: DynamicAmount) =
        withCardPredicate(CardPredicate.ManaValueAtMostDynamic(amount))

    /**
     * Power at most a resolved [DynamicAmount] — "power X or less, where X is the number of lands you
     * control" (Invasion of Lorwyn). Re-read on resolution like [manaValueAtMostDynamic]; an object
     * with no power never matches.
     */
    fun powerAtMostDynamic(amount: DynamicAmount) =
        withCardPredicate(CardPredicate.PowerAtMostDynamic(amount))

    /**
     * Mana value **exactly** a resolved [DynamicAmount] — "a creature card with mana value equal to
     * the number of harmony counters on this artifact" (Instrument of the Bards).
     *
     * The equality sibling of [manaValueAtMostDynamic]. Oracle marks the difference with the word in
     * front of the clause rather than after it: "equal to …" is this, "less than or equal to …" is
     * the cap.
     */
    fun manaValueEqualsDynamic(amount: DynamicAmount) =
        withCardPredicate(CardPredicate.ManaValueEqualsDynamic(amount))

    /** Mana value is even (zero is even). */
    fun manaValueIsEven() = withCardPredicate(CardPredicate.ManaValueIsEven)

    /** Mana value is odd. */
    fun manaValueIsOdd() = withCardPredicate(CardPredicate.ManaValueIsOdd)

    /** Printed mana cost contains an {X} symbol (Paradox Surveyor). */
    fun hasXInManaCost() = withCardPredicate(CardPredicate.HasManaSymbolInCost(ManaSymbolKind.X))

    /** Printed mana cost contains a Phyrexian (or hybrid Phyrexian) symbol — "with {H} in its mana cost" (Rage Extractor). */
    fun hasPhyrexianManaSymbol() = withCardPredicate(CardPredicate.HasManaSymbolInCost(ManaSymbolKind.PHYREXIAN))

    /** Printed mana cost has the same mana symbol more than once — `{X}{X}{R}`, `{G}{G}` (Jegantha). */
    fun hasRepeatedManaSymbol() = withCardPredicate(CardPredicate.HasRepeatedManaSymbol)

    /**
     * Printed mana cost is exactly one of [costs] — "with mana cost {0} or {1}" (Urza's Saga) is
     * `manaCostIs("{0}", "{1}")`. Compares symbols, not mana value, so `{U}` and `{X}` never match
     * `{1}` / `{0}`, and a card with no mana cost never matches `{0}` (see [CardPredicate.ManaCostIs]).
     */
    fun manaCostIs(vararg costs: String): Self {
        require(costs.isNotEmpty()) { "manaCostIs needs at least one cost" }
        val predicates = costs.map { cost ->
            val parsed = ManaCost.parse(cost)
            // Matching compares symbols in order, so the cost must be written in canonical order.
            require(parsed.toString() == cost) { "manaCostIs(\"$cost\") is not in canonical order: $parsed" }
            CardPredicate.ManaCostIs(parsed)
        }
        return withCardPredicate(predicates.singleOrNull() ?: CardPredicate.Or(predicates))
    }

    /**
     * Printed mana cost contains at least [min] mana symbols of [colors] — "with one or more blue
     * mana symbols in its mana cost" (Namor the Sub-Mariner), or every colour at `min = 3` for
     * Omnath, Locus of All's "three or more colored mana symbols in its mana cost". Hybrid and
     * Phyrexian pips count for their colour(s); this is the printed cost, not the object's colour
     * (see [CardPredicate.ColoredManaSymbolsAtLeast]).
     *
     * Colours are varargs to match the amount-side facade
     * [com.wingedsheep.sdk.dsl.DynamicAmounts.coloredManaSymbolsOf], so the gate and the count
     * read the same way at a card's two call sites; [min] follows them and must be named.
     */
    fun coloredManaSymbolsAtLeast(vararg colors: Color, min: Int = 1) =
        withCardPredicate(CardPredicate.ColoredManaSymbolsAtLeast(colors.toList(), min))

    /** Power equals */
    fun power(value: Int) = withCardPredicate(CardPredicate.PowerEquals(value))

    /** Power exactly equal to the X chosen for the source spell/ability (Ent-Draught Basin). */
    fun powerEqualsX() = compareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.EQ, DynamicAmount.XValue)

    /** "with base power [value]" — see [CardPredicate.BasePowerEquals]. */
    fun basePower(value: Int) = withCardPredicate(CardPredicate.BasePowerEquals(value))

    /** "with base toughness [value]" — see [CardPredicate.BaseToughnessEquals]. */
    fun baseToughness(value: Int) = withCardPredicate(CardPredicate.BaseToughnessEquals(value))

    fun basePowerOrToughnessAtMost(value: Int) = withCardPredicate(
        CardPredicate.Or(listOf(
            CardPredicate.BasePowerEquals(value, ComparisonOperator.LTE),
            CardPredicate.BaseToughnessEquals(value, ComparisonOperator.LTE),
        ))
    )

    /** "with base power or toughness [value]" (Sword of the Squeak) — either half qualifies. */
    fun basePowerOrToughness(value: Int) = withCardPredicate(
        CardPredicate.Or(listOf(CardPredicate.BasePowerEquals(value), CardPredicate.BaseToughnessEquals(value)))
    )

    /** Compares a candidate's numeric property with any late-bound amount. */
    fun compareNumericProperty(
        property: CardNumericProperty,
        operator: ComparisonOperator,
        amount: DynamicAmount,
    ) = withCardPredicate(CardPredicate.CompareNumericProperty(property, operator, amount))

    /** Power at most */
    fun powerAtMost(max: Int) = withCardPredicate(CardPredicate.PowerAtMost(max))

    /** Power at least */
    fun powerAtLeast(min: Int) = withCardPredicate(CardPredicate.PowerAtLeast(min))

    /** Power at least the X chosen for the source spell/ability (Expel the Interlopers). */
    fun powerAtLeastX() = compareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.GTE, DynamicAmount.XValue)

    /** Power strictly greater than the projected power of a referenced entity (source, triggering, etc.) */
    fun powerGreaterThanEntity(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.PowerGreaterThanEntity(reference))

    /** Power less than or equal to the projected power of a referenced entity (source, triggering, etc.) */
    fun powerLessThanEntity(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.PowerLessThanEntity(reference))

    /**
     * An Aura, Equipment or Fortification card that could be attached to the referenced permanent
     * (Auratouched Mage, Mantle of the Ancients).
     */
    fun couldAttachTo(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.CouldAttachTo(reference))

    /** The exact enchant ability, as opposed to the legality of a specific attachment. */
    fun withEnchantAbility(host: GameObjectFilter) =
        withCardPredicate(CardPredicate.HasEnchantAbility(host))

    /** Legal hosts for an attachment entering the battlefield without targeting (Infectious Rage). */
    fun couldHost(attachment: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.CouldAttachTo(attachment, candidateIsHost = true))

    fun powerAtMostEntity(reference: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.PowerAtMostEntity(reference))

    /** Projected power strictly greater than the object's own base (printed) power. */
    fun powerGreaterThanBase() = withCardPredicate(CardPredicate.PowerGreaterThanBase)

    /** Toughness at most */
    fun toughnessAtMost(max: Int) = withCardPredicate(CardPredicate.ToughnessAtMost(max))

    /** Toughness at most the X chosen for the source spell/ability (Zero Point Ballad). */
    fun toughnessAtMostX() = compareNumericProperty(CardNumericProperty.TOUGHNESS, ComparisonOperator.LTE, DynamicAmount.XValue)

    /** Toughness at least */
    fun toughnessAtLeast(min: Int) = withCardPredicate(CardPredicate.ToughnessAtLeast(min))

    /** Power or toughness at least */
    fun powerOrToughnessAtLeast(min: Int) = withCardPredicate(CardPredicate.PowerOrToughnessAtLeast(min))

    /** Power or toughness at most */
    fun powerOrToughnessAtMost(max: Int) = withCardPredicate(CardPredicate.PowerOrToughnessAtMost(max))

    /** Total power and toughness (sum) at most */
    fun totalPowerAndToughnessAtMost(max: Int) =
        withCardPredicate(CardPredicate.TotalPowerAndToughnessAtMost(max))

    /** Toughness strictly greater than power */
    fun toughnessGreaterThanPower() = withCardPredicate(CardPredicate.ToughnessGreaterThanPower)

    /** "whose power and toughness aren't equal" (Gilt-Leaf Winnower). */
    fun powerNotEqualToToughness() = compareNumericProperty(
        CardNumericProperty.POWER_MINUS_TOUGHNESS, ComparisonOperator.NEQ, DynamicAmount.Fixed(0)
    )

    /** Must be legendary */
    fun legendary() = withCardPredicate(CardPredicate.IsLegendary)

    /** Must not be legendary */
    fun nonlegendary() = withCardPredicate(CardPredicate.IsNonlegendary)

    /** Must have the snow supertype — "snow land", "snow permanent" (CR 205.4g). */
    fun snow() = withCardPredicate(CardPredicate.IsSnow)
    fun nonsnow() = withCardPredicate(CardPredicate.Not(CardPredicate.IsSnow))

    /** Must not be a basic land ("nonbasic land", e.g. Rocket Volley, Shivan Harvest). */
    fun nonbasic() = withCardPredicate(CardPredicate.Not(CardPredicate.IsBasicLand))

    /** Must not be a token */
    fun nontoken() = withCardPredicate(CardPredicate.IsNontoken)

    /**
     * Must be *originally printed* in the given set (canonical set code, case-insensitive) —
     * reprints still match their original set. Models "a name originally printed in the [set]
     * expansion" (Golgothian Sylex → "ATQ"; City in a Bottle → "ARN").
     */
    fun originallyPrintedInSet(setCode: String) =
        withCardPredicate(CardPredicate.OriginallyPrintedInSet(setCode))

    /** Must be a token */
    fun token() = withCardPredicate(CardPredicate.IsToken)

    /** Must not be of the creature type chosen on the source permanent */
    fun notOfSourceChosenType() = withCardPredicate(CardPredicate.NotOfSourceChosenType)

    /** Must have the subtype chosen into [slot]. */
    fun withSubtypeFromVariable(slot: com.wingedsheep.sdk.dsl.ChosenSlot) = withSubtypeFromVariable(slot.key)

    /** Must have a subtype matching the value stored in chosenValues[variableName] */
    fun withSubtypeFromVariable(variableName: String) =
        withCardPredicate(CardPredicate.HasSubtypeFromVariable(variableName))

    /** Must have a subtype matching any value in storedStringLists[listName] */
    fun withSubtypeInStoredList(listName: String) =
        withCardPredicate(CardPredicate.HasSubtypeInStoredList(listName))

    /**
     * Must have **none** of the subtypes in storedStringLists[listName] — "destroy all creatures that
     * aren't of a type chosen this way" (Harsh Mercy). The negation of [withSubtypeInStoredList].
     */
    fun withoutSubtypeInStoredList(listName: String) =
        withCardPredicate(CardPredicate.Not(CardPredicate.HasSubtypeInStoredList(listName)))

    /**
     * Must share at least one subtype with every group in the stored subtype list
     * `pipeline.storedSubtypeGroups[groupName]`. Pair with
     * [com.wingedsheep.sdk.scripting.effects.GatherSubtypesEffect] to populate the
     * stored groups from an entity collection.
     */
    fun withSubtypeInEachStoredGroup(groupName: String) =
        withCardPredicate(CardPredicate.HasSubtypeInEachStoredGroup(groupName))

    /** Must share no creature type with any group in the stored list ("don't share a creature type with a creature that convoked this spell"). */
    fun sharingNoSubtypeWithStoredGroups(groupName: String) =
        withCardPredicate(CardPredicate.Not(CardPredicate.HasSubtypeInEachStoredGroup(groupName, anyGroup = true)))

    /** Must have any one of the given subtypes (OR logic) */
    fun withAnyOfSubtypes(subtypes: List<Subtype>) =
        withCardPredicate(CardPredicate.HasAnyOfSubtypes(subtypes))

    /**
     * Must have none of the given subtypes (e.g. "non-outlaw creature" for a
     * group of outlaw subtypes). Composes [CardPredicate.Not] over
     * [CardPredicate.HasAnyOfSubtypes], so it reuses existing evaluator support.
     */
    fun notAnyOfSubtypes(subtypes: List<Subtype>) =
        withCardPredicate(CardPredicate.Not(CardPredicate.HasAnyOfSubtypes(subtypes)))

    /** Must have the subtype chosen on the source permanent */
    fun withChosenSubtype() = withCardPredicate(CardPredicate.HasChosenSubtype)

    /** Must include the color chosen on the source permanent (CastChoicesComponent) */
    fun sharingChosenColorWithSource() = withCardPredicate(CardPredicate.SharesChosenColorWithSource)

    /** Must have convoked the source object (CR 702.51c) — "each creature that convoked it" */
    fun thatConvokedSource() = withCardPredicate(CardPredicate.ConvokedSource)

    /** Must share a creature type with the referenced entity */
    fun sharingCreatureTypeWith(entity: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.SharesCreatureTypeWith(entity))

    /**
     * Must share a card type with **any** card exiled with the filtering ability's source — "shares
     * a card type with a card exiled with this creature" (Cemetery Illuminator). The pile-wide form
     * of [sharingCardTypeWith]`(EffectTarget.LinkedExiledCard())`; see
     * [CardPredicate.SharesCardTypeWithLinkedExile].
     */
    fun sharingCardTypeWithLinkedExile() = withCardPredicate(CardPredicate.SharesCardTypeWithLinkedExile)

    /**
     * Must share a **name** with any card exiled with the filtering ability's source — "spells with
     * the same name as a card exiled with Circu" (Circu, Dimir Lobotomist). The name axis of
     * [sharingCardTypeWithLinkedExile]; see [CardPredicate.SharesNameWithLinkedExile].
     */
    fun sharingNameWithLinkedExile() = withCardPredicate(CardPredicate.SharesNameWithLinkedExile)

    /**
     * Must share a **card type** with the referenced entity (Confusion in the Ranks: "target
     * permanent another player controls that shares a card type with it"). The card-type sibling
     * of [sharingCreatureTypeWith] — see [CardPredicate.SharesCardTypeWith] for why the two axes
     * stay apart. Pass [among] to count only those shared card types ("shares one of those types
     * with it", Gauntlets of Chaos).
     */
    fun sharingCardTypeWith(entity: EffectTarget.SingleEntity, among: Set<CardType> = emptySet()) =
        withCardPredicate(CardPredicate.SharesCardTypeWith(entity, among))

    /** Must share a color with the referenced entity */
    fun sharingColorWith(entity: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.SharesColorWith(entity))

    /**
     * Must have the same name as the referenced entity (Extraplanar Lens: "a land with the same
     * name as the exiled card"). The entity-referencing counterpart of
     * [sharingNameWithPermanentYouControl].
     */
    fun sharingNameWith(entity: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.SharesNameWith(entity))

    /** "With the same name as a card spliced onto that spell." */
    fun sharingNameWithCardSplicedOnto(spell: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.SharesNameWith(spell, splicedOnto = true))

    /** Must have the same mana value as the referenced entity */
    fun sharingManaValueWith(entity: EffectTarget.SingleEntity) =
        withCardPredicate(CardPredicate.SharesManaValueWith(entity))

    /**
     * Must share a color with the recipient of the in-flight damage (and not be that
     * recipient). Only meaningful in a damage replacement's source filter. Used by
     * Well-Laid Plans.
     */
    fun sharingColorWithRecipient() = withCardPredicate(CardPredicate.SharesColorWithRecipient)

    /**
     * Must share a color with the mana the triggering land produced — only meaningful in an ability
     * triggered by a land being tapped for mana (C.A.M.P.). Colorless mana matches nothing.
     */
    fun sharingColorWithTriggeringMana() = withCardPredicate(CardPredicate.SharesColorWithTriggeringMana)

    /**
     * Must share a color with at least one permanent the evaluating player controls matching
     * [filter] (Ringsight: "a card that shares a color with a legendary creature you control").
     */
    fun sharingColorWithPermanentYouControl(filter: GameObjectFilter) =
        withCardPredicate(CardPredicate.SharesColorWithPermanentYouControl(filter))

    /**
     * Must have the same name as at least one permanent the evaluating player controls matching
     * [filter] (Key to the Side-Door: "a legendary card with the same name as a legendary permanent
     * you control").
     */
    fun sharingNameWithPermanentYouControl(filter: GameObjectFilter) =
        withCardPredicate(CardPredicate.SharesNameWithYourCard(filter))

    /**
     * Must have the same name as at least one permanent matching [filter] on the battlefield,
     * **whoever controls it** — "if it has the same name as a permanent" (Mitotic Manipulation).
     * The any-controller form of [sharingNameWithPermanentYouControl].
     */
    fun sharingNameWithPermanent(filter: GameObjectFilter = GameObjectFilter.Permanent, another: Boolean = false) =
        withCardPredicate(CardPredicate.SharesNameWithYourCard(filter, anyController = true, excludeSelf = another))

    /**
     * Must have the same name as at least one card matching [filter] in the evaluating player's own
     * [zone] — "an instant or sorcery card with the same name as a card in your graveyard"
     * (Frostpyre Arcanist, `zone = Zone.GRAVEYARD`). The battlefield form is
     * [sharingNameWithPermanentYouControl].
     */
    fun sharingNameWithCardInYour(zone: Zone, filter: GameObjectFilter = GameObjectFilter.Any) =
        withCardPredicate(CardPredicate.SharesNameWithYourCard(filter, zone = zone))

    /**
     * Must **not** have the same name as any permanent the evaluating player controls matching
     * [filter] — "that doesn't have the same name as a token you control" (The Apprentice's Folly,
     * `filter = GameObjectFilter.Token`). With [another] the candidate is left out of the compared
     * set, for "… as **another** permanent you control" (Yenna, Redtooth Regent,
     * `filter = GameObjectFilter.Permanent`). `Not` over [CardPredicate.SharesNameWithYourCard].
     */
    fun nameNotSharedWithPermanentYouControl(filter: GameObjectFilter, another: Boolean = false) =
        withCardPredicate(CardPredicate.Not(CardPredicate.SharesNameWithYourCard(filter, excludeSelf = another)))

    /**
     * Must **not** have the same name as any permanent matching [filter] attached to [host] — "a
     * Curse card that doesn't have the same name as a Curse attached to enchanted player" (Curse of
     * Misfortunes). `Not` over [CardPredicate.SharesNameWithAttachment].
     */
    fun nameNotSharedWithAttachmentOf(host: EffectTarget, filter: GameObjectFilter) =
        withCardPredicate(CardPredicate.Not(CardPredicate.SharesNameWithAttachment(host, filter)))

    /**
     * Must share **at least one** creature type with a permanent the evaluating player controls
     * matching [filter] (Descendants' Path: "a creature card that shares a creature type with a
     * creature you control"). `Not` over [CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl];
     * a Changeling card has every creature type in every zone (CR 702.73a).
     */
    fun sharingCreatureTypeWithPermanentYouControl(filter: GameObjectFilter) =
        withCardPredicate(CardPredicate.Not(CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl(filter)))

    /**
     * Must share **no** creature type with any permanent the evaluating player controls matching
     * [filter] (Radagast the Brown: "a creature card that doesn't share a creature type with a
     * creature you control").
     */
    fun notSharingCreatureTypeWithPermanentYouControl(filter: GameObjectFilter) =
        withCardPredicate(CardPredicate.DoesNotShareCreatureTypeWithPermanentYouControl(filter))

    /**
     * Must share **no** land type with any permanent the evaluating player controls matching
     * [filter] (Hiveheart Shaman: "a basic land card that doesn't share a land type with a land
     * you control").
     */
    fun notSharingLandTypeWithPermanentYouControl(filter: GameObjectFilter) =
        withCardPredicate(CardPredicate.DoesNotShareLandTypeWithPermanentYouControl(filter))

    // =============================================================================
    // Fluent Builder Methods - State Predicates
    // =============================================================================

    /**
     * Add an arbitrary [StatePredicate] requirement — the state-axis twin of [withCardPredicate],
     * and the primitive every state builder below appends through.
     */
    fun withStatePredicate(predicate: StatePredicate): Self =
        mapObjectFilter { it.copy(statePredicates = it.statePredicates + predicate) }

    /** Must be tapped */
    fun tapped() = withStatePredicate(StatePredicate.IsTapped)

    /** Must be untapped */
    fun untapped() = withStatePredicate(StatePredicate.IsUntapped)

    /** Must be prepared (Secrets of Strixhaven prepare). */
    fun prepared() = withStatePredicate(StatePredicate.IsPrepared)

    /** Must be a Room with at least one locked door (CR 709.5c). */
    fun hasLockedDoor() = withStatePredicate(StatePredicate.HasLockedDoor)

    /**
     * Must be on the battlefield right now. Pair with a predicate that carries a last-known-info
     * fallback to force a live reading — `onBattlefield().attacking()` is "is attacking", where a
     * bare `attacking()` is "is or was attacking" for an object that has already left.
     */
    fun onBattlefield() = withStatePredicate(StatePredicate.IsOnBattlefield)

    /**
     * Must currently be in [zone] — [StatePredicate.InZone]. `currentlyIn(Zone.STACK)` is "a spell":
     * the damage-source reading of "a spell you control" (Hostility).
     */
    fun currentlyIn(zone: Zone) = withStatePredicate(StatePredicate.InZone(zone))

    /** Must be attacking */
    fun attacking() = withStatePredicate(StatePredicate.IsAttacking)

    /** Must be attacking, with no other creature attacking (CR 506.5). */
    fun attackingAlone() = withStatePredicate(StatePredicate.IsAttackingAlone)

    /** Must be attacking one of your opponents or a planeswalker one of them controls. */
    fun attackingAnOpponentOrTheirPlaneswalkers() =
        withStatePredicate(StatePredicate.IsAttackingAnOpponentOrTheirPlaneswalkers)

    /**
     * Must be attacking one of *your* opponents — the player themselves, so an attacker pointed at
     * an opponent's planeswalker or battle doesn't match. Narrower than [attacking]; "you" is the
     * controller of whatever ability applies the filter.
     */
    fun attackingAnOpponent() = withStatePredicate(StatePredicate.IsAttackingAnOpponent)

    /** Must be attacking a battle, not a player or planeswalker (Rampaging Geoderm). */
    fun attackingABattle() = withStatePredicate(StatePredicate.IsAttackingABattle)

    /**
     * The defender-side mirror of [attackingAnOpponent]: must be attacking *you* or a planeswalker
     * *you* control (Tomik, Wielder of Law). "You" is the controller of whatever ability applies
     * the filter, so this matches regardless of who controls the attacker. Battles are excluded.
     */
    fun attackingYouOrYourPlaneswalkers() =
        withStatePredicate(StatePredicate.IsAttackingYouOrYourPlaneswalkers)

    /** Scope an attacker to the defending side of a referenced player or permanent. */
    fun attackingDefenderOf(
        reference: com.wingedsheep.sdk.scripting.targets.EffectTarget.SingleEntity,
        includeTeammates: Boolean = true
    ) = withStatePredicate(StatePredicate.IsAttackingDefenderOf(reference, includeTeammates))

    /** "attacking [player]" — that player themself, not their planeswalkers or battles. */
    fun attackingPlayer(player: com.wingedsheep.sdk.scripting.targets.EffectTarget, orTheirPermanents: Boolean = false) =
        withStatePredicate(StatePredicate.IsAttackingPlayer(player, orTheirPermanents))

    /**
     * Must be attacking the player the filtering ability's source is attached to — "creatures
     * attacking enchanted player" (Curse of Hospitality). The attachment-scoped sibling of
     * [attackingAnOpponent]; only meaningful on an Aura that enchants a player.
     */
    fun attackingEnchantedPlayer() = withStatePredicate(StatePredicate.IsAttackingEnchantedPlayer)

    /** Was on the battlefield untapped, as this same object, when this turn began. */
    fun startedTurnUntapped() = withStatePredicate(StatePredicate.StartedTurnUntapped)

    /** A permanent that resulted from a spell you cast this turn, regardless of who controls it now. */
    fun youCastThisTurn() = withStatePredicate(StatePredicate.EnteredThisTurn(castByYou = true))

    /**
     * Entered the battlefield under your control this turn, as this same object — whoever controls
     * it now (Shaile, Dean of Radiance).
     */
    fun enteredThisTurnUnderYourControl() = withStatePredicate(StatePredicate.EnteredThisTurn(underYourControl = true))

    /** Current controller has controlled this battlefield object continuously since this turn began. */
    fun controlledSinceTurnBegan() =
        withStatePredicate(StatePredicate.ControlledContinuouslySince(ControlMark.TURN_BEGAN))

    /**
     * Current controller has controlled this battlefield object continuously since the beginning of
     * their last upkeep — negate it for echo's "came under your control since the beginning of your
     * last upkeep".
     */
    fun controlledSinceYourLastUpkeep() =
        withStatePredicate(StatePredicate.ControlledContinuouslySince(ControlMark.YOUR_LAST_UPKEEP))

    /**
     * Must have been declared as an attacker at least once during the current turn.
     * Survives leaving combat; cleared at end-of-turn cleanup.
     */
    fun attackedThisTurn() = withStatePredicate(StatePredicate.AttackedThisTurn)
    fun attackedYouThisTurn() = withStatePredicate(StatePredicate.AttackedYouThisTurn)

    /**
     * Was declared as attacking a battle at least once this turn (War Historian). The
     * battle-scoped sibling of [attackedThisTurn]; cleared at end-of-turn cleanup.
     */
    fun attackedABattleThisTurn() = withStatePredicate(StatePredicate.AttackedABattleThisTurn)

    /** Was **not** declared as an attacker at any point this turn. Negation of [attackedThisTurn]. */
    fun didntAttackThisTurn() = withStatePredicate(StatePredicate.Not(StatePredicate.AttackedThisTurn))

    /**
     * Could **not** have been declared as an attacker this turn — its controller wasn't the one
     * declaring attackers, no Declare Attackers Step happened at all, or it has defender, can't
     * attack, or is summoning sick. "Except for creatures that couldn't attack" (Season of the
     * Witch). See [StatePredicate.CouldNotHaveAttackedThisTurn] for exactly what it covers.
     */
    fun couldNotHaveAttackedThisTurn() = withStatePredicate(StatePredicate.CouldNotHaveAttackedThisTurn)

    /** The complement: the creature *could* have been declared as an attacker this turn. */
    fun couldHaveAttackedThisTurn() =
        withStatePredicate(StatePredicate.Not(StatePredicate.CouldNotHaveAttackedThisTurn))

    /**
     * Was declared as an attacker during its controller's **most recent own turn** — the one-turn-back
     * sibling of [attackedThisTurn]. False on the turn it actually attacked, true on the next one.
     */
    fun attackedLastTurn() = withStatePredicate(StatePredicate.AttackedLastTurn)

    /** Did any of [deeds] since your last upkeep: `didSinceYourLastUpkeep(ATTACKED, BLOCKED)`. */
    fun didSinceYourLastUpkeep(vararg deeds: CombatDeed) =
        withStatePredicate(StatePredicate.CombatSinceYourLastUpkeep(deeds.toSet()))

    /** Was declared as a blocker at least once this turn (CR 509.1). */
    fun blockedThisTurn() = withStatePredicate(StatePredicate.BlockedThisTurn)

    /** A blocker of the specified attacker, in any combat this turn (Joven's Ferrets). */
    fun blockedThisTurn(attacker: EffectTarget.SingleEntity) =
        withStatePredicate(StatePredicate.BlockPairedWithEntity(attacker, BlockDirection.BLOCKED))

    /**
     * Was declared as an attacker at least once during the current combat (CR 508.1). Backed by a
     * per-entity marker stamped at attacker-declaration time; cleared when the combat phase ends.
     * Survives removal from combat. Pair with [blockedThisCombat] for "attacked or blocked this combat".
     */
    fun attackedThisCombat() = withStatePredicate(StatePredicate.AttackedThisCombat)

    /**
     * Was declared as a blocker at least once during the current combat (CR 509.1). Backed by a
     * per-entity marker stamped at blocker-declaration time; cleared when the combat phase ends.
     * Survives the blocked attacker dying (which clears the live `BlockingComponent`).
     */
    fun blockedThisCombat() = withStatePredicate(StatePredicate.BlockedThisCombat)

    /**
     * Must have become tapped **exactly once so far this turn** — the live reading of "if it's the
     * first time that creature has become tapped this turn" (Captain America, Living Legend), backed
     * by [StatePredicate.BecameTappedOnlyOnceThisTurn].
     *
     * Answers from the permanent's current tap count, so it is the half of that printed intervening
     * "if" that CR 603.4 re-checks at resolution; the trigger-time half rides on the tap event as
     * `Triggers.self.becomesTapped(firstTimeEachTurn = true)`. `Conditions
     * .TriggeringPermanentBecameTappedOnlyOnceThisTurn` is this predicate aimed at the triggering
     * permanent.
     */
    fun becameTappedOnlyOnceThisTurn() = withStatePredicate(StatePredicate.BecameTappedOnlyOnceThisTurn)

    /**
     * Must have had one or more counters put on it this turn — the counter-history counterpart of
     * [wasDealtDamageThisTurn]. Recorded at placement time, so it survives the counters being removed
     * again; cleared at end-of-turn cleanup.
     *
     * [counterType] scopes it to one kind ("one or more **+1/+1** counters") and
     * [placedByController] to counters the permanent's own controller put on ("**you've** put").
     * Used by Kid Loki's "each creature you control that you've put one or more +1/+1 counters on
     * this turn"; `Conditions.SourceReceivedCounterThisTurn` is this predicate under `SourceMatches`.
     */
    fun receivedCounterThisTurn(
        counterType: CounterType? = null,
        placedByController: Boolean = false
    ) = withStatePredicate(StatePredicate.ReceivedCounterThisTurn(counterType, placedByController))

    /**
     * Must have been dealt damage this turn — the **passive** voice (damage *received*), marked-damage
     * *history* rather than current marked damage. Survives damage removal / leaving combat; cleared at
     * end-of-turn cleanup. Used by "...that was dealt damage this turn" (Rooftop Assassin, Unsparing
     * Boltcaster). [damageType] narrows it to one kind — `DamageType.NonCombat` for "was dealt noncombat
     * damage this turn" (Grisly Sigil). The active-voice counterpart is [hasDealtDamageThisTurn].
     */
    fun wasDealtDamageThisTurn(damageType: DamageType = DamageType.Any) =
        withStatePredicate(StatePredicate.WasDealtDamageThisTurn(damageType))

    /** Matches names recorded when a spell was cast this turn, regardless of its caster or current zone. */
    fun sharesNameWithSpellCastThisTurn() = withStatePredicate(StatePredicate.SharesNameWithSpellCastThisTurn)

    /**
     * Must have **dealt** damage this turn — the active voice, and the mirror of
     * [wasDealtDamageThisTurn]. Combat and noncombat damage both count, to any recipient, unless
     * [combatOnly] / [to] narrow it — `hasDealtDamageThisTurn(combatOnly = true, to =
     * DamageRecipientKind.Creature)` is "dealt combat damage to a creature this turn" (Thirsting
     * Axe). Used by
     * "target creature an opponent controls that dealt damage this turn" (Red Guardian,
     * Super-Soldier).
     *
     * Named `hasDealtDamageThisTurn`, not the shorter `dealtDamageThisTurn`, deliberately: the short
     * name used to mean the *passive* predicate above. Retiring it outright turns any un-rebased
     * caller into a compile error at the exact line instead of a silent flip to the opposite set of
     * permanents. It also pairs with [hasDealtDamage], the same predicate's lifetime window.
     */
    fun hasDealtDamageThisTurn(
        combatOnly: Boolean = false,
        to: com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind =
            com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind.Any
    ) = withStatePredicate(StatePredicate.HasDealtDamage(thisTurnOnly = true, combatOnly = combatOnly, recipient = to))

    /**
     * Must have dealt damage at least once since entering the battlefield — [hasDealtDamageThisTurn]
     * widened to the permanent's whole lifetime as the current object. `Conditions.SourceHasDealtDamage`
     * is this predicate under `SourceMatches` (Karakyk Guardian).
     */
    fun hasDealtDamage() = withStatePredicate(StatePredicate.HasDealtDamage())

    /**
     * Must have dealt *combat* damage (to any recipient) at least once since entering the
     * battlefield — [hasDealtDamage] narrowed to combat damage. `Conditions.SourceHasDealtCombatDamage`
     * is this predicate under `SourceMatches` (Ruric Thar, Magecrusher). [to] narrows the recipient
     * kind — `DamageRecipientKind.Player` for "has dealt combat damage to a player"
     * (`Conditions.SourceHasDealtCombatDamageToPlayer`).
     */
    fun hasDealtCombatDamage(
        to: com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind =
            com.wingedsheep.sdk.scripting.predicates.DamageRecipientKind.Any
    ) = withStatePredicate(StatePredicate.HasDealtDamage(combatOnly = true, recipient = to))

    /**
     * Must be in the same combat band as the effect's source (the source itself, or a band-mate
     * sharing its band id — CR 702.22). Source-relative; only matches while the source attacks.
     */
    fun inSameBandAsSource() = withStatePredicate(StatePredicate.InSameBandAsSource)

    /**
     * Must have dealt combat damage *this turn* to the player who controls the effect's source.
     * Source-relative; cleared at end-of-turn cleanup. Used by "each opponent sacrifices a
     * creature ... that dealt combat damage to you this turn" (Witch-king of Angmar).
     */
    fun dealtCombatDamageToSourceControllerThisTurn() =
        withStatePredicate(StatePredicate.DealtCombatDamageToSourceControllerThisTurn)

    /**
     * Must have dealt damage — combat or noncombat — *this turn* to the player who controls the
     * effect's source. Source-relative. Used by "exile target creature that dealt damage to you this
     * turn" (Reciprocate).
     */
    fun dealtDamageToSourceControllerThisTurn() =
        withStatePredicate(StatePredicate.DealtDamageToSourceControllerThisTurn)

    /**
     * Must be controlled — right now — by a player the effect's *source* dealt combat damage to
     * this turn. Mirror of [dealtCombatDamageToSourceControllerThisTurn]; source-relative and
     * cleared at end-of-turn cleanup. Used by "destroy each nonland permanent … whose controller
     * was dealt combat damage by this creature this turn" (Steel Hellkite).
     */
    fun controllerDealtCombatDamageBySourceThisTurn() =
        withStatePredicate(StatePredicate.ControllerDealtCombatDamageBySourceThisTurn)

    /**
     * Must have been dealt damage this turn by the effect's source. Source-relative; stops matching
     * once a permanent source leaves the battlefield, or a spell source is cast again. Used by "if a
     * creature dealt damage by this creature this turn would die, exile it instead" (Frostwielder,
     * Kumano) and by a resolving spell's "creatures dealt damage by this" (Falling Star).
     */
    fun wasDealtDamageBySourceThisTurn() =
        withStatePredicate(StatePredicate.WasDealtDamageBySourceThisTurn)

    /**
     * Must have **dealt** damage this turn to the effect's source — the mirror of
     * [wasDealtDamageBySourceThisTurn], read off the candidate's own record so it still matches
     * after the source has died. "Each creature that dealt damage to it this turn" (Brine Hag).
     */
    fun dealtDamageToSourceThisTurn() =
        withStatePredicate(StatePredicate.DealtDamageToSourceThisTurn)

    /**
     * Must have been dealt damage this turn by a source matching [sourceFilter] as it stood when it
     * dealt the damage — including sources that have since left the battlefield. "If a creature
     * dealt damage this turn by a source you controlled would die, exile it instead" (Etching of
     * Kumano) is `Creature.wasDealtDamageThisTurnBy(GameObjectFilter.Any.youControl())`.
     */
    fun wasDealtDamageThisTurnBy(sourceFilter: GameObjectFilter) =
        withStatePredicate(StatePredicate.WasDealtDamageThisTurnBy(sourceFilter))

    /**
     * The candidate's controller satisfies [condition], with the condition's "you" bound to that
     * controller rather than to the ability's — Seasinger's "target creature whose controller
     * controls an Island" is `controllerMeets(Conditions.YouControl(Island))`.
     */
    fun controllerMeets(condition: com.wingedsheep.sdk.scripting.conditions.Condition) =
        withStatePredicate(StatePredicate.ControllerMeets(condition))

    /** Must be blocking */
    fun blocking() = withStatePredicate(StatePredicate.IsBlocking)

    /**
     * Must be an attacker with blocked status, even after its last blocker leaves combat.
     * Leaving combat or an explicit unblock effect ends that status (CR 509.1h).
     * See [StatePredicate.IsBlocked].
     */
    fun blocked() = withStatePredicate(StatePredicate.IsBlocked)

    /** Must be an attacker with unblocked status after blockers are declared. See [StatePredicate.IsUnblocked]. */
    fun unblocked() = withStatePredicate(StatePredicate.IsUnblocked)

    /**
     * Must be blocking the effect's source (CR 509). Source-relative; only matches the source's
     * own blockers. "Whenever this becomes blocked, it deals N damage to each creature blocking it."
     */
    fun blockingSource() = withStatePredicate(StatePredicate.IsBlockingSource)

    /**
     * Must be an attacker the effect's source is blocking (CR 509) — the reverse of
     * [blockingSource]. Source-relative. "…by creatures it's blocking" (Wall of Vapor).
     */
    fun blockedBySource() = withStatePredicate(StatePredicate.IsBlockedBySource)

    /**
     * Must be blocking the effect's source **or** blocked by it (CR 509), read live from combat
     * state. Source-relative. "Each creature blocking or blocked by this creature" (Spitting Slug).
     */
    fun blockingOrBlockedBySource() = withStatePredicate(StatePredicate.IsCombatPairedWithSource)

    /**
     * Blocking the entity the enclosing `ForEachInGroup` is iterating over — Tidal Flats'
     * "creatures you control blocking that creature".
     */
    fun blockingIterationEntity() = withStatePredicate(StatePredicate.IsBlockingIterationEntity)

    /** [blockingEntity] in either direction: blocking [reference], or blocked by it. */
    fun blockingOrBlockedBy(reference: EffectTarget.SingleEntity) =
        withStatePredicate(StatePredicate.IsBlockingEntity(reference, eitherDirection = true))

    /**
     * Blocking the creature [reference] names (CR 509), read live — "each creature blocking it"
     * when "it" is a role such as the triggering creature (Ib Halfheart, Goblin Tactician). Gather
     * before a removal in the same resolution to hold the group across it.
     */
    fun blockingEntity(reference: EffectTarget.SingleEntity) =
        withStatePredicate(StatePredicate.IsBlockingEntity(reference))

    /**
     * Must be a token created by the effect's source permanent (CR 111 provenance), recognized via
     * the source's stamped `CreatedByComponent`. "Tokens created with this creature" (Tetravus).
     */
    fun createdBySource() = withStatePredicate(StatePredicate.CreatedBySource)

    /**
     * Not the target of an ability on the stack from another permanent sharing the effect source's
     * name. Goblin Artisans: "counter target artifact spell you control that isn't the target of an
     * ability from another creature named Goblin Artisans."
     */
    fun notTargetedByAbilityFromSameNamedSource() =
        withStatePredicate(StatePredicate.NotTargetedByAbilityFromSameNamedSource)

    /**
     * Must NOT be the permanent the effect's source is attached to (its enchanted/equipped
     * creature). "Other than enchanted creature" exclusions on Aura/Equipment edicts — e.g.
     * Sporogenic Infection's "sacrifices a creature of their choice other than enchanted creature".
     */
    fun notAttachedToBySource() = withStatePredicate(StatePredicate.Not(StatePredicate.IsAttachedToBySource))

    /** Must not be held phased out by the effect's source — see [StatePredicate.PhasedOutBySource]. */
    fun notPhasedOutBySource() = withStatePredicate(StatePredicate.Not(StatePredicate.PhasedOutBySource))

    /**
     * Must BE the permanent the effect's source is attached to (its enchanted/equipped
     * permanent). Source-relative — scopes a static ability on an Aura/Equipment to just its
     * host, e.g. Stuck in Summoner's Sanctum's "enchanted permanent's activated abilities can't
     * be activated" via [com.wingedsheep.sdk.scripting.PreventActivatedAbilities].
     */
    fun attachedToBySource() = withStatePredicate(StatePredicate.IsAttachedToBySource)

    /**
     * Must BE the effect's source permanent itself — the [GameObjectFilter] counterpart of
     * `GroupFilter`'s `Scope.Self`. Scopes a filter-carrying static ability to the very
     * permanent that carries it: granting
     * [PreventActivatedAbilities][com.wingedsheep.sdk.scripting.PreventActivatedAbilities]
     * with this filter locks the *holder's own* activated abilities (Braided Net's
     * "Its activated abilities can't be activated for as long as it remains tapped").
     */
    fun sourceItself() = withStatePredicate(StatePredicate.IsSource)

    /**
     * Must NOT be the effect's source permanent — the negation of [sourceItself], and the
     * [GameObjectFilter] counterpart of `GroupFilter`/`TargetFilter`'s `excludeSelf`. Needed
     * wherever "other [permanents]" has to be expressed as a bare `GameObjectFilter` rather
     * than a group/target filter — e.g. a `Recipient.Object` on a damage replacement
     * ("prevent all noncombat damage that would be dealt to *other* creatures you control",
     * Crystal Barricade).
     */
    fun notSourceItself() = withStatePredicate(StatePredicate.Not(StatePredicate.IsSource))

    /**
     * Must BE an Aura/Equipment attached to the effect's source permanent — the mirror of
     * [attachedToBySource]. Source-relative — scopes a static ability on the *host* to its own
     * attachments, e.g. Cloud, Midgar Mercenary's "an Equipment attached to it".
     */
    fun attachedToSource() = withStatePredicate(StatePredicate.IsAttachedToSource)

    /**
     * Must NOT be an Aura/Equipment attached to the effect's source permanent — the negation of
     * [attachedToSource].
     */
    fun notAttachedToSource() = withStatePredicate(StatePredicate.Not(StatePredicate.IsAttachedToSource))

    /**
     * Must NOT be the *granting permanent* of the resolving ability — excludes exactly the
     * Equipment/Aura/permanent whose static ability granted the ability (read from the evaluation
     * context's `granterId`, CR 201.5a). Backs "an artifact other than [this granting Equipment]"
     * on a granted triggered ability whose source is the equipped creature (Dire Blunderbuss's
     * "sacrifice an artifact other than Dire Blunderbuss"): unlike [notAttachedToSource] it
     * excludes only the specific granter, leaving other attachments and same-named copies legal.
     */
    fun notGrantingPermanent() = withStatePredicate(StatePredicate.Not(StatePredicate.IsGrantingPermanent))

    /**
     * Must NOT be the object [reference] names — "another nonland permanent" where "another" is
     * relative to a target rather than the source (Torment of Venom: other than the target
     * creature, `EffectTarget.ContextTarget(0)`). See [StatePredicate.IsEntity].
     */
    fun otherThan(reference: EffectTarget.SingleEntity) =
        withStatePredicate(StatePredicate.Not(StatePredicate.IsEntity(reference)))

    /**
     * Must NOT be the triggering entity of the resolving trigger — "any target other than that
     * permanent" (Toralf, God of Fury). See [StatePredicate.IsTriggeringEntity].
     */
    fun notTriggeringEntity() = withStatePredicate(StatePredicate.Not(StatePredicate.IsTriggeringEntity))

    /**
     * Must be attached to a permanent matching [hostFilter] (general form of attachment matching —
     * the host filter may carry a controller predicate, e.g. "a creature you control"). Used by
     * Stolen Uniform's reflexive "if it's attached to a creature you control" guard.
     */
    fun attachedTo(hostFilter: GameObjectFilter) = withStatePredicate(StatePredicate.AttachedTo(hostFilter))

    /**
     * Must have at least one permanent attached that matches [attachmentFilter] — the inverse of
     * [attachedTo]. Chains through an attachment: `Creature.hasAttached(Any.attachedToBySource())`
     * is "the creature the permanent this source enchants is attached to" (Artificer's Hex).
     * See [StatePredicate.HasAttached].
     */
    fun hasAttached(attachmentFilter: GameObjectFilter) = withStatePredicate(StatePredicate.HasAttached(attachmentFilter))

    /** Must be attacking or blocking */
    fun attackingOrBlocking() =
        withStatePredicate(StatePredicate.Or(listOf(StatePredicate.IsAttacking, StatePredicate.IsBlocking)))

    /** Must be attacking, blocking, or tapped */
    fun attackingOrBlockingOrTapped() =
        withStatePredicate(
            StatePredicate.Or(listOf(StatePredicate.IsAttacking, StatePredicate.IsBlocking, StatePredicate.IsTapped))
        )

    /** Must have entered the battlefield this turn */
    fun enteredThisTurn() = withStatePredicate(StatePredicate.EnteredThisTurn())

    /** Entered the battlefield since your last turn ended (Premature Burial). */
    fun enteredSinceYourLastTurnEnded() = withStatePredicate(StatePredicate.EnteredSinceYourLastTurnEnded)
    fun activatedThisTurn() = withStatePredicate(StatePredicate.ActivatedThisTurn)

    /**
     * Must currently be in a graveyard *and* have been put there from the battlefield
     * during the current turn. Used by LTR's Samwise the Stouthearted / Lobelia
     * Sackville-Baggins. See [StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn].
     */
    fun putIntoGraveyardFromBattlefieldThisTurn() =
        withStatePredicate(StatePredicate.PutIntoGraveyardFromBattlefieldThisTurn)

    /**
     * Must currently be in a graveyard *and* have been put there during the current turn,
     * from any zone. The zone-agnostic sibling of [putIntoGraveyardFromBattlefieldThisTurn],
     * used by FDN's Abyssal Harvester. See [StatePredicate.PutIntoGraveyardThisTurn].
     */
    fun putIntoGraveyardThisTurn() = withStatePredicate(StatePredicate.PutIntoGraveyardThisTurn)

    /**
     * Must currently be in a graveyard *and* have been milled this turn (Raul, Trouble Shooter;
     * Tato Farmer). See [StatePredicate.MilledThisTurn].
     */
    fun milledThisTurn() = withStatePredicate(StatePredicate.MilledThisTurn)
    fun surveilledThisTurn() = withStatePredicate(StatePredicate.SurveilledThisTurn)
    fun turnedFaceUpThisTurn() = withStatePredicate(StatePredicate.TurnedFaceUpThisTurn)

    /**
     * Must currently be in a graveyard *and* have been discarded this turn (Shadow of the Grave).
     * See [StatePredicate.DiscardedThisTurn].
     */
    fun discardedThisTurn() = withStatePredicate(StatePredicate.DiscardedThisTurn)

    /**
     * Must currently be in a graveyard *and* have been put there during the current combat phase.
     * See [StatePredicate.PutIntoGraveyardThisCombat].
     */
    fun putIntoGraveyardThisCombat() = withStatePredicate(StatePredicate.PutIntoGraveyardThisCombat)

    /**
     * Must *not* have been put into a graveyard during the current combat phase — Storrev,
     * Devkarin Lich's "card in your graveyard that wasn't put there this combat".
     */
    fun notPutIntoGraveyardThisCombat() =
        withStatePredicate(StatePredicate.Not(StatePredicate.PutIntoGraveyardThisCombat))

    /**
     * Must currently be in a hand *and* have been drawn this turn (Sylvan Library). See
     * [StatePredicate.DrawnThisTurn].
     */
    fun drawnThisTurn() = withStatePredicate(StatePredicate.DrawnThisTurn)

    /** Must be saddled (CR 702.171b) */
    fun saddled() = withStatePredicate(StatePredicate.IsSaddled)

    /** Must be suspected (CR 701.60a) — see [StatePredicate.IsSuspected]. */
    fun suspected() = withStatePredicate(StatePredicate.IsSuspected)

    fun goaded() = withStatePredicate(StatePredicate.IsGoaded)

    /** Must have the solved designation (CR 719.3b) — see [StatePredicate.IsSolved]. */
    fun solved() = withStatePredicate(StatePredicate.IsSolved)

    /** Must have the renowned designation (CR 702.112b) — see [StatePredicate.IsRenowned]. */
    fun renowned() = withStatePredicate(StatePredicate.IsRenowned)

    fun inSector(sector: com.wingedsheep.sdk.core.Sector) = withStatePredicate(StatePredicate.InSector(sector))

    /** Must have the monstrous designation (CR 701.37b) — see [StatePredicate.IsMonstrous]. */
    fun monstrous() = withStatePredicate(StatePredicate.IsMonstrous)

    /** Must be an embalmed token (CR 702.128b) — see [StatePredicate.IsEmbalmed]. */
    fun embalmed() = withStatePredicate(StatePredicate.IsEmbalmed)

    /**
     * Must have crewed (CR 702.122) or saddled (CR 702.171) the effect's source permanent this
     * turn. Source-relative — see [StatePredicate.CrewedOrSaddledSourceThisTurn].
     */
    fun crewedOrSaddledSourceThisTurn() = withStatePredicate(StatePredicate.CrewedOrSaddledSourceThisTurn)

    /**
     * Must be a Vehicle/Mount that the effect's source creature crewed (CR 702.122) or saddled
     * (CR 702.171) this turn. Source-relative mirror of [crewedOrSaddledSourceThisTurn] — see
     * [StatePredicate.CrewedOrSaddledBySourceThisTurn].
     */
    fun crewedOrSaddledBySourceThisTurn() = withStatePredicate(StatePredicate.CrewedOrSaddledBySourceThisTurn)

    /** Must be face-down */
    fun faceDown() = withStatePredicate(StatePredicate.IsFaceDown)

    /** Must be face-up (not face-down) */
    fun faceUp() = withStatePredicate(StatePredicate.IsFaceUp)

    /** Must be a commander — any player's (CR 903.3) — see [StatePredicate.IsCommander] */
    fun commander() = withStatePredicate(StatePredicate.IsCommander)

    /** Must be a transformed permanent (back face up, CR 701.27g) — see [StatePredicate.IsTransformed] */
    fun transformed() = withStatePredicate(StatePredicate.IsTransformed)

    /** Must have a morph ability */
    fun withMorph() = withStatePredicate(StatePredicate.HasMorphAbility)

    /**
     * Must have a printed disguise ability (CR 702.168) — see [StatePredicate.HasDisguiseAbility].
     * Zone-independent, and independent of whether the object is currently face down.
     */
    fun withDisguise() = withStatePredicate(StatePredicate.HasDisguiseAbility)

    /**
     * Must have a counter of the specified type — or, with [atLeast], that many or more of them
     * ("with three or more +1/+1 counters on them": `withCounter(PLUS_ONE_PLUS_ONE, atLeast = 3)`).
     */
    fun withCounter(counterType: CounterType, atLeast: Int = 1) =
        withStatePredicate(StatePredicate.HasCounter(counterType, atLeast))

    /** Must have a sticker on it, of [kind] when given. */
    fun withSticker(kind: com.wingedsheep.sdk.model.StickerKind? = null) =
        withStatePredicate(StatePredicate.HasSticker(kind))

    /** Must not have a counter of the specified type. Other counter types are allowed. */
    fun withoutCounter(counterType: CounterType) =
        withStatePredicate(StatePredicate.Not(StatePredicate.HasCounter(counterType)))

    /** [counterType] counters can be put on it. For the choices of a cost that puts them there. */
    fun canReceiveCounter(counterType: CounterType) =
        withStatePredicate(StatePredicate.CanReceiveCounter(counterType))

    /** Must have any counter of any type */
    fun withAnyCounter() = withStatePredicate(StatePredicate.HasAnyCounter)

    /** Must have no counters of any type ("with no counters on it" — Heartless Act). */
    fun withoutCounters() = withStatePredicate(StatePredicate.Not(StatePredicate.HasAnyCounter))

    /** Must have the greatest power among creatures its controller controls */
    fun hasGreatestPower() = withStatePredicate(StatePredicate.HasGreatestPower)

    /**
     * Must have the least power among *all* creatures on the battlefield (global, both players).
     * On a tie every minimum-power creature matches — pair with a "choose one" selection to break
     * the tie (Drop of Honey).
     */
    fun hasLeastPowerAmongAllCreatures() = withStatePredicate(StatePredicate.HasLeastPowerAmongAllCreatures)

    /**
     * Must have the greatest mana value among *all* creatures on the battlefield (global, both
     * players). On a tie every maximum-mana-value creature matches (Favor of the Mighty).
     */
    fun hasGreatestManaValueAmongAllCreatures() =
        withStatePredicate(StatePredicate.HasGreatestManaValueAmongAllCreatures)

    /** Must have the least mana value among battlefield permanents matching [candidates]. */
    fun hasLeastManaValueAmong(candidates: GameObjectFilter) =
        withStatePredicate(StatePredicate.HasLeastManaValueAmong(candidates))

    /** Must have the least power among creatures its controller controls */
    fun hasLeastPower() = withStatePredicate(StatePredicate.HasLeastPower)

    /** Must be its controller's Ring-bearer (CR 701.54). */
    fun ringBearer() = withStatePredicate(StatePredicate.IsRingBearer)

    /** Must be soulbond-paired with another creature (CR 702.95b). */
    fun paired() = withStatePredicate(StatePredicate.IsPaired)

    /** Must **not** be soulbond-paired — the "unpaired creature" of CR 702.95b. */
    fun unpaired() = withStatePredicate(StatePredicate.Not(StatePredicate.IsPaired))

    /**
     * Must be soulbond-paired with a creature matching [partner] — "unless it's paired with a
     * creature with soulbond" (Flowering Lumberknot). See [StatePredicate.IsPairedWith].
     */
    fun pairedWith(partner: GameObjectFilter) = withStatePredicate(StatePredicate.IsPairedWith(partner))

    /**
     * Must be soulbond-paired with the creature [reference] names — "the creature paired with the
     * target creature" (Joint Assault, its `target(...)` handle).
     */
    fun pairedWith(reference: EffectTarget.SingleEntity) =
        pairedWith(GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(reference)))

    /**
     * Must have blocked, or been blocked by, a creature matching [partner] this turn — as that
     * creature stood when the block was declared: "target creature that blocked or was blocked by a
     * legendary creature this turn" (You Cannot Pass!, `Creature.legendary()`), "… by a Zombie this
     * turn" (Time to Reflect, `Creature.withSubtype("Zombie")`).
     */
    fun blockedOrWasBlockedByThisTurn(partner: GameObjectFilter) =
        withStatePredicate(StatePredicate.BlockPairedWithMatchingThisTurn(partner, BlockDirection.EITHER))

    /** "Was blocked this turn" is attacker-side history, unlike [blockedThisTurn]. */
    fun wasBlockedThisTurn() =
        withStatePredicate(StatePredicate.BlockPairedWithMatchingThisTurn(GameObjectFilter.Any, BlockDirection.BLOCKED_BY))

    /**
     * Must have blocked, or been blocked by, the creature [reference] names this turn — "all
     * creatures that blocked or were blocked by it this turn" (Gaze of the Gorgon).
     */
    fun blockedOrWasBlockedByThisTurn(reference: EffectTarget.SingleEntity) =
        withStatePredicate(StatePredicate.BlockPairedWithEntity(reference, BlockDirection.EITHER))

    /**
     * Must have been blocked by the creature [reference] names this turn — "all creatures that were
     * blocked by that creature this turn" (Glyph of Doom), "target creature that target Wall blocked
     * this turn" (Glyph of Delusion).
     */
    fun wasBlockedByThisTurn(reference: EffectTarget.SingleEntity) =
        withStatePredicate(StatePredicate.BlockPairedWithEntity(reference, BlockDirection.BLOCKED_BY))

    /**
     * Must have been blocked by the creature [reference] names during the combat in progress —
     * "each creature it blocked this combat" (Cathedral Membrane). Unlike the live
     * `IsBlockedBySource`, it keeps matching after the pairing ends (the blocker died or either
     * creature was removed from combat); a block from an earlier combat this turn doesn't count.
     */
    fun wasBlockedByThisCombat(reference: EffectTarget.SingleEntity) =
        withStatePredicate(
            StatePredicate.BlockPairedWithEntity(reference, BlockDirection.BLOCKED_BY, BlockHistoryWindow.THIS_COMBAT)
        )

    /** Must have at least one Equipment attached */
    fun equipped() = withStatePredicate(StatePredicate.IsEquipped)

    /**
     * Must have at least one Aura attached — "enchanted creature" as a group adjective. Compose with
     * [youControl] for "enchanted creatures you control" (A Tale for the Ages); the Aura's own
     * controller is irrelevant. See [StatePredicate.IsEnchanted].
     */
    fun enchanted() = withStatePredicate(StatePredicate.IsEnchanted)

    /**
     * Must have at least one attached Aura controlled by [auraController] — the aura-control-scoped
     * form of [enchanted] ("enchanted by Auras you control", Archon of the Wild Rose). Compose with
     * [youControl] to constrain the enchanted permanent's controller too; the two bind to different
     * objects. See [StatePredicate.IsEnchantedByAura].
     */
    fun enchantedByAura(auraController: ControllerPredicate = ControllerPredicate.ControlledByYou) =
        withStatePredicate(StatePredicate.IsEnchantedByAura(auraController))

    /**
     * A battle protected by [protector] — "battle an opponent protects" (Joyful Stormsculptor),
     * "battle that player protects" (Rampaging Raptor). Compose with a battle type filter; the
     * [ControllerPredicate] is evaluated against the protecting player, not the controller. See
     * [StatePredicate.IsProtectedBy].
     */
    fun protectedBy(protector: ControllerPredicate = ControllerPredicate.ControlledByOpponent) =
        withStatePredicate(StatePredicate.IsProtectedBy(protector))

    /**
     * Must be marked as a "warped card in exile" (CR 702.185b) — i.e., the
     * engine wrote a `WarpExiledComponent` when the warped permanent left the
     * battlefield at end of turn. Use this when filtering candidates in the
     * exile zone for costs like Close Encounter.
     */
    fun warpExiled() = withStatePredicate(StatePredicate.IsWarpExiled)

    /**
     * Must be a foretold card (CR 702.143) — a card in exile foretold by its owner. Use with an
     * exile-zone filter for "foretold cards you own in exile".
     */
    fun foretold() = withStatePredicate(StatePredicate.IsForetold)

    /**
     * Must be a suspended card (CR 702.62b) — in exile, with suspend and a time counter on it.
     * Use with an exile-zone filter ("suspended card you own").
     */
    fun suspended() = withStatePredicate(StatePredicate.IsSuspended)

    /**
     * Must be a card exiled by the effect's source permanent (recorded in the source's
     * `LinkedExileComponent`). Source-relative — use when filtering candidates in the exile zone
     * for "target card exiled with ~" reanimation abilities (The Darkness Crystal).
     */
    fun exiledWithSource() = withStatePredicate(StatePredicate.ExiledWithSource)

    /**
     * Must be a card in exile that a spell or ability controlled by the evaluating player exiled —
     * "if it was exiled by an ability you controlled" (Evelyn, the Covetous). Player-relative, where
     * [exiledWithSource] is source-relative.
     */
    fun exiledByYou() = withStatePredicate(StatePredicate.ExiledByYou)

    /**
     * Must be a permanent on the battlefield that was cast for its warp cost
     * (CR 702.185) — i.e., the engine wrote a `WarpedComponent` when the
     * warped spell resolved. Use this to gate effects on warp-cast permanents,
     * e.g. Full Bore's conditional trample + haste branch.
     */
    fun castForWarp() = withStatePredicate(StatePredicate.WasCastForWarp)

    /**
     * Must be a spell on the stack that was cast — from [fromZone] when set, from anywhere when
     * null. Reads the engine's stamped `SpellOnStackComponent.castFromZone`; a copy put onto the
     * stack wasn't cast (CR 707.10). See [StatePredicate.WasCast].
     */
    fun cast(fromZone: Zone? = null) = withStatePredicate(StatePredicate.WasCast(fromZone))

    /**
     * Must be a spell on the stack that was the [n]th spell cast this turn, counting every player's
     * spells — Second Guess's "target spell that's the second spell cast this turn" is
     * `TargetFilter.SpellOnStack.nthSpellCastThisTurn(2)`. See [StatePredicate.WasCast].
     */
    fun nthSpellCastThisTurn(n: Int) = withStatePredicate(StatePredicate.WasCast(nthSpellThisTurn = n))

    /**
     * Must be a spell on the stack that was *not* cast — not from [fromZone] when set, not at all
     * (a copy) when null. Backs Wash Away's "counter target spell that wasn't cast from its
     * owner's hand" (`Zone.HAND`) and Errant, Street Artist's "copy target spell you control that
     * wasn't cast" (no zone). On a battlefield-entry `RedirectZoneChange` it is the entering
     * object that wasn't cast — Containment Priest's "if a nontoken creature would enter and it
     * wasn't cast, exile it instead".
     */
    fun notCast(fromZone: Zone? = null) =
        withStatePredicate(StatePredicate.Not(StatePredicate.WasCast(fromZone)))

    /**
     * Must be a spell or ability on the stack with exactly one chosen target — "target instant or
     * sorcery spell with a single target" (Hydroelectric Specimen). See [StatePredicate.HasSingleTarget].
     */
    fun withSingleTarget() = withStatePredicate(StatePredicate.HasSingleTarget)

    /** "With one or more targets" (Wyll's Reversal). */
    fun withTargets() = withStatePredicate(StatePredicate.HasTargets)

    // =============================================================================
    // Fluent Builder Methods - Controller Predicates
    // =============================================================================

    /** Must be controlled by you */
    fun youControl() = withControllerPredicate(ControllerPredicate.ControlledByYou)

    /** Must be controlled by an opponent — never a teammate (CR 102.3). "You don't control" is [youDontControl]. */
    fun opponentControls() = withControllerPredicate(ControllerPredicate.ControlledByOpponent)

    /**
     * "… you don't control": anyone else's, a teammate's included — wider than [opponentControls] in a
     * team game. Use whichever of the two the card prints.
     */
    fun youDontControl() = withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.ControlledByYou))

    /** "Your team controls" includes you and all your teammates (CR 102.3). */
    fun yourTeamControls() = withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.ControlledByOpponent))

    /** Controlled by any player (no controller scope) */
    fun anyController() = withControllerPredicate(ControllerPredicate.ControlledByAny)

    /**
     * Controlled by the player the asking ability's *source* Aura is attached to — "creatures
     * enchanted player controls" (Radiant Restraints). The attachment-scoped controller sibling of
     * [StatePredicate.IsAttackingEnchantedPlayer]: every other controller scope here resolves
     * against the ability's own controller, which for a curse is exactly the wrong player.
     *
     * A named recipe over [ControllerPredicate.ControlledByReferencedPlayer], not a new predicate —
     * `PlayerRef(Player.EnchantedPlayer)` already names the player; this only spares every curse
     * from spelling out the reference and gives the shape a searchable name.
     *
     * Fails closed when the source isn't an Aura attached to a player, so a curse that has fallen
     * off (or a filter asked with no source in scope) matches nothing rather than everything.
     */
    fun controlledByEnchantedPlayer() = withControllerPredicate(
        ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.PlayerRef(Player.EnchantedPlayer))
    )

    /** Must be controlled by the active player (the player whose turn it is) */
    fun controlledByActivePlayer() = withControllerPredicate(ControllerPredicate.ControlledByActivePlayer)

    fun defendingPlayerControls() = withControllerPredicate(ControllerPredicate.ControlledByDefendingPlayer)

    /** Must be controlled by the target opponent */
    fun targetOpponentControls() = withControllerPredicate(ControllerPredicate.ControlledByTargetOpponent)

    /** Must be controlled by the target player */
    fun targetPlayerControls() = withControllerPredicate(ControllerPredicate.ControlledByTargetPlayer)

    /**
     * Must be controlled by the player referenced by [target].
     *
     * Preferred over [targetPlayerControls] when a spell declares the player target
     * explicitly (e.g., `val p = target(Targets.Player)`) and threads
     * that reference into the filter — avoids relying on implicit "first player target"
     * resolution.
     */
    fun targetPlayerControls(target: EffectTarget) =
        withControllerPredicate(ControllerPredicate.ControlledByReferencedPlayer(target))

    /** Controlled by an opponent of the referenced player, including in team games. */
    fun opponentOfTargetPlayerControls(target: EffectTarget) =
        withControllerPredicate(ControllerPredicate.ControlledByReferencedPlayer(target, opponentOf = true))

    /** Must be owned by you (for cards in graveyards/exile that don't have controllers) */
    fun ownedByYou() = withControllerPredicate(ControllerPredicate.OwnedByYou)

    /** Must be owned by an opponent (for cards in graveyards/exile that don't have controllers) */
    fun ownedByOpponent() = withControllerPredicate(ControllerPredicate.OwnedByOpponent)

    /** "… you don't own": anyone else's, a teammate's included (see [youDontControl]). */
    fun youDontOwn() = withControllerPredicate(ControllerPredicate.Not(ControllerPredicate.OwnedByYou))

    /**
     * Must be owned by the player referenced by [target] — `ownedBy(PlayerRef(Player.OwnerOfSource))`
     * is "with the same owner as this" (a mutating spell's target, CR 702.140a).
     */
    fun ownedBy(target: EffectTarget) =
        withControllerPredicate(ControllerPredicate.OwnedByReferencedPlayer(target))

    /**
     * Must be owned by the target player (Hurkyl's Recall — "all artifacts target player owns").
     * Matches the card's immutable owner, so it captures battlefield permanents the target owns
     * even when another player controls them.
     */
    fun ownedByTargetPlayer() = withControllerPredicate(ControllerPredicate.OwnedByTargetPlayer)

    /**
     * Must be owned by the trigger's associated player — the damaged player for a combat/damage
     * trigger (Fire Lord Sozin — "creature cards … from that player's graveyard"). Matches the
     * card's immutable owner, so it captures cards in a graveyard the triggering player owns.
     */
    fun ownedByTriggeringPlayer() = withControllerPredicate(ControllerPredicate.OwnedByTriggeringPlayer)

    /**
     * Must be controlled by the trigger's associated player — the damaged player for a combat/damage
     * trigger (Dreadmaw's Ire — "destroy target artifact that player controls"). Reads projected
     * control, so it tracks control-changing effects, unlike the owner-based
     * [ownedByTriggeringPlayer].
     */
    fun controlledByTriggeringPlayer() =
        withControllerPredicate(ControllerPredicate.ControlledByTriggeringPlayer)

    /**
     * Must match [predicate] on the controller/owner axis. The entry point for *composed*
     * predicates ([ControllerPredicate.And] / [ControllerPredicate.Or] / [ControllerPredicate.Not])
     * — e.g. "permanents you own but don't control":
     * `withControllerPredicate(ControllerPredicate.And(listOf(OwnedByYou, ControlledByOpponent)))`.
     * For the plain single predicates, prefer the named builders ([youControl],
     * [opponentControls], [ownedByYou], …).
     */
    fun withControllerPredicate(predicate: ControllerPredicate): Self =
        mapObjectFilter { it.copy(controllerPredicate = predicate) }

}
