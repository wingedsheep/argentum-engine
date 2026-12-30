package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaType
import com.wingedsheep.sdk.scripting.costs.CardMeasure
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.AttachmentKind
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.ContextPropertyKey
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.sdk.scripting.values.ManaPayment
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.TurnTracker

/**
 * Convenience factory for common DynamicAmount expressions.
 *
 * These build on the generic AggregateBattlefield/AggregateZone/math primitives
 * without adding to the sealed hierarchy.
 *
 * Usage:
 * ```kotlin
 * DynamicAmounts.battlefield(Player.You).count()
 * DynamicAmounts.battlefield(Player.You).maxManaValue()
 * DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower()
 * DynamicAmounts.creaturesYouControl()
 * DynamicAmounts.landsYouControl()
 * ```
 */
object DynamicAmounts {
    /** A number noted while drafting. */
    fun draftCount(ability: com.wingedsheep.sdk.model.DraftAbility): DynamicAmount = DynamicAmount.DraftCount(ability)

    /** Graveyard order is oldest first; newly arrived cards are above older cards. */
    fun cardsAboveInGraveyard(entity: EffectTarget.SingleEntity = EffectTarget.Self,
                             filter: GameObjectFilter = GameObjectFilter.Any): DynamicAmount =
        DynamicAmount.GraveyardRelativeCount(entity, above = true, filter)

    fun cardsBelowInGraveyard(entity: EffectTarget.SingleEntity = EffectTarget.Self,
                             filter: GameObjectFilter = GameObjectFilter.Any): DynamicAmount =
        DynamicAmount.GraveyardRelativeCount(entity, above = false, filter)


    // =========================================================================
    // Constants, X, and the number of cards in a zone
    // =========================================================================

    /**
     * A constant. Most facades that take an amount also take an `Int` directly — `DrawCards(2)`,
     * `CardSource.TopOfLibrary(3)`, `x + 1` — so this is for the slots that only take a
     * [DynamicAmount] (a stat bonus beside a dynamic one, a `Conditional` branch beside a dynamic one).
     */
    fun fixed(amount: Int): DynamicAmount = DynamicAmount.Fixed(amount)

    /** Number of times this player actually searched their own library this turn. */
    fun librarySearchesThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.LIBRARY_SEARCHES)

    /** X — the value chosen for X as this spell was cast or this ability was activated. */
    fun xValue(): DynamicAmount = DynamicAmount.XValue

    /**
     * The X paid when this permanent was cast, read after it has resolved — "enters with X +1/+1
     * counters", "when this enters, … X" ([DynamicAmount.CastX]).
     */
    fun castX(): DynamicAmount = DynamicAmount.CastX

    /**
     * A number frozen as this spell was cast by its `captureAtCast(name, amount)` declaration —
     * "for each modified creature you controlled as you cast this spell" ([DynamicAmount.CapturedAtCast]).
     */
    fun capturedAtCast(captureName: String): DynamicAmount = DynamicAmount.CapturedAtCast(captureName)

    /** A number the source locked in as it was cast (a chosen number, a blight amount, …). */
    fun castChoice(slot: com.wingedsheep.sdk.scripting.ChoiceSlot): DynamicAmount = DynamicAmount.CastChoice(slot)

    /**
     * The number of creatures that convoked this object (CR 702.51c) — Knight-Errant of Eos,
     * Ancient Imperiosaur. Counts every creature tapped for convoke, including any that has since
     * left the battlefield; 0 when it wasn't convoked.
     */
    fun convokedCreatureCount(): DynamicAmount =
        DynamicAmount.CastChoice(com.wingedsheep.sdk.scripting.ChoiceSlot.CONVOKED_CREATURES)

    /**
     * A number an earlier effect of this resolution stored under [name] (a fight's excess damage,
     * a clash's mana values, a guess). Inside `Effects.Pipeline { }` read the step's `NumberSlot`
     * instead.
     */
    fun storedNumber(name: String): DynamicAmount = DynamicAmount.VariableReference(name)

    /** The number of cards [player] has in [zone] matching [filter]. */
    fun count(player: Player, zone: Zone, filter: GameObjectFilter = GameObjectFilter.Any): DynamicAmount =
        if (zone == Zone.BATTLEFIELD) DynamicAmount.AggregateBattlefield(player, filter)
        else DynamicAmount.AggregateZone(player, zone, filter)

    // =========================================================================
    // Arithmetic — see DynamicAmountOperators.kt for `+ - * /` and unary minus
    // =========================================================================

    /** [ifTrue] when [condition] holds as the amount is read, otherwise [ifFalse]. */
    fun conditional(
        condition: com.wingedsheep.sdk.scripting.conditions.Condition,
        ifTrue: DynamicAmount,
        ifFalse: DynamicAmount
    ): DynamicAmount = DynamicAmount.Conditional(condition, ifTrue, ifFalse)

    /** [conditional] between two constants ("two if …, otherwise one"). */
    fun conditional(
        condition: com.wingedsheep.sdk.scripting.conditions.Condition,
        ifTrue: Int,
        ifFalse: Int
    ): DynamicAmount = conditional(condition, fixed(ifTrue), fixed(ifFalse))

    /** The greater of [a] and [b]. */
    fun max(a: DynamicAmount, b: DynamicAmount): DynamicAmount = DynamicAmount.Max(a, b)

    /** The lesser of [a] and [b]. */
    fun min(a: DynamicAmount, b: DynamicAmount): DynamicAmount = DynamicAmount.Min(a, b)

    /** [amount], or 0 when it would be negative — for differences that can't go below zero. */
    fun nonNegative(amount: DynamicAmount): DynamicAmount = max(fixed(0), amount)

    /** [base] raised to the [exponent] ("2^X" — Mathemagics). */
    fun pow(base: Int, exponent: DynamicAmount): DynamicAmount = DynamicAmount.Power(base, exponent)

    // =========================================================================
    // Life, players, and mana
    // =========================================================================

    /** [player]'s life total. */
    fun lifeTotal(player: Player): DynamicAmount = DynamicAmount.LifeTotal(player)

    /** The number of players in [scope] ("the number of opponents you have"). */
    fun playerCount(scope: Player = Player.EachOpponent): DynamicAmount = DynamicAmount.PlayerCount(scope)

    fun playersLost(): DynamicAmount = DynamicAmount.PlayerCount(Player.Each, lost = true)

    /** The number of players in [scope] for whom [condition] holds. */
    fun countPlayersWith(scope: Player, condition: com.wingedsheep.sdk.scripting.conditions.Condition): DynamicAmount =
        DynamicAmount.CountPlayersWith(scope, condition)

    /** The greatest value of [inner] (evaluated as each of [players]) — "the most life among players". */
    fun greatestAmongPlayers(inner: DynamicAmount, players: Player = Player.Each): DynamicAmount =
        DynamicAmount.GreatestAmongPlayers(players, inner)

    /** The least value of [inner] (evaluated as each of [players]) — "the player who has the fewest". */
    fun leastAmongPlayers(inner: DynamicAmount, players: Player = Player.Each): DynamicAmount =
        DynamicAmount.LeastAmongPlayers(players, inner)

    /** The total mana spent to cast this spell. */
    fun totalManaSpent(): DynamicAmount = DynamicAmount.TotalManaSpent

    /** The amount of [color] mana spent on X. */
    fun manaSpentOnX(color: Color): DynamicAmount = DynamicAmount.ManaSpentOnX(color)

    /**
     * The amount of [color] mana spent to cast this, across the whole cost. "For each {U}{U} spent
     * to cast it" is `manaOfColorSpent(Color.BLUE, fixedColor = true) / 2`. [payment] reads another
     * recorded cost. [fixedColor]: the card prints the mana symbol, or names no color, so changing a
     * color word doesn't change it.
     */
    fun manaOfColorSpent(
        color: Color,
        payment: ManaPayment = ManaPayment.CAST,
        fixedColor: Boolean = false,
    ): DynamicAmount = DynamicAmount.ManaOfColorSpent(color, payment, fixedColor)

    /** Mana from a [subtype] source spent on the named cast or activation payment. */
    fun manaSpentFromSubtype(
        subtype: Subtype,
        payment: com.wingedsheep.sdk.scripting.values.ManaPayment = com.wingedsheep.sdk.scripting.values.ManaPayment.CAST,
    ): DynamicAmount = DynamicAmount.ManaSpentFromSubtype(subtype, payment)

    /** The amount of mana from snow sources ("{S}") spent to cast this (CR 107.4h). */
    fun snowManaSpent(): DynamicAmount = DynamicAmount.SnowManaSpent

    /** The amount of unspent mana in [player]'s pool — only mana of [color] when one is given. */
    fun unspentMana(player: Player, color: Color? = null): DynamicAmount =
        DynamicAmount.UnspentMana(player, color?.let { ManaType.of(it) })

    /** The amount of unspent mana of [type] in [player]'s pool — [ManaType.COLORLESS] included. */
    fun unspentMana(player: Player, type: ManaType): DynamicAmount =
        DynamicAmount.UnspentMana(player, type)

    /** The greatest number of creatures [player] controls that share a creature type. */
    fun largestSharedCreatureTypeCount(player: Player = Player.You): DynamicAmount =
        DynamicAmount.LargestSharedCreatureTypeCount(player)

    /** The number of creatures in [player]'s party, 0–4 (CR 700.8). */
    fun partySize(player: Player = Player.You): DynamicAmount = DynamicAmount.PartySize(player)

    /** Craft's exiled materials: their total power / total mana value / number of colors. */
    fun craftedMaterialsTotalPower(): DynamicAmount = DynamicAmount.CraftedMaterialsTotalPower
    fun craftedMaterialsTotalManaValue(): DynamicAmount = DynamicAmount.CraftedMaterialsTotalManaValue
    fun craftedMaterialsColorCount(): DynamicAmount = DynamicAmount.CraftedMaterialsColorCount

    // =========================================================================
    // Numbers the triggering event or the resolution carries
    // =========================================================================
    //
    // Each reads one [ContextPropertyKey] off the effect context; the key's own description is the
    // printed phrase ("the damage dealt", "the life gained", …).

    /** The damage dealt by the triggering event ("that much damage"). */
    fun triggerDamageAmount(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_DAMAGE_AMOUNT)

    /** The excess damage (beyond lethal) the triggering event dealt. */
    fun triggerExcessDamageAmount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_EXCESS_DAMAGE_AMOUNT)

    /** The toughness of the creature the triggering damage was dealt to. */
    fun triggerRecipientToughness(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_RECIPIENT_TOUGHNESS)

    /** The current (possibly modified) life gain being replaced. */
    fun replacementLifeGainAmount(): DynamicAmount =
        DynamicAmount.VariableReference(com.wingedsheep.sdk.scripting.ReplaceLifeGainWith.AMOUNT)

    /** The life gained by the triggering event. */
    fun triggerLifeGained(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_LIFE_GAINED)

    /** The life lost by the triggering event. */
    fun triggerLifeLost(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_LIFE_LOST)

    /** The number of cards discarded by the triggering event. */
    fun triggerDiscardCount(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_DISCARD_COUNT)

    /** The most stored dice on the resolving source that share one result. */
    fun mostMatchingStoredDice(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.MOST_MATCHING_STORED_DICE)

    /** The final result of the die roll that triggered this ability. */
    fun triggerDieResult(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_DIE_RESULT)

    /** Highest result of the roll behind a one-or-more-dice trigger (`Triggers.you.rollsDice()`). */
    fun triggerHighestDieResult(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_HIGHEST_DIE_RESULT)

    /** The number the triggering scry looked at. */
    fun triggerScryCount(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_SCRY_COUNT)

    /** The number of cards chosen for the bottom during the triggering scry. */
    fun triggerScryBottomCount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_SCRY_BOTTOM_COUNT)

    /** The number of counters the triggering event put on ("that many"). */
    fun triggerCountersPlaced(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_COUNTERS_PLACED_AMOUNT)

    /** The number of counters the triggering event removed. */
    fun triggerCountersRemoved(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_COUNTERS_REMOVED_AMOUNT)

    /**
     * The number of counters this activated ability's costs removed — "the number of aim counters
     * removed this way" after [Costs.RemoveAllCountersFromGrantingPermanent] /
     * [Costs.RemoveAllCountersFromSelf].
     */
    fun countersRemovedAsCost(): DynamicAmount = DynamicAmount.CountersRemovedAsCost

    /** The amount of mana the triggering mana ability produced ([Triggers.self]`.manaAbilityResolves()`). */
    fun triggerManaProduced(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_MANA_PRODUCED)

    /** The discover value of the triggering discover. */
    fun triggerDiscoverValue(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGER_DISCOVER_VALUE)

    /** Count each resolving object once, regardless of the number of players, guesses or piles. */
    fun guessesOrPilesThisTurn(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.GUESSES_OR_PILES_THIS_TURN)

    /** The mana value of the triggering spell. */
    fun triggeringSpellManaValue(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGERING_SPELL_MANA_VALUE)

    /** The amount of mana spent to cast the triggering spell. */
    fun manaSpentOnTriggeringSpell(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.MANA_SPENT_ON_TRIGGERING_SPELL)

    /** The number of times a mode was chosen for the triggering spell. */
    fun modesChosenOnTriggeringSpell(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.MODES_CHOSEN_ON_TRIGGERING_SPELL)

    /** The number of +1/+1 counters the source had when it left the battlefield. */
    fun lastKnownPlusOneCounters(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.LAST_KNOWN_PLUS_ONE_COUNTER_COUNT)

    /** The number of counters (of any kind) the source had when it left the battlefield. */
    fun lastKnownCounterCount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.LAST_KNOWN_TOTAL_COUNTER_COUNT)

    /** The greatest mana value noted for cards exiled with the source. */
    fun highestExiledManaValueNoted(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.MAX_NOTED_EXILE_MANA_VALUE)

    /** The number of cards exiled with the source (its linked exile). */
    fun linkedExileCardCount(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.LINKED_EXILE_CARD_COUNT)

    /** "The exiled card's power" for the card exiled with the source, or their total if there are several (CR 607.3). */
    fun linkedExileTotalPower(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.LINKED_EXILE_TOTAL_POWER)

    /** "Each kind of counter on [entity]", using last known information once it has left (Blitzball Stadium). */
    fun counterKindsOn(entity: EffectTarget.SingleEntity): DynamicAmount =
        DynamicAmount.EntityProperty(entity, EntityNumericProperty.CounterKindCount)

    /** The number of card types among the cards exiled with the source. */
    fun linkedExileDistinctCardTypeCount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.LINKED_EXILE_DISTINCT_CARD_TYPE_COUNT)

    /** The number of targets this spell or ability has. */
    fun targetCount(): DynamicAmount = DynamicAmount.ContextProperty(ContextPropertyKey.TARGET_COUNT)

    /** Distinct targets of the spell that triggered this ability, including cards and spells. */
    fun triggeringSpellTargetCount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGERING_SPELL_TARGET_COUNT)

    /** The subset of that spell's targets that are permanents or players. */
    fun triggeringSpellPermanentOrPlayerTargetCount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGERING_SPELL_PERMANENT_OR_PLAYER_TARGET_COUNT)

    // =========================================================================
    // Fluent battlefield query builder
    // =========================================================================

    /**
     * Start a fluent query over battlefield permanents.
     *
     * ```kotlin
     * DynamicAmounts.battlefield(Player.You).count()
     * DynamicAmounts.battlefield(Player.You).maxManaValue()
     * DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).maxPower()
     * DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).sumPower()
     * ```
     */
    fun battlefield(player: Player, filter: GameObjectFilter = GameObjectFilter.Any, excludeSelf: Boolean = false) =
        BattlefieldQuery(player, filter, excludeSelf)

    /**
     * An aggregate over the battlefield permanents [player] controls that match [filter] —
     * [excludeSelf] leaves the source out ("the number of *other* creatures you control").
     */
    class BattlefieldQuery(
        private val player: Player,
        private val filter: GameObjectFilter,
        private val excludeSelf: Boolean = false,
        private val withinCollection: String? = null
    ) {
        private fun aggregate(aggregation: Aggregation, property: CardNumericProperty? = null): DynamicAmount =
            DynamicAmount.AggregateBattlefield(
                player, filter, aggregation, property, excludeSelf, withinCollection = withinCollection
            )

        /** Only count objects in the supplied pipeline collection. */
        fun within(cards: CollectionSlot): BattlefieldQuery = BattlefieldQuery(player, filter, excludeSelf, cards.key)

        fun count(): DynamicAmount = aggregate(Aggregation.COUNT)

        fun maxManaValue(): DynamicAmount = aggregate(Aggregation.MAX, CardNumericProperty.MANA_VALUE)

        fun maxPower(): DynamicAmount = aggregate(Aggregation.MAX, CardNumericProperty.POWER)

        fun maxToughness(): DynamicAmount = aggregate(Aggregation.MAX, CardNumericProperty.TOUGHNESS)

        fun minToughness(): DynamicAmount = aggregate(Aggregation.MIN, CardNumericProperty.TOUGHNESS)

        fun sumPower(): DynamicAmount = aggregate(Aggregation.SUM, CardNumericProperty.POWER)

        fun sumStickerPower(): DynamicAmount = aggregate(Aggregation.SUM, CardNumericProperty.STICKER_POWER)

        fun sumStickerToughness(): DynamicAmount = aggregate(Aggregation.SUM, CardNumericProperty.STICKER_TOUGHNESS)

        fun sumToughness(): DynamicAmount = aggregate(Aggregation.SUM, CardNumericProperty.TOUGHNESS)

        fun sumManaValue(): DynamicAmount = aggregate(Aggregation.SUM, CardNumericProperty.MANA_VALUE)

        /**
         * The number of mana symbols of [colors] in the mana costs of the matched permanents —
         * chroma over permanents: "the number of green mana symbols in the mana costs of
         * permanents you control" (Primalcrux). Hybrid and Phyrexian pips count for their
         * colour(s); generic and `{X}` don't; a face-down permanent counts 0. Not devotion: no
         * devotion bonus applies — that is [DynamicAmount.DevotionTo].
         */
        fun sumManaSymbols(vararg colors: Color): DynamicAmount =
            DynamicAmount.AggregateBattlefield(
                player, filter, Aggregation.SUM, excludeSelf = excludeSelf,
                measure = CardMeasure.ColoredManaSymbols(colors.toList()),
            )

        /** The number of colors among the matched permanents. */
        fun distinctColors(): DynamicAmount = aggregate(Aggregation.DISTINCT_COLORS)

        /** The number of card types among the matched permanents. */
        fun distinctTypes(): DynamicAmount = aggregate(Aggregation.DISTINCT_TYPES)

        /** Each kind of counter counts once, no matter how many permanents carry it. */
        fun distinctCounterTypes(): DynamicAmount = aggregate(Aggregation.DISTINCT_COUNTER_TYPES)

        /** The total number of [counterType] counters on the matched permanents. */
        fun totalCounters(counterType: CounterType): DynamicAmount =
            DynamicAmount.AggregateBattlefield(player, filter, Aggregation.SUM, excludeSelf = excludeSelf, counterType = counterType)

        /** The total number of counters of every kind on the matched permanents (Hydra Trainer). */
        fun totalCounters(): DynamicAmount = aggregate(Aggregation.SUM, CardNumericProperty.COUNTERS)

        /**
         * The number of distinct values of [property] (power / toughness / mana value) among the
         * matched permanents — e.g. `distinctValues(POWER)` for "the number of different powers
         * among creatures you control" (Selvala, Eager Trailblazer). Two permanents sharing a
         * value count once.
         */
        fun distinctValues(property: CardNumericProperty): DynamicAmount =
            aggregate(Aggregation.DISTINCT_VALUES, property)

        /**
         * The number of differently named matched permanents — e.g. `distinctNames()` over
         * `GameObjectFilter.Land` for "the number of differently named lands you control"
         * (Emil, Vastlands Roamer). Two permanents sharing a name count once.
         */
        fun distinctNames(): DynamicAmount = aggregate(Aggregation.DISTINCT_NAMES)

        /**
         * The size of the largest group of matched permanents sharing one name — e.g.
         * `largestSameNameGroup()` over `GameObjectFilter.Artifact` for "eight or more artifacts
         * with the same name as one another" (Mechanized Production).
         */
        fun largestSameNameGroup(): DynamicAmount = aggregate(Aggregation.LARGEST_SAME_NAME_GROUP)
    }

    // =========================================================================
    // Fluent zone query builder (non-battlefield zones)
    // =========================================================================

    /**
     * Start a fluent query over cards in a non-battlefield zone (graveyard, hand, library, exile).
     *
     * ```kotlin
     * DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).maxManaValue()
     * DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, GameObjectFilter.Creature).count()
     * ```
     */
    fun zone(player: Player, zone: Zone, filter: GameObjectFilter = GameObjectFilter.Any) =
        ZoneQuery(player, zone, filter)

    class ZoneQuery(private val player: Player, private val zone: Zone, private val filter: GameObjectFilter) {
        fun count(): DynamicAmount =
            DynamicAmounts.count(player, zone, filter)

        fun maxManaValue(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.MAX, CardNumericProperty.MANA_VALUE)

        fun maxPower(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.MAX, CardNumericProperty.POWER)

        fun maxToughness(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.MAX, CardNumericProperty.TOUGHNESS)

        fun sumManaValue(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.SUM, CardNumericProperty.MANA_VALUE)

        /**
         * The total power of the matched cards ("the total power of the exiled cards" — Sutured
         * Ghoul). A `*` creature card counts what its characteristic-defining ability says in that
         * zone (CR 604.3), not its printed `0`.
         */
        fun sumPower(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.SUM, CardNumericProperty.POWER)

        /** The total toughness of the matched cards — the [sumPower] counterpart. */
        fun sumToughness(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.SUM, CardNumericProperty.TOUGHNESS)

        /**
         * The number of mana symbols of [colors] in the mana costs of the matched cards — chroma
         * over a zone: "the number of black mana symbols in the mana costs of cards in your
         * graveyard" (Umbra Stalker). Hybrid and Phyrexian pips count for their colour(s); generic
         * and `{X}` don't. Permanents you control are [DynamicAmount.DevotionTo] instead.
         */
        fun sumManaSymbols(vararg colors: Color): DynamicAmount =
            DynamicAmount.AggregateZone(
                player, zone, filter, Aggregation.SUM,
                measure = CardMeasure.ColoredManaSymbols(colors.toList()),
            )

        /** The number of card types among the matched cards ("card types among cards in your graveyard"). */
        fun distinctTypes(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.DISTINCT_TYPES)

        /** Only count types that can be permanent types (Korvold). */
        fun distinctPermanentTypes(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.DISTINCT_PERMANENT_TYPES)

        /**
         * The number of distinct values of [property] among the matched cards — e.g.
         * `distinctValues(MANA_VALUE)` for "the number of different mana values among cards in your
         * graveyard" (All-Seeing Arbiter). Two cards sharing a value count once.
         */
        fun distinctValues(property: CardNumericProperty): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.DISTINCT_VALUES, property)

        /**
         * The number of different mana costs among the matched cards — e.g. over
         * `GameObjectFilter.Nonland` in your graveyard for "a +1/+1 counter on it for each
         * different mana cost among nonland cards in your graveyard" (Embodiment of Agonies).
         * Compares printed symbols, not mana value; cards with no mana cost count for nothing.
         */
        fun distinctManaCosts(): DynamicAmount =
            DynamicAmount.AggregateZone(player, zone, filter, Aggregation.DISTINCT_MANA_COSTS)
    }

    // =========================================================================
    // Battlefield counting (convenience shortcuts)
    // =========================================================================

    /**
     * The number of distinct colors among permanents [player] controls.
     * Used for Lorwyn Eclipsed's Vivid mechanic (effect-scaling half).
     * Maxes out at 5. Reads colors via projected state, so recolor effects apply.
     */
    fun colorsAmongPermanents(
        player: Player = Player.You,
        filter: GameObjectFilter = GameObjectFilter.Permanent
    ): DynamicAmount =
        DynamicAmount.AggregateBattlefield(player, filter, Aggregation.DISTINCT_COLORS)

    /**
     * The number of different *color pairs* among the permanents [player] controls that are
     * exactly two colors (CR 105.2c) — Niv-Mizzet, Guildpact's X. Maxes out at 10.
     *
     * A permanent contributes only if it is exactly two colors; mono-colored, three-or-more
     * colored, and colorless permanents contribute nothing, and two permanents of the same pair
     * count once. Reads colors via projected state, so recolor effects apply.
     */
    fun colorPairsAmongPermanents(
        player: Player = Player.You,
        filter: GameObjectFilter = GameObjectFilter.Permanent
    ): DynamicAmount =
        DynamicAmount.AggregateBattlefield(player, filter, Aggregation.DISTINCT_COLOR_PAIRS)

    /**
     * The number of distinct colors of mana spent to cast the source spell (0–5).
     * Backs the Converge ability word and the Sunburst counter rule. Colorless is not a
     * color, so it never contributes. `payment = ACTIVATION` counts the colors spent to activate
     * the resolving ability instead ("if exactly three colors of mana were spent to activate this
     * ability").
     */
    fun colorsOfManaSpent(payment: ManaPayment = ManaPayment.CAST): DynamicAmount =
        DynamicAmount.DistinctColorsManaSpent(payment)

    /**
     * The number of distinct colors of mana spent to cast the spell that fired this trigger
     * (0–5). The triggering-spell analogue of [colorsOfManaSpent] (which reads the resolving
     * object's own cast, i.e. Converge). Used by "Whenever you cast an instant or sorcery spell,
     * … for each color of mana spent to cast that spell" payoffs on a separate permanent
     * (Magmablood Archaic).
     */
    fun colorsSpentOnTriggeringSpell(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.COLORS_SPENT_ON_TRIGGERING_SPELL)

    /**
     * Your devotion to [colors] (CR 700.5) — the number of mana symbols of those colors among
     * the mana costs of permanents you control. Pass one color for "devotion to red", or several
     * for a colored combination ("devotion to white and black"). See [DynamicAmount.DevotionTo].
     */
    fun devotionTo(vararg colors: Color): DynamicAmount =
        DynamicAmount.DevotionTo(colors.toList())

    /**
     * Your devotion to the color chosen earlier in this resolution ("your devotion to that color") —
     * the amount of Nykthos, Shrine to Nyx's and Nyx Lotus's "Choose a color. Add an amount of mana
     * of that color equal to your devotion to that color", fed to `Effects.AddManaOfChoice`. See
     * [DynamicAmount.DevotionTo.ofChosenColor].
     */
    fun devotionToChosenColor(): DynamicAmount =
        DynamicAmount.DevotionTo(emptyList(), ofChosenColor = true)

    /**
     * The number of colors in your commanders' color identity (War Room) — 0 for a colorless
     * commander; a Partner / Background pair counts the union of their identities. As a cost it is
     * unpayable for a player with no commander. See [DynamicAmount.CommanderColorIdentityCount].
     */
    fun commanderColorIdentityCount(player: Player = Player.You): DynamicAmount =
        DynamicAmount.CommanderColorIdentityCount(player)

    /** Commander designation persists in every zone, including hand and library (CR 903.3). */
    fun commanderMaxManaValue(player: Player = Player.You): DynamicAmount =
        DynamicAmount.CommanderMaxManaValue(player)

    fun commanderCastCount(player: Player = Player.You): DynamicAmount =
        DynamicAmount.CommanderCastCount(player)

    /** Count this one commander across zone changes, independently of any partner. */
    fun commanderCastCount(commander: EffectTarget.SingleEntity): DynamicAmount =
        DynamicAmount.CommanderCastCount(commander = commander)

    fun creaturesYouControl(): DynamicAmount =
        battlefield(Player.You, GameObjectFilter.Creature).count()

    /**
     * Legendary creatures you control — the Kamigawa channel lands' "costs {1} less to activate
     * for each legendary creature you control", and the same count the legendary-matters payoffs
     * read. Counts creatures only: a legendary land or artifact does not qualify.
     */
    fun legendaryCreaturesYouControl(): DynamicAmount =
        battlefield(Player.You, GameObjectFilter.Creature.legendary()).count()

    fun allCreatures(): DynamicAmount =
        battlefield(Player.Each, GameObjectFilter.Creature).count()

    /**
     * "The greatest number of [filter] a player controls" — [DynamicAmount.GreatestAmongPlayers]
     * around a per-player battlefield count, which is the whole of Investigator's Journal's
     * enters-with amount.
     *
     * Note the difference from [allCreatures] and every other `battlefield(Player.Each, …)` count:
     * those give the table's **total**, because the underlying aggregate flattens all players'
     * permanents into one list before counting. This one keeps the per-player boundary and takes
     * the largest, which is what "a player controls" means in Oracle's superlative wording.
     *
     * @param players [Player.Each] for "a player", [Player.EachOpponent] for "an opponent".
     */
    fun greatestControlledBySinglePlayer(
        filter: GameObjectFilter = GameObjectFilter.Any,
        players: Player = Player.Each,
    ): DynamicAmount = DynamicAmount.GreatestAmongPlayers(
        players = players,
        inner = battlefield(Player.You, filter).count(),
    )

    /**
     * "The number of [filter] controlled by the player who controls the fewest" —
     * [DynamicAmount.LeastAmongPlayers] around a per-player battlefield count (Balance). The
     * minimum twin of [greatestControlledBySinglePlayer], keeping the same per-player boundary.
     */
    fun fewestControlledBySinglePlayer(
        filter: GameObjectFilter = GameObjectFilter.Any,
        players: Player = Player.Each,
    ): DynamicAmount = DynamicAmount.LeastAmongPlayers(
        players = players,
        inner = battlefield(Player.You, filter).count(),
    )

    fun landsYouControl(): DynamicAmount =
        battlefield(Player.You, GameObjectFilter.Land).count()

    /**
     * Domain — the number of basic land types (Plains, Island, Swamp, Mountain, Forest)
     * among lands [player] controls. Capped at 5 by the size of the basic-subtype set.
     * Reads subtypes via projected state, so type-changed lands and dual lands count.
     */
    fun domain(player: Player = Player.You): DynamicAmount =
        DynamicAmount.AggregateBattlefield(
            player = player,
            filter = GameObjectFilter.Land,
            aggregation = Aggregation.DISTINCT_BASIC_LAND_SUBTYPES
        )

    /**
     * The number of planeswalker types (CR 205.3j) among planeswalkers [player] controls — two
     * Jaces count once. Reads projected subtypes. Tam, the Possibility: "Proliferate X times,
     * where X is the number of planeswalker types among planeswalkers you control."
     */
    fun planeswalkerTypes(player: Player = Player.You): DynamicAmount =
        DynamicAmount.AggregateBattlefield(
            player = player,
            filter = GameObjectFilter.Planeswalker,
            aggregation = Aggregation.DISTINCT_PLANESWALKER_SUBTYPES
        )

    /**
     * The number of creature types (CR 205.3m) among the permanents matching [filter] that
     * [player] controls — a Human Officer and a Human Scientist count three. Reads projected
     * subtypes, so a changeling contributes every creature type.
     */
    fun creatureTypesAmong(
        filter: GameObjectFilter = GameObjectFilter.Creature,
        player: Player = Player.You,
    ): DynamicAmount = DynamicAmount.AggregateBattlefield(
        player = player,
        filter = filter,
        aggregation = Aggregation.DISTINCT_CREATURE_TYPES
    )

    /**
     * Federation (Star Trek ability word) — "the number of creature types among non-Borg
     * creatures you control".
     */
    fun federation(player: Player = Player.You): DynamicAmount =
        creatureTypesAmong(GameObjectFilter.Creature.notSubtype(Subtype("Borg")), player)

    /**
     * Number of differently named lands [player] controls.
     * Used for cards like All-Fates Scroll: counts each land you control once,
     * but only if its English name isn't shared with another already-counted land.
     */
    fun differentlyNamedLandsYouControl(player: Player = Player.You): DynamicAmount =
        DynamicAmount.AggregateBattlefield(player, GameObjectFilter.Land, Aggregation.DISTINCT_NAMES)

    /**
     * The number of unlocked doors among Rooms [player] controls (CR 709.5). A Room with both
     * doors unlocked counts as two. Used for Misty Salon's X/X token and Rampaging Soulrager's
     * "two or more unlocked doors" gate (via [Conditions]).
     */
    fun unlockedDoors(player: Player = Player.You): DynamicAmount =
        DynamicAmount.UnlockedDoors(player)

    /**
     * The number of distinct printed names among unlocked door faces of Rooms [player] controls.
     * The per-face analogue of [differentlyNamedLandsYouControl] — distinct over door faces, not
     * whole Room entities. Feeds Promising Stairs' "eight or more different names" alt-win.
     */
    fun distinctUnlockedDoorNames(player: Player = Player.You): DynamicAmount =
        DynamicAmount.UnlockedDoors(player, distinctNames = true)

    fun attackingCreaturesYouControl(): DynamicAmount =
        battlefield(Player.You, GameObjectFilter.Creature.attacking()).count()

    fun creaturesWithSubtype(subtype: Subtype): DynamicAmount =
        battlefield(Player.Each, GameObjectFilter.Creature.withSubtype(subtype)).count()

    /**
     * The number of *permanents* with [subtype] on the battlefield — what a **bare** tribal noun
     * counts.
     *
     * "…where X is the number of **Slivers** on the battlefield" counts every Sliver permanent,
     * while "the number of **Sliver creatures**" counts only the creatures. Oracle spells the two
     * differently and means two different things, so they are two facades rather than one:
     * [creaturesWithSubtype] is the adjectival form's counterpart. Reach for this one whenever the
     * printed text is the bare noun.
     */
    fun permanentsWithSubtype(subtype: Subtype): DynamicAmount =
        battlefield(Player.Each, GameObjectFilter.Permanent.withSubtype(subtype)).count()

    fun landsWithSubtype(subtype: Subtype): DynamicAmount =
        battlefield(Player.You, GameObjectFilter.Land.withSubtype(subtype)).count()

    // =========================================================================
    // Equipment counting (convenience shortcuts)
    // =========================================================================

    /**
     * The number of Equipment [player] controls — "for each Equipment you control"
     * (Adelbert Steiner, Barret Wallace). Equipment is an artifact subtype (CR 301.5c),
     * so this counts permanents whose projected subtypes include Equipment, picking up
     * permanents turned into Equipment by a continuous effect as well.
     */
    fun equipmentYouControl(player: Player = Player.You): DynamicAmount =
        battlefield(player, GameObjectFilter.Any.withSubtype(Subtype.EQUIPMENT)).count()

    /**
     * The number of equipped creatures [player] controls — creatures with at least one
     * Equipment attached (CR 301.5). Reads the attachment state, so a creature equipped
     * by several Equipment still counts once. Used by "for each equipped creature you
     * control" payoffs.
     */
    fun equippedCreaturesYouControl(player: Player = Player.You): DynamicAmount =
        battlefield(player, GameObjectFilter.Creature.equipped()).count()

    // =========================================================================
    // "Other" counting (subtract 1 for self)
    // =========================================================================

    fun otherCreaturesYouControl(): DynamicAmount =
        DynamicAmount.Subtract(
            battlefield(Player.You, GameObjectFilter.Creature).count(),
            DynamicAmount.Fixed(1)
        )

    fun otherCreaturesWithSubtypeYouControl(subtype: Subtype): DynamicAmount =
        DynamicAmount.Subtract(
            battlefield(Player.You, GameObjectFilter.Creature.withSubtype(subtype)).count(),
            DynamicAmount.Fixed(1)
        )

    /**
     * Number of distinct entities across the named pipeline collections (union, de-duplicated
     * by entity id). For "you affected N *different* objects" payoffs spread over several
     * resolution-time selections — see [DynamicAmount.DistinctEntitiesInCollections].
     */
    fun distinctEntitiesIn(vararg collections: String): DynamicAmount =
        DynamicAmount.DistinctEntitiesInCollections(collections.toList())

    /**
     * Number of distinct card types among the cards in the named pipeline collections (union,
     * de-duplicated by card type). For "draw a card for each card type among cards discarded this
     * way" style payoffs spread over several discard/gather collections — see
     * [DynamicAmount.DistinctCardTypesInCollections].
     */
    fun distinctCardTypesIn(vararg collections: String): DynamicAmount =
        DynamicAmount.DistinctCardTypesInCollections(collections.toList())

    /**
     * Number of different card names among the cards in the named pipeline collections (union,
     * de-duplicated by name) — "if you reveal three cards with different names". See
     * [DynamicAmount.DistinctNamesInCollections].
     */
    fun distinctNamesIn(vararg collections: String): DynamicAmount =
        DynamicAmount.DistinctNamesInCollections(collections.toList())

    /**
     * How many times [player] (default: the iterated player inside a per-player loop) is recorded in
     * a tally kept by `storePlayer(times = …)` — "for each 1 life they paid this way". See
     * [DynamicAmount.TallyInCollection].
     */
    fun tallyIn(tally: CollectionSlot, player: Player = Player.You): DynamicAmount =
        DynamicAmount.TallyInCollection(tally.key, player)

    /**
     * Total mana value of every card in a named pipeline collection (e.g. the cards just milled
     * into a "milled" collection). Reads each card by entity id, so it stays correct after the
     * collection has moved zones. See [DynamicAmount.SumOfCollection].
     */
    fun manaValueSumOf(collectionName: String): DynamicAmount =
        DynamicAmount.SumOfCollection(collectionName)

    /**
     * The number of mana symbols of [colors] in the mana costs of every card in a named pipeline
     * collection — chroma over a chosen or revealed pile: "for each blue mana symbol in the mana
     * costs of the revealed cards" (Sanity Grinding). Hybrid and Phyrexian pips count for their
     * colour(s); generic and `{X}` don't. See [DynamicAmount.SumOfCollection].
     */
    fun manaSymbolsIn(collectionName: String, vararg colors: Color): DynamicAmount =
        DynamicAmount.SumOfCollection(collectionName, CardMeasure.ColoredManaSymbols(colors.toList()))

    // =========================================================================
    // Graveyard counting
    // =========================================================================

    fun creatureCardsLeftGraveyardThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, com.wingedsheep.sdk.scripting.values.TurnTracker.CREATURE_CARDS_LEFT_GRAVEYARD)

    fun cardsInYourGraveyard(player: Player = Player.You): DynamicAmount =
        count(player, Zone.GRAVEYARD)

    /**
     * Creature cards in [player]'s graveyard. Defaults to [Player.You] ("creature cards in your
     * graveyard"); pass [Player.Each] for the "in **all** graveyards" wording — Undergrowth
     * Scavenger's entry counter count.
     */
    fun creatureCardsInYourGraveyard(player: Player = Player.You): DynamicAmount =
        count(player, Zone.GRAVEYARD, GameObjectFilter.Creature)

    // =========================================================================
    // Hand counting
    // =========================================================================

    /** The number of cards in your hand (e.g. Stingerback Terror's "-1/-1 for each card in your hand"). */
    fun cardsInYourHand(): DynamicAmount =
        count(Player.You, Zone.HAND)

    // =========================================================================
    // Opponent-relative counting
    // =========================================================================

    fun creaturesAttackingYou(multiplier: Int = 1): DynamicAmount {
        val base = battlefield(Player.EachOpponent, GameObjectFilter.Creature.attacking()).count()
        return if (multiplier == 1) base else DynamicAmount.Multiply(base, multiplier)
    }

    fun landsOfTypeTargetOpponentControls(landType: String, multiplier: Int = 1): DynamicAmount {
        val base = battlefield(Player.TargetOpponent, GameObjectFilter.Land.withSubtype(landType)).count()
        return if (multiplier == 1) base else DynamicAmount.Multiply(base, multiplier)
    }

    fun creaturesOfColorTargetOpponentControls(color: Color, multiplier: Int = 1): DynamicAmount {
        val base = battlefield(Player.TargetOpponent, GameObjectFilter.Creature.withColor(color)).count()
        return if (multiplier == 1) base else DynamicAmount.Multiply(base, multiplier)
    }

    fun tappedCreaturesTargetOpponentControls(): DynamicAmount =
        battlefield(Player.TargetOpponent, GameObjectFilter.Creature.tapped()).count()

    fun handSizeDifferenceFromTargetOpponent(): DynamicAmount =
        nonNegative(
            DynamicAmount.Subtract(
                count(Player.TargetOpponent, Zone.HAND),
                count(Player.You, Zone.HAND)
            )
        )

    // =========================================================================
    // Additional cost values
    // =========================================================================

    fun additionalCostExiledCount(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.ADDITIONAL_COST_EXILED_COUNT)

    /**
     * "The number of creatures tapped this way" — the permanents tapped to pay this spell's
     * additional cost or this ability's activation cost ([ContextPropertyKey.TAPPED_AS_COST_COUNT];
     * Burn at the Stake, after `Costs.additional.TapPermanentsVariable()`).
     */
    fun permanentsTappedAsCost(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TAPPED_AS_COST_COUNT)

    /**
     * "The total mana value of the discarded cards" — the cards discarded to pay this spell's
     * additional cost or this ability's activation cost, counted wherever they went
     * ([ContextPropertyKey.DISCARDED_AS_COST_TOTAL_MANA_VALUE]; Nahiri's Wrath).
     */
    fun discardedAsCostTotalManaValue(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.DISCARDED_AS_COST_TOTAL_MANA_VALUE)

    /**
     * The number of [filter] counters the source had as it last existed on the battlefield
     * (CR 113.7a / 608.2h) — either wiped by its own self-exile / self-sacrifice cost ("for each
     * verse counter on this" / "if it had seven or more counters on it", Lost Isle Calling) or
     * captured when it left the battlefield, for a dies/leaves trigger ("if it had a revival
     * counter on it", Nine-Lives Familiar). See [DynamicAmount.LastKnownSourceCounters]; use
     * [countersOnSelf] for a permanent that is still on the battlefield.
     */
    fun lastKnownSourceCounters(counterType: CounterType?): DynamicAmount =
        DynamicAmount.LastKnownSourceCounters(counterType)

    /**
     * The total damage dealt to the source this turn, captured as last-known information when it
     * left the battlefield — "where X is the amount of damage dealt to it this turn" (Tangled
     * Colony). [sourceFilter] / [excludeSelf] narrow it to damage from matching sources — "by other
     * sources named Blazing Effigy". See [DynamicAmount.LastKnownDamageDealtToSource].
     */
    fun lastKnownDamageDealtToSource(
        sourceFilter: GameObjectFilter? = null,
        excludeSelf: Boolean = false
    ): DynamicAmount = DynamicAmount.LastKnownDamageDealtToSource(sourceFilter, excludeSelf)

    /** Total damage dealt to this permanent this turn, even if the marks have been removed. */
    fun damageDealtToThisTurn(recipient: EffectTarget.SingleEntity): DynamicAmount =
        DynamicAmount.EntityProperty(recipient, EntityNumericProperty.DamageReceivedThisTurn)

    // =========================================================================
    // Spell-cast trigger values
    // =========================================================================

    /**
     * The number of times the spell that fired this trigger was kicked (multikicker count, or the
     * number of kicker costs paid) — Rumbling Aftershocks' "equal to the number of times that spell
     * was kicked". Frozen as the trigger fires.
     */
    fun timesTriggeringSpellWasKicked(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TIMES_TRIGGERING_SPELL_WAS_KICKED)

    /**
     * "X" — the value chosen for `{X}` on the spell that fired a spell-cast trigger (CR 601.2b).
     * Read inside the payoff of a `youCastSpell(requires = setOf(SpellCastPredicate.HasXInCost))`
     * trigger; e.g. Geometer's Arthropod "look at the top X cards of your library." `0` outside a
     * spell-cast trigger or when the spell had no {X}.
     */
    fun xValueOfTriggeringSpell(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.X_VALUE_OF_TRIGGERING_SPELL)

    // =========================================================================
    // Death-batch trigger values
    // =========================================================================

    /**
     * "The total power of those creatures" — the summed last-known power of the creatures that
     * died in the batch that fired a `OneOrMoreCreaturesYouControlDie` trigger (CR 603.2c). Only
     * the deaths matching the trigger's filter count. Captured at detection time (the graveyard
     * card's printed power would drop counters/buffs), so it survives to resolution. `0` outside a
     * creatures-died batch trigger. Used by The Skullspore Nexus — "create a … token with base
     * power and toughness each equal to the total power of those creatures."
     */
    fun diedBatchTotalPower(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.DIED_BATCH_TOTAL_POWER)

    /** Total current power of the attackers that caused this trigger, using LKI for departures. */
    fun triggeringAttackersTotalPower(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGERING_ATTACKERS_TOTAL_POWER)

    /** Greatest current power among the declared attackers that caused this trigger (CR 608.2h). */
    fun triggeringAttackersGreatestPower(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.TRIGGERING_ATTACKERS_GREATEST_POWER)

    // =========================================================================
    // Prevention-reaction values
    // =========================================================================

    /**
     * "That much" / "that many" — the amount of damage a prevention shield just prevented, readable
     * inside the shield's `onPrevented` follow-up (New Way Forward, Deflecting Palm). See
     * [Effects.PreventDamage]'s `onPrevented`.
     */
    fun preventedDamage(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.PREVENTED_DAMAGE_AMOUNT)

    /**
     * "That many" read off the damage itself rather than off what was prevented — the amount that
     * reached a prevention effect, readable inside its `onPrevented` rider. Damage that can't be
     * prevented still counts in full (Gloom Surgeon: "prevent that damage and exile that many cards
     * from the top of your library"); [preventedDamage] would read 0 there. Also "that many" inside a
     * [com.wingedsheep.sdk.scripting.ReplaceDamageWith] — the damage replaced instead of dealt
     * (Dralnu, Lich Lord's "sacrifice that many permanents instead").
     */
    fun wouldBeDamage(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.WOULD_BE_DAMAGE_AMOUNT)

    // =========================================================================
    // Target-based player values
    // =========================================================================

    fun damageDealtToTargetPlayerThisTurn(targetIndex: Int = 0): DynamicAmount =
        DynamicAmount.TurnTracking(Player.ContextPlayer(targetIndex), TurnTracker.DAMAGE_RECEIVED)

    // =========================================================================
    // Turn-based tracking
    // =========================================================================

    /**
     * Damage dealt to [player] so far this turn by artifact sources (Reverse Polarity).
     * Combat and non-combat artifact damage both count; prevented damage does not.
     */
    fun damageReceivedFromArtifactsThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DAMAGE_RECEIVED_FROM_ARTIFACTS)

    /**
     * Damage this ability's source has dealt to [player] this turn (combat and noncombat) —
     * "if it has dealt 10 or more damage to that player this turn" (Vessel of the All-Consuming).
     */
    fun damageDealtBySourceThisTurn(player: Player = Player.TriggeringPlayer): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DAMAGE_RECEIVED_FROM_SOURCE)

    /** Damage to several recipients is compared separately, even if dealt simultaneously. */
    fun greatestDamageDealtThisTurn(player: Player = Player.Each): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.GREATEST_DAMAGE_DEALT)

    /**
     * Nontoken creatures that died under [player]'s control this turn (Vile Redeemer). "Put into
     * your graveyard" is by owner instead: [creaturesDiedThisTurnMatching] over
     * `Creature.nontoken().ownedByYou()` (Caller of the Claw).
     */
    fun nonTokenCreaturesDiedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.NONTOKEN_CREATURES_DIED)

    /**
     * "The number of nontoken creatures [player] had enter the battlefield under their control this
     * turn" — counted per entry, still counted after they leave (Gyome, Master Chef).
     */
    fun nonTokenCreaturesEnteredThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.NONTOKEN_CREATURES_ENTERED_UNDER_CONTROL)

    /**
     * "The number of tokens [player] created this turn" — every kind of token, still counted after it
     * leaves or changes controller; a resolved permanent-spell copy wasn't created and isn't counted
     * (Thalisse, Reverent Medium).
     */
    fun tokensCreatedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.TOKENS_CREATED)

    /** Includes every variant of cycling, including typecycling. */
    fun cardsCycledThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_CYCLED)

    fun creaturesDiedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CREATURES_DIED)

    /**
     * The number of +1/+1 counters [player] has put on creatures under their control this turn,
     * entering-with counters included — "for each +1/+1 counter you've put on creatures under your
     * control this turn" (Iridescent Hornbeetle).
     */
    fun plusOneCountersPutOnYourCreaturesThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.PLUS_ONE_COUNTERS_PUT_ON_YOUR_CREATURES)

    /** The number of lands [player] has played this turn — the land-play action, not lands put onto the battlefield. */
    fun landsPlayedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.LANDS_PLAYED)

    /** Counts taps for mana even when the land has since left the battlefield. */
    fun landsTappedForManaThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.LANDS_TAPPED_FOR_MANA)

    /** The number of cards [player] has drawn this turn. */
    fun cardsDrawnThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_DRAWN)

    /** Cards drawn during the preceding turn, including draws on another player's turn. */
    fun cardsDrawnLastTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_DRAWN_LAST_TURN)

    /**
     * The number of dilemmas [player] has faced this turn — one per time they chose one or more
     * modes for a spell or ability (Captain Benjamin Sisko).
     */
    fun dilemmasFacedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DILEMMAS_FACED)

    /**
     * The number of untapped lands [player] controlled at the beginning of this turn — an untap-step
     * snapshot taken before anything untaps (Power Surge).
     */
    fun untappedLandsAtTurnStart(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.UNTAPPED_LANDS_AT_TURN_START)

    /**
     * The damage [player] has been dealt this turn, from any source. Over `Player.EachOpponent` it is
     * "the damage dealt to your opponents this turn" (Notorious Throng), counting opponents who have
     * since lost the game.
     */
    fun damageReceivedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DAMAGE_RECEIVED)

    /**
     * The noncombat damage [player] has been dealt this turn, from any source. Over the default
     * `Player.EachOpponent` it is "the total amount of noncombat damage dealt to your opponents this
     * turn" (Chandra's Incinerator), counting opponents who have since lost the game.
     */
    fun noncombatDamageReceivedThisTurn(player: Player = Player.EachOpponent): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.NONCOMBAT_DAMAGE_RECEIVED)

    /**
     * "The number of opponents [players] dealt damage this way" — the distinct players a "deal combat
     * damage to one or more players/opponents" batch trigger hit (Hordewing Skaab), read from the
     * collection the trigger seeds (`IterationSpace.TRIGGER_DAMAGED_PLAYERS`).
     */
    fun playersDealtDamageThisWay(): DynamicAmount =
        DynamicAmount.VariableReference("${IterationSpace.TRIGGER_DAMAGED_PLAYERS}_count")

    /** The number of creatures that left the battlefield under [player]'s control this turn. */
    fun creaturesLeftBattlefieldThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CREATURES_LEFT_BATTLEFIELD)

    /** The number of different bending kinds [player] has performed this turn (Avatar). */
    fun distinctBendsThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DISTINCT_BENDS)

    fun attractionsVisitedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.ATTRACTIONS_VISITED)

    fun diceRolledThisTurn(player: Player = Player.You, result: Int? = null): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DICE_ROLLED, dieResult = result)

    /**
     * Artifacts put into a graveyard from the battlefield this turn. Defaults to [Player.Each] —
     * the **game-wide** count, which is the only reading printed so far ("the number of artifacts
     * that were put into graveyards from the battlefield this turn", Anzrag's Rampage). Pass
     * [Player.You] for the controller-scoped slice.
     */
    fun artifactsDiedThisTurn(player: Player = Player.Each): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.ARTIFACTS_DIED)

    /**
     * Permanents of any type (tokens included) put into a graveyard from the battlefield this
     * turn. Defaults to [Player.Each], the game-wide count ("if a permanent was put into a
     * graveyard from the battlefield this turn", Ashen Reaper).
     */
    fun permanentsPutIntoGraveyardFromBattlefieldThisTurn(player: Player = Player.Each): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.PERMANENTS_PUT_INTO_GRAVEYARD_FROM_BATTLEFIELD)

    /** Counts directly attacked opponents once each, including opponents who subsequently left. */
    fun opponentsAttackedThisCombat(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.OPPONENTS_ATTACKED_THIS_COMBAT)

    fun opponentsAttackedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.OPPONENTS_ATTACKED)

    /**
     * Creatures declared as attackers in the current combat, including ones that have since left
     * the battlefield. Defaults to [Player.Each] — "at least two other creatures attacked this
     * combat" counts every attacker, whoever controls it (Kytheon, Hero of Akros).
     */
    fun creaturesAttackedThisCombat(player: Player = Player.Each): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CREATURES_ATTACKED_THIS_COMBAT)

    fun opponentsWhoLostLifeThisTurn(): DynamicAmount =
        DynamicAmount.TurnTracking(Player.You, TurnTracker.OPPONENTS_WHO_LOST_LIFE)

    /** Count distinct recipients, including opponents who later left the game. */
    fun playersDealtCombatDamageThisTurn(players: Player = Player.Each): DynamicAmount =
        DynamicAmount.TurnTracking(players, TurnTracker.DEALT_COMBAT_DAMAGE)

    /** Creatures [player] controlled that dealt combat damage to a player this turn, including ones that have left (Excess). */
    fun creaturesThatDealtCombatDamageToPlayerThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CREATURES_DEALT_COMBAT_DAMAGE_TO_PLAYER)

    fun opponentCreaturesExiledThisTurn(): DynamicAmount =
        DynamicAmount.TurnTracking(Player.You, TurnTracker.OPPONENT_CREATURES_EXILED)

    fun lifeGainedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.LIFE_GAINED)

    /**
     * "The amount of life [player] lost this turn" (Rowan, Scion of War) — damage taken,
     * life-loss effects and life paid as a cost. Life gained never nets against it.
     */
    fun lifeLostThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.LIFE_LOST_AMOUNT)

    /**
     * "The number of lands that entered the battlefield under [player]'s control this turn"
     * (Bioengineered Future). Counts every land ETB under the player — land drops, Lander
     * search, Cultivate-style "put a land onto the battlefield" effects — not just land
     * drops. Reads the per-player permanent-entry log populated by
     * `PermanentEntryTracker`.
     */
    fun landsEnteredUnderControlThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.LANDS_ENTERED_UNDER_CONTROL)

    /**
     * "The number of nonland permanents that entered the battlefield under [player]'s control this
     * turn" — the complement of [landsEnteredUnderControlThisTurn] over the same per-player entry
     * log. Tokens count; a land creature does not. The threshold form is the Celebration ability
     * word (`Conditions.Celebration`); this is the raw count for "for each …" scaling.
     */
    fun nonlandPermanentsEnteredUnderControlThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.NONLAND_PERMANENTS_ENTERED)

    /** The total power, as they last existed, of the [filter] creatures that died this turn. */
    fun totalPowerOfCreaturesDiedThisTurn(filter: GameObjectFilter, player: Player = Player.Each): DynamicAmount =
        DynamicAmount.CreaturesDiedThisTurnMatching(filter, player, CardNumericProperty.POWER)

    /**
     * "The number of [filter] creatures that died this turn" — game-wide by default ([Player.Each]).
     * See [DynamicAmount.CreaturesDiedThisTurnMatching]. "For each Zubera that died this turn" is
     * `Creature.withSubtype("Zubera")`; "for each creature put into your graveyard from the
     * battlefield this turn" is `Creature.ownedByYou()` (Fresh Meat).
     */
    fun creaturesDiedThisTurnMatching(
        filter: GameObjectFilter,
        player: Player = Player.Each
    ): DynamicAmount = DynamicAmount.CreaturesDiedThisTurnMatching(filter, player)

    /**
     * "The number of [other] [subtype]s that entered the battlefield under [player]'s control
     * this turn" (Geralf, the Fleshwright — "each other Zombie that entered the battlefield under
     * your control this turn"). Counts entries even after the permanent has left or changed type.
     * Set [excludeTriggeringEntity] for "each *other*" — drops the permanent whose entry triggered
     * the ability (and, for simultaneous entries, lets each entrant see the others per the
     * 2024-04-12 ruling). Set [excludeSource] for "*another* [subtype]" read off a trigger that isn't
     * the entry itself — drops the ability's source (Éowyn, Shieldmaiden's "if another Human entered
     * the battlefield under your control this turn").
     */
    fun subtypeEnteredUnderControlThisTurn(
        subtype: com.wingedsheep.sdk.core.Subtype,
        player: Player = Player.You,
        excludeTriggeringEntity: Boolean = false,
        excludeSource: Boolean = false
    ): DynamicAmount =
        DynamicAmount.SubtypeEnteredUnderControlThisTurn(player, setOf(subtype), excludeTriggeringEntity, excludeSource)

    /**
     * "The number of [filter] permanents that entered the battlefield under [player]'s control this
     * turn", matched as each entered (Malcator, Purity Overseer — "three or more artifacts entered …
     * this turn" is `Artifact`, as a `Compare`; Permafrost Trap — "an opponent had a green creature
     * enter the battlefield under their control this turn" is `Creature.withColor(GREEN)` over
     * [Player.EachOpponent], `>= 1`). Counts entries even after the permanent has left or stopped
     * matching. See [DynamicAmount.PermanentsEnteredUnderControlThisTurn].
     */
    fun permanentsEnteredUnderControlThisTurn(
        filter: GameObjectFilter,
        player: Player = Player.You,
        excludeSource: Boolean = false
    ): DynamicAmount = DynamicAmount.PermanentsEnteredUnderControlThisTurn(player, filter, excludeSource)

    /**
     * "The number of [cardType]s that entered the battlefield under [player]'s control last turn" —
     * the immediately preceding turn, anyone's. [excludeSource] makes it "another" (Ephara, God of
     * the Polis).
     */
    fun cardTypeEnteredUnderControlLastTurn(
        cardType: com.wingedsheep.sdk.core.CardType,
        player: Player = Player.You,
        excludeSource: Boolean = false
    ): DynamicAmount = DynamicAmount.CardTypeEnteredUnderControlLastTurn(player, cardType, excludeSource)

    /**
     * "The number of As and/or Bs that entered the battlefield under [player]'s control this turn"
     * (Cloudspire Coordinator — "Mounts and/or Vehicles"). Any-of over [subtypes], so a permanent
     * carrying several of them still counts once; summing per-subtype amounts would not.
     */
    fun subtypesEnteredUnderControlThisTurn(
        subtypes: Set<com.wingedsheep.sdk.core.Subtype>,
        player: Player = Player.You,
        excludeTriggeringEntity: Boolean = false,
        excludeSource: Boolean = false
    ): DynamicAmount =
        DynamicAmount.SubtypeEnteredUnderControlThisTurn(player, subtypes, excludeTriggeringEntity, excludeSource)

    /**
     * "The number of times [player] descended this turn" (CR 700.11) — count of
     * nontoken permanent cards put into [player]'s graveyard from any zone this turn.
     * Used by the descend N / fathomless descent ability words.
     */
    fun descendedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.DESCENDED)

    /**
     * "The number of cards [player] has discarded this turn" (CR 701.8). Reads the per-player
     * `CardsDiscardedThisTurnComponent`; every discard site (cost, effect, cycling, hand-size
     * cleanup) feeds it. Used by Green Goblin, Revenant ("draw a card for each card you've
     * discarded this turn").
     */
    fun cardsDiscardedThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_DISCARDED)

    /**
     * "The number of cards that were put into [player]'s graveyard from their library this turn"
     * (Cruel Calculations, with `Player.ContextPlayer(0)` for "target player"). Mill, surveil and
     * any other library → graveyard move all count; see
     * [TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY].
     */
    fun cardsPutIntoGraveyardFromLibraryThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_LIBRARY)

    /**
     * "The number of cards that were put into [player]'s graveyard from their hand this turn" —
     * discards and every other hand → graveyard move; see
     * [TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_HAND]. "From your hand or library" (Welcome the
     * Dead) is `cardsPutIntoGraveyardFromHandThisTurn() + cardsPutIntoGraveyardFromLibraryThisTurn()`.
     */
    fun cardsPutIntoGraveyardFromHandThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_PUT_INTO_GRAVEYARD_FROM_HAND)

    fun cardsPutIntoGraveyardNotFromBattlefieldThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_PUT_INTO_GRAVEYARD_NOT_FROM_BATTLEFIELD)

    /**
     * "The number of cards put into [player]'s graveyard from anywhere this turn" (Fraying Sanity,
     * with `Player.EnchantedPlayer`). Every origin zone counts, tokens don't; see
     * [TurnTracker.CARDS_PUT_INTO_GRAVEYARD].
     */
    fun cardsPutIntoGraveyardThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.CARDS_PUT_INTO_GRAVEYARD)

    /**
     * "The number of [filter] permanents [player] sacrificed this turn" (controller-scoped), each
     * judged as it was when sacrificed — see [DynamicAmount.PermanentsSacrificedThisTurn]. Distinct
     * from the game-wide cost-reduction counter. Unfiltered: Sawblade Skinripper's "deals that much
     * damage".
     *
     * ```kotlin
     * // "if you sacrificed three or more Clues this turn" (Briarbridge Patrol)
     * Conditions.YouSacrificedThisTurn(GameObjectFilter.Artifact.withSubtype("Clue"), atLeast = 3)
     * ```
     */
    fun permanentsSacrificedThisTurn(
        filter: GameObjectFilter = GameObjectFilter.Any,
        player: Player = Player.You,
        countDistinctCardTypes: Boolean = false,
    ): DynamicAmount = DynamicAmount.PermanentsSacrificedThisTurn(player, filter, countDistinctCardTypes)

    /**
     * "The number of [filter] spells [player] has cast this turn", optionally excluding the
     * resolving spell itself. Reads the per-player cast history, so the triggering spell counts
     * unless [excludeSelf].
     *
     * ```kotlin
     * // "other spells you've cast this turn" (Thunder Salvo's variable half)
     * DynamicAmounts.spellsCastThisTurn(excludeSelf = true)
     * // "noncreature spells they've cast this turn" (Magebane Lizard)
     * DynamicAmounts.spellsCastThisTurn(Player.TriggeringPlayer, GameObjectFilter.Noncreature)
     * ```
     *
     * Pass [fromZone] to count only spells cast from that zone (e.g. `Zone.HAND`), matched
     * independently of [filter].
     *
     * Pass [beforeTriggeringSpell] for the storm-style "each other spell you've cast **before it**
     * this turn" clause: only casts recorded ahead of the triggering spell count, so neither the
     * triggering spell nor anything cast in response to the trigger is included.
     *
     * ```kotlin
     * // Thousand-Year Storm: "for each other instant and sorcery spell you've cast before it"
     * DynamicAmounts.spellsCastThisTurn(
     *     filter = GameObjectFilter.InstantOrSorcery, beforeTriggeringSpell = true)
     * ```
     */
    fun spellsCastThisTurn(
        player: Player = Player.You,
        filter: GameObjectFilter = GameObjectFilter.Any,
        excludeSelf: Boolean = false,
        fromZone: Zone? = null,
        beforeTriggeringSpell: Boolean = false,
        countDistinctCardTypes: Boolean = false
    ): DynamicAmount =
        DynamicAmount.SpellsCastThisTurn(
            player, filter, excludeSelf, fromZone, countDistinctCardTypes, beforeTriggeringSpell
        )

    /** The total mana value of the matching spells cast this turn ([excludeSelf] leaves out the resolving spell). */
    fun totalManaValueOfSpellsCastThisTurn(
        player: Player = Player.You, filter: GameObjectFilter = GameObjectFilter.Any, excludeSelf: Boolean = false
    ): DynamicAmount = DynamicAmount.SpellsCastThisTurn(
        player, filter, excludeSelf,
        aggregation = Aggregation.SUM, property = CardNumericProperty.MANA_VALUE
    )

    /** The greatest mana value among matching spells as cast this turn, or zero. */
    fun greatestManaValueOfSpellsCastThisTurn(
        player: Player = Player.You, filter: GameObjectFilter = GameObjectFilter.Any
    ): DynamicAmount = DynamicAmount.SpellsCastThisTurn(
        player, filter,
        aggregation = Aggregation.MAX, property = CardNumericProperty.MANA_VALUE
    )

    /**
     * Spells [player] cast during the immediately preceding turn, on anyone's turn. The default
     * [Player.Each] is the table-wide total: "if no spells were cast last turn" is `EQ 0`.
     */
    fun spellsCastLastTurn(player: Player = Player.Each): DynamicAmount =
        DynamicAmount.SpellsCastLastTurn(player)

    /**
     * The most spells any single player cast last turn — "if a player cast two or more spells last
     * turn" is `GTE 2` (the original Innistrad werewolves' back faces).
     */
    fun mostSpellsCastLastTurnByAPlayer(): DynamicAmount =
        DynamicAmount.GreatestAmongPlayers(Player.Each, DynamicAmount.SpellsCastLastTurn(Player.You))

    /**
     * Spells [player] has cast this game, from any zone, countered or not. Zero while a spell is
     * being cast means it is the first: "if this spell is the first spell you've cast this game"
     * (Once Upon a Time). [cardName] counts only spells with that name ("you've cast another spell
     * named Approach of the Second Sun this game" — the resolving spell counts itself).
     */
    fun spellsCastThisGame(player: Player = Player.You, cardName: String? = null): DynamicAmount =
        DynamicAmount.SpellsCastThisGame(player, cardName)

    /** How many extra turns [player] has begun this game ("if you haven't begun an extra turn this game"). */
    fun extraTurnsBegunThisGame(player: Player = Player.You): DynamicAmount =
        DynamicAmount.ExtraTurnsBegunThisGame(player)

    /** Spells [player] cast during their own last turn (Arboria). */
    fun spellsCastDuringTheirLastTurn(player: Player): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.SPELLS_CAST_DURING_THEIR_LAST_TURN)

    /** Nontoken permanents [player] put onto the battlefield during their own last turn (Arboria). */
    fun nontokenPermanentsPutDuringTheirLastTurn(player: Player): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.NONTOKEN_PERMANENTS_PUT_DURING_THEIR_LAST_TURN)

    /** How many cards [player] started the game with in their deck. */
    fun startingDeckSize(player: Player = Player.You): DynamicAmount = DynamicAmount.StartingDeckSize(player)

    /** The starting life total of a player (20 in standard, 40 in commander). */
    fun startingLifeTotal(player: Player = Player.You): DynamicAmount =
        DynamicAmount.StartingLifeTotal(player)

    /**
     * A player's speed, 0–4 (Aetherdrift, CR 702.179) — "where X is your speed". A player with no
     * speed reads as 0 (CR 702.179f), so this never needs a guard.
     */
    fun speed(player: Player = Player.You): DynamicAmount = DynamicAmount.Speed(player)

    /**
     * How many dungeons [player] has completed this game (CR 309.7) — of the dungeon named [dungeon]
     * only, when it's given. "If you've completed a dungeon" is `Conditions.YouCompletedADungeon`.
     * [distinctNames] counts each dungeon name once — "for each differently named dungeon you've
     * completed".
     */
    fun dungeonsCompleted(
        player: Player = Player.You,
        dungeon: String? = null,
        distinctNames: Boolean = false
    ): DynamicAmount = DynamicAmount.DungeonsCompleted(player, dungeon, distinctNames)

    /**
     * How many counters of [counterType] a player currently has (CR 122.1 — counters placed on a
     * player rather than a permanent). Poison, energy, and rad counters all live here. `null`
     * [counterType] counts every kind.
     */
    fun playerCounterCount(counterType: CounterType?, player: Player = Player.You): DynamicAmount =
        DynamicAmount.PlayerCounterCount(counterType, player)

    /**
     * Times [player] has cycled a card this game (typecycling included), narrowed to cards named
     * [cardName] when set — "if you've cycled a card named Yidaro, Wandering Monster four or more
     * times this game".
     */
    fun cardsCycledThisGame(cardName: String? = null, player: Player = Player.You): DynamicAmount =
        DynamicAmount.CardsCycledThisGame(player, cardName)

    /**
     * A player's current energy counter total (CR 107.14) — "where X is the number of energy
     * counters you have" (Longtusk Cub, Electrostatic Pummeler).
     */
    fun energyCount(player: Player = Player.You): DynamicAmount =
        DynamicAmount.PlayerCounterCount(com.wingedsheep.sdk.core.CounterType.ENERGY, player)

    fun energyPaidOrLostThisTurn(player: Player = Player.You): DynamicAmount =
        DynamicAmount.TurnTracking(player, TurnTracker.ENERGY_PAID_OR_LOST)

    // =========================================================================
    // Entity property shortcuts (composable entity + property)
    // =========================================================================

    /** [property] of [entity] — the general form behind [powerOf], [manaValueOf], [countersOn], …. */
    fun propertyOf(entity: EffectTarget.SingleEntity, property: EntityNumericProperty): DynamicAmount =
        DynamicAmount.EntityProperty(entity, property)

    /** Number of enlist costs this object paid in the current combat, including repeated instances. */
    fun enlistmentsThisCombat(entity: EffectTarget.SingleEntity): DynamicAmount =
        propertyOf(entity, EntityNumericProperty.EnlistmentsThisCombat)

    /**
     * How many times this permanent's counted ability has resolved this turn, this resolution
     * included once the ability has run `IncrementAbilityResolutionCountEffect` (Bronze Cudgels).
     */
    fun abilityResolutionsThisTurn(): DynamicAmount =
        propertyOf(EffectTarget.Self, EntityNumericProperty.AbilityResolutionsThisTurn)

    /** [entity]'s power (a target handle, `EffectTarget.TriggeringEntity`, `IterationEntity`, …). */
    fun powerOf(entity: EffectTarget.SingleEntity): DynamicAmount = propertyOf(entity, EntityNumericProperty.Power)

    /** [entity]'s toughness. */
    fun toughnessOf(entity: EffectTarget.SingleEntity): DynamicAmount = propertyOf(entity, EntityNumericProperty.Toughness)

    /** [entity]'s mana value. */
    fun manaValueOf(entity: EffectTarget.SingleEntity): DynamicAmount = propertyOf(entity, EntityNumericProperty.ManaValue)

    /** The amount of mana spent to cast [entity] (a spell) — reduced by cost reductions, unlike its mana value. */
    fun manaSpentToCast(entity: EffectTarget.SingleEntity): DynamicAmount = propertyOf(entity, EntityNumericProperty.ManaSpent)

    /**
     * The number of permanents sacrificed to pay the costs of casting [entity] (a spell) — read
     * off the spell itself, so a cast trigger sees its spell's payment ("when you do, copy this
     * spell for each creature sacrificed this way" — Plumb the Forbidden).
     */
    fun permanentsSacrificedToCast(entity: EffectTarget.SingleEntity): DynamicAmount =
        propertyOf(entity, EntityNumericProperty.PermanentsSacrificedToCast)

    /** The number of [type] counters on [entity] (`null` = counters of any kind). */
    fun countersOn(entity: EffectTarget.SingleEntity, type: CounterType?): DynamicAmount =
        propertyOf(entity, EntityNumericProperty.CounterCount(type))

    fun sourcePower(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Power)

    fun sourceToughness(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.Toughness)

    /**
     * The source's own mana value — the ninth cell of the source/target/triggering grid the two
     * neighbouring blocks fill for power and toughness, and the only one that had no name.
     * "{2}, {T}, Sacrifice this artifact: You gain life equal to its mana value."
     */
    fun sourceManaValue(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.ManaValue)

    /** Power of the creature the source Aura/Equipment is attached to. */
    fun enchantedCreaturePower(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.EnchantedCreature, EntityNumericProperty.Power)

    fun targetPower(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.ContextTarget(index), EntityNumericProperty.Power)

    fun targetToughness(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.ContextTarget(index), EntityNumericProperty.Toughness)

    fun targetManaValue(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.ContextTarget(index), EntityNumericProperty.ManaValue)

    fun targetManaSpent(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.ContextTarget(index), EntityNumericProperty.ManaSpent)

    /** Number of distinct colors of the indexed cast-time target ("for each color of the creature it targets"). */
    fun targetColorCount(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.ContextTarget(index), EntityNumericProperty.ColorCount)

    /** Number of distinct colors of any referenced entity. */
    fun colorCountOf(entity: EffectTarget.SingleEntity): DynamicAmount =
        DynamicAmount.EntityProperty(entity, EntityNumericProperty.ColorCount)

    /**
     * The number of mana symbols of [colors] in the referenced entity's printed mana cost — the
     * per-object pip count ("with one or more blue mana symbols in its mana cost … create that
     * many", Namor the Sub-Mariner), *not* devotion. Use [devotionTo] for the whole-battlefield
     * count of CR 700.5. Hybrid and Phyrexian pips count for their colour(s) (CR 107.4e/f).
     */
    fun coloredManaSymbolsOf(entity: EffectTarget.SingleEntity, vararg colors: Color): DynamicAmount =
        DynamicAmount.EntityProperty(entity, EntityNumericProperty.ColoredManaSymbolCount(colors.toList()))

    fun sacrificedPower(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.SacrificedAsCost(index), EntityNumericProperty.Power)

    /** Mana value of the indexed permanent sacrificed to pay a spell or ability cost. */
    fun sacrificedManaValue(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.SacrificedAsCost(index), EntityNumericProperty.ManaValue)

    fun sacrificedToughness(index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.SacrificedAsCost(index), EntityNumericProperty.Toughness)

    fun countersOnSelf(type: CounterType?): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.CounterCount(type))

    fun countersOnTarget(type: CounterType?, index: Int = 0): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.ContextTarget(index), EntityNumericProperty.CounterCount(type))

    /**
     * Number of counters (of [type]; defaults to counters of every kind) on the triggering
     * permanent — "X is the number of counters on it" for an ANY-bound triggered ability such as
     * Spider-Man Noir's "whenever a creature you control attacks alone."
     */
    fun countersOnTriggering(type: CounterType? = null): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.TriggeringEntity, EntityNumericProperty.CounterCount(type))

    fun attachmentsOnSelf(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.Self, EntityNumericProperty.AttachmentCount())

    /**
     * Number of attachments of [kind] on the creature the source is attached to — the *enchanted*
     * creature for an Aura, the *equipped* creature for an Equipment; both read the same attachment
     * link. Defaults to [AttachmentKind.ANY]: every Aura and Equipment (With Great Power…:
     * "enchanted creature gets +2/+2 for each Aura and Equipment attached to it"). Pass
     * [AttachmentKind.EQUIPMENT] for the Equipment-only count an Equipment buffing its own host by
     * that host's Equipment needs (Golem-Skin Gauntlets: "equipped creature gets +1/+0 for each
     * Equipment attached to it" — which includes the Gauntlets themselves).
     *
     * Distinct from [attachmentsOnSelf], which counts attachments on the source itself.
     */
    fun attachmentsOnEnchantedCreature(kind: AttachmentKind = AttachmentKind.ANY): DynamicAmount =
        DynamicAmount.EntityProperty(
            EffectTarget.EnchantedCreature,
            EntityNumericProperty.AttachmentCount(kind)
        )

    /** Number of Auras attached to the source — "enchanted by two or more Auras" (Kitsune Mystic). */
    fun aurasAttachedToSelf(): DynamicAmount =
        DynamicAmount.EntityProperty(
            EffectTarget.Self,
            EntityNumericProperty.AttachmentCount(AttachmentKind.AURA)
        )

    /**
     * Number of Auras attached to the triggering permanent, optionally only those [controller]
     * controls — "draw a card for each Aura **you controlled** that was attached to it" (Hateful
     * Eidolon), "if an Aura you controlled was attached to it" (Dawn Evangel, as `>= 1`). A dies
     * trigger reads it from last-known information: the Auras and their controllers as the
     * creature last existed on the battlefield.
     */
    fun aurasAttachedToTriggering(controller: Player = Player.Any): DynamicAmount =
        DynamicAmount.EntityProperty(
            EffectTarget.TriggeringEntity,
            EntityNumericProperty.AttachmentCount(AttachmentKind.AURA, controller)
        )

    /**
     * Number of Curses attached to the player the source Curse enchants — "draw cards equal to the
     * number of Curses attached to that player" (Curse of Surveillance). Includes the source itself.
     * Players hold their Auras' attachment links like permanents do, and
     * [EffectTarget.EnchantedPermanent] names whatever the source is attached to, so this is
     * `AttachmentCount(CURSE)` read off that host.
     */
    fun cursesAttachedToEnchantedPlayer(): DynamicAmount =
        DynamicAmount.EntityProperty(
            EffectTarget.EnchantedPermanent,
            EntityNumericProperty.AttachmentCount(AttachmentKind.CURSE)
        )

    /** Number of Equipment attached to the source (Shagrat, Loot Bearer's amass amount). */
    fun equipmentAttachedToSelf(): DynamicAmount =
        DynamicAmount.EntityProperty(
            EffectTarget.Self,
            EntityNumericProperty.AttachmentCount(AttachmentKind.EQUIPMENT)
        )

    fun numberOfBlockers(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.TriggeringEntity, EntityNumericProperty.BlockerCount)

    fun triggeringManaValue(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.TriggeringEntity, EntityNumericProperty.ManaValue)

    fun triggeringPower(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.TriggeringEntity, EntityNumericProperty.Power)

    fun triggeringToughness(): DynamicAmount =
        DynamicAmount.EntityProperty(EffectTarget.TriggeringEntity, EntityNumericProperty.Toughness)

    /**
     * Number of distinct creatures that crewed or saddled this permanent this turn (source-
     * relative; includes contributors that have since left the battlefield). See
     * [DynamicAmount.CreaturesThatCrewedOrSaddledThisTurn]. Used by "for each creature that
     * crewed it this turn" (Luxurious Locomotive).
     */
    fun creaturesThatCrewedOrSaddledThisTurn(): DynamicAmount =
        DynamicAmount.CreaturesThatCrewedOrSaddledThisTurn

    /**
     * Number of permanents sacrificed by the current resolving effect ("this way"), read from the
     * effect context's `sacrificedPermanents`. See [DynamicAmount.PermanentsSacrificedThisWay]. Used
     * by "Create a Food token for each creature sacrificed this way" (Voracious Fell Beast).
     */
    fun permanentsSacrificedThisWay(): DynamicAmount =
        DynamicAmount.PermanentsSacrificedThisWay

    /**
     * Total power of the permanents sacrificed by the current resolving effect ("their total
     * power"), read from the same `sacrificedPermanents` snapshots as
     * [permanentsSacrificedThisWay]. See [DynamicAmount.TotalPowerSacrificedThisWay]. Used by
     * "exile the top X cards of your library, where X is their total power" (Kylox, Visionary
     * Inventor).
     */
    fun totalPowerSacrificedThisWay(): DynamicAmount =
        DynamicAmount.TotalPowerSacrificedThisWay

    /** Largest last-known power in the same snapshots as [totalPowerSacrificedThisWay]. */
    fun greatestPowerSacrificedThisWay(): DynamicAmount =
        DynamicAmount.ContextProperty(ContextPropertyKey.GREATEST_POWER_SACRIFICED_THIS_WAY)

    /**
     * "That many" — the number of repetitions a
     * [com.wingedsheep.sdk.scripting.effects.PayManaCostRepeatedlyEffect] was paid, read back out
     * of the resolution pipeline. Pair it with the matching `storeCountAs` when the effect uses a
     * non-default name.
     *
     * Hawkeye, Master Marksman: "you may pay {1} up to three times. When you do, choose up to
     * **that many** —" is `dynamicChooseCount = DynamicAmounts.timesPaid()` on the reflexive
     * trigger's modal.
     */
    fun timesPaid(
        storeCountAs: String =
            com.wingedsheep.sdk.scripting.effects.PayManaCostRepeatedlyEffect.TIMES_PAID
    ): DynamicAmount = DynamicAmount.VariableReference(storeCountAs)

    /** How many distinct entities are in the pipeline [collection] (typed form). */
    fun distinctEntitiesIn(collection: CollectionSlot): DynamicAmount = distinctEntitiesIn(listOf(collection))

    /** How many distinct entities appear across the pipeline [collections] (typed form). */
    fun distinctEntitiesIn(collections: List<CollectionSlot>): DynamicAmount =
        DynamicAmount.DistinctEntitiesInCollections(collections.map { it.key })

    /** How many distinct card types are among the cards in the pipeline [collection] (typed form). */
    fun distinctCardTypesIn(collection: CollectionSlot): DynamicAmount = distinctCardTypesIn(listOf(collection))

    /** How many distinct card types appear across the pipeline [collections] (typed form). */
    fun distinctCardTypesIn(collections: List<CollectionSlot>): DynamicAmount =
        DynamicAmount.DistinctCardTypesInCollections(collections.map { it.key })

    /** How many different names are among the cards in the pipeline [collection] (typed form). */
    fun distinctNamesIn(collection: CollectionSlot): DynamicAmount = distinctNamesIn(listOf(collection))

    /** How many different names appear across the pipeline [collections] (typed form). */
    fun distinctNamesIn(collections: List<CollectionSlot>): DynamicAmount =
        DynamicAmount.DistinctNamesInCollections(collections.map { it.key })

    /** The total mana value of the cards in [collection]. */
    fun manaValueSumOf(collection: CollectionSlot): DynamicAmount = manaValueSumOf(collection.key)

    /** Combined power of the objects in a stored collection, including continuous effects. */
    fun powerSumOf(collection: CollectionSlot): DynamicAmount =
        DynamicAmount.SumOfCollection(collection.key, CardMeasure.Power)

    fun toughnessSumOf(collection: CollectionSlot): DynamicAmount =
        DynamicAmount.SumOfCollection(collection.key, CardMeasure.Toughness)

    /** The number of mana symbols of [colors] in the mana costs of the cards in [collection] (typed form). */
    fun manaSymbolsIn(collection: CollectionSlot, vararg colors: Color): DynamicAmount =
        manaSymbolsIn(collection.key, *colors)

    /** The mana value of the (first) card in [collection]. */
    fun manaValueOf(collection: CollectionSlot): DynamicAmount = DynamicAmount.StoredCardManaValue(collection.key)

    /** The mana value of the (first) card an effect outside a pipeline stored under [collectionName]. */
    fun manaValueOf(collectionName: String): DynamicAmount = DynamicAmount.StoredCardManaValue(collectionName)
}
