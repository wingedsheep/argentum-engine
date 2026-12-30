package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.CouldCastSorcery
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.conditions.IsNotYourTurn
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Grants flash to spells matching a filter.
 * Used for Quick Sliver: "Any player may cast Sliver spells as though they had flash."
 * Used for Raff Capashen: "You may cast historic spells as though they had flash."
 *
 * The engine checks for this static ability on any permanent on the battlefield
 * when determining if a non-instant spell can be cast at instant speed.
 *
 * @property filter The filter that spells must match to gain flash
 * @property controllerOnly If true, only the permanent's controller benefits (default: false = any player)
 * @property nthOfTypePerTurn When set, only the Nth matching spell a player casts each turn gains
 *   flash (1-indexed; counts the spell being cast). `1` is "the **first** [type] spell you cast each
 *   turn … can be cast as though it had flash" (Radagast of Rhosgobel). The timing half of the same
 *   "first spell each turn" gate that [CostGating.NthOfTypePerTurn] applies to cost, and it counts
 *   the same way — off the caster's spells-cast-this-turn record, so a matching spell already cast
 *   this turn closes the window even if it was countered. `null` (default) grants flash to every
 *   matching spell, the Quick Sliver / Raff Capashen shape.
 */
@SerialName("GrantFlashToSpellType")
@Serializable
data class GrantFlashToSpellType(
    val filter: GameObjectFilter,
    val controllerOnly: Boolean = false,
    val nthOfTypePerTurn: Int? = null,
    /** Match the enchant ability itself, not just a creature that happens to be a legal target. */
    val enchantFilter: GameObjectFilter? = null
) : StaticAbility {
    init {
        require(nthOfTypePerTurn == null || nthOfTypePerTurn >= 1) {
            "nthOfTypePerTurn must be at least 1, was $nthOfTypePerTurn"
        }
    }

    override val description: String = buildDescription()

    private fun buildDescription(): String {
        val subject = if (controllerOnly) "you cast" else "any player casts"
        return if (nthOfTypePerTurn != null) {
            // The gate names a single spell, so the whole clause goes singular.
            "The ${ordinal(nthOfTypePerTurn)} ${filter.description} spell $subject each turn " +
                "can be cast as though it had flash"
        } else if (controllerOnly) {
            "You may cast ${filter.description} spells as though they had flash"
        } else {
            "Any player may cast ${filter.description} spells as though they had flash"
        }
    }

    private fun ordinal(n: Int): String = when (n) {
        1 -> "first"
        2 -> "second"
        3 -> "third"
        4 -> "fourth"
        5 -> "fifth"
        else -> {
            val suffix = when {
                n % 100 in 11..13 -> "th"
                n % 10 == 1 -> "st"
                n % 10 == 2 -> "nd"
                n % 10 == 3 -> "rd"
                else -> "th"
            }
            "$n$suffix"
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newEnchantFilter = enchantFilter?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newEnchantFilter !== enchantFilter) {
            copy(filter = newFilter, enchantFilter = newEnchantFilter)
        } else this
    }
}

/**
 * Spells matching a filter can't be countered.
 * Used for Root Sliver: "Sliver spells can't be countered."
 *
 * The engine checks for this static ability on any permanent on the battlefield
 * when a spell would be countered. If the spell matches the filter, the counter
 * attempt fails.
 *
 * @property filter The filter that spells must match to be uncounterable
 * @property includesAbilities When true, activated/triggered abilities matching [filter] also can't
 *   be countered (Spider-Punk: "Spells **and abilities** can't be countered"). Default false — a
 *   plain "spells can't be countered" grant leaves abilities counterable.
 */
@SerialName("GrantCantBeCountered")
@Serializable
data class GrantCantBeCountered(
    val filter: GameObjectFilter,
    val includesAbilities: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        append("${filter.description} spells")
        if (includesAbilities) append(" and abilities")
        append(" can't be countered")
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Grants an alternative casting cost for spells cast by this permanent's controller.
 * Used for cards like Jodah, Archmage Eternal: "You may pay {W}{U}{B}{R}{G} rather than pay
 * the mana cost for spells you cast."
 *
 * When a player controls a permanent with this ability, they may choose to pay the
 * alternative cost instead of the spell's normal mana cost. Alternative costs cannot
 * be combined with other alternative costs (e.g., flashback).
 *
 * Per Rule 118.9a, additional costs, cost increases, and cost reductions still apply
 * to the alternative cost.
 *
 * The granted cost has the same two halves as a card's own [SelfAlternativeCost] — a mana half
 * and a list of non-mana [AdditionalCost]s — because "rather than pay the mana cost" says nothing
 * about the substituted cost being mana. Conspiracy Unraveler's "You may collect evidence 10
 * rather than pay the mana cost for spells you cast" is the whole cost in the non-mana half, with
 * `cost = "{0}"` standing in for the absent mana half (the same `{0}` idiom Fireblast and Force of
 * Vigor use for their own alternative costs).
 *
 * The grant can be narrowed to the spells it covers and can carry its own timing permission:
 * Primal Prayers' "You may cast creature spells with mana value 3 or less by paying {E} rather than
 * paying their mana costs. If you cast a spell this way, you may cast it as though it had flash." is
 * `GrantAlternativeCastingCost("{0}", listOf(PayPlayerCounters(ENERGY, 1)),
 * spellFilter = Creature.manaValueAtMost(3), asThoughFlash = true)`. The flash belongs to *this*
 * cost — the same creature cast for its mana cost is still sorcery-speed — so it is not a
 * [GrantFlashToSpellType].
 *
 * @property cost The alternative mana cost string (e.g., "{W}{U}{B}{R}{G}"), `"{0}"` when the
 *   substituted cost is entirely non-mana.
 * @property additionalCosts The non-mana half, paid alongside [cost] whenever this grant is the
 *   alternative cost the caster chose. Gated on `AlternativeCostType.GRANTED` at payment time so a
 *   different alternative cost never drags these in.
 * @property spellFilter Which spells the grant covers, matched against the card being cast
 *   (default every spell).
 * @property asEvokeFromHand Offer this as a separate evoke cost on spells cast from hand.
 *   This leaves any printed evoke ability and its own payment available.
 * @property asThoughFlash A spell cast by paying this cost may be cast as though it had flash
 *   (CR 702.8). Only the granted-cost cast gains the timing; other ways of casting the card don't.
 * @property payManaValue "pay {X} rather than its mana cost, where X is its mana value" (Kentaro, the
 *   Smiling Cat): X is fixed per spell instead of chosen, so [cost] must be exactly `"{X}"`.
 */
@SerialName("GrantAlternativeCastingCost")
@Serializable
data class GrantAlternativeCastingCost(
    val cost: String,
    val additionalCosts: List<AdditionalCost> = emptyList(),
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    val asThoughFlash: Boolean = false,
    val controllerOnly: Boolean = true,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val oncePerTurn: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val duringYourTurnOnly: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val asEvokeFromHand: Boolean = false,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val payManaValue: Boolean = false,
) : StaticAbility {
    init {
        require(!payManaValue || cost == "{X}") { "payManaValue fixes the X of a cost that is exactly {X}, not $cost" }
    }

    override val description: String = buildString {
        if (asEvokeFromHand) {
            append("${spellFilter.description} spells you cast from your hand gain evoke $cost as you cast them")
            return@buildString
        }
        if (oncePerTurn) append(if (duringYourTurnOnly) "Once during each of your turns: " else "Once each turn: ")
        else if (duringYourTurnOnly) append("During your turn: ")
        if (!controllerOnly && cost == "{0}" && additionalCosts.isEmpty()) {
            append("Any player may cast ${spellFilter.description} spells without paying their mana costs")
        } else if (spellFilter == GameObjectFilter.Any) {
            append("You may ${describePayment()} rather than pay the mana cost for spells you cast")
        } else {
            append("You may cast ${spellFilter.description} spells by ${describePayment().replaceFirst("pay ", "paying ")} ")
            append("rather than paying their mana costs")
        }
        if (payManaValue) append(", where X is that spell's mana value")
        if (asThoughFlash) append(if (controllerOnly) ". If you cast a spell this way, you may cast it as though it had flash" else " and as though they had flash")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newCosts = additionalCosts.applyTextReplacement(replacer)
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newCosts == additionalCosts && newFilter == spellFilter) this
        else copy(additionalCosts = newCosts, spellFilter = newFilter)
    }

    /**
     * "pay {W}{U}{B}{R}{G}" / "collect evidence 10" / "pay {2} and sacrifice a creature".
     *
     * The mana half is dropped from the wording when it is `{0}`, so a purely non-mana grant reads
     * as its oracle text does rather than as "pay {0} and …". A grant with neither half is
     * degenerate; it falls back to naming the mana cost so the description is never blank.
     */
    private fun describePayment(): String {
        val parts = buildList {
            if (cost != "{0}" || additionalCosts.isEmpty()) add("pay $cost")
            additionalCosts.forEach { add(it.description.replaceFirstChar { c -> c.lowercaseChar() }) }
        }
        return parts.joinToString(" and ")
    }
}

/**
 * You may cast cards exiled with this permanent (linked via LinkedExileComponent).
 * The [filter] restricts which exiled cards can be cast (e.g., GameObjectFilter.Nonland
 * for "you may cast spells from among cards exiled with ~").
 *
 * When this permanent leaves the battlefield, the static ability naturally ceases to apply
 * and the exiled cards can no longer be cast. The cards remain in exile.
 *
 * Used by Rona, Disciple of Gix and similar cards. Dawnhand Dissident uses the
 * [duringYourTurnOnly] timing restriction and the [additionalCost] gate (a distributed
 * counter-removal) to gate its reanimation ability.
 *
 * @property filter Which exiled cards can be cast
 * @property duringYourTurnOnly If true, only legal during the controller's turn
 * @property additionalCost Optional additional cost that must be paid alongside the spell's mana cost
 */
@SerialName("GrantMayCastFromLinkedExile")
@Serializable
data class GrantMayCastFromLinkedExile(
    val filter: GameObjectFilter = GameObjectFilter.Companion.Nonland,
    val duringYourTurnOnly: Boolean = false,
    val additionalCost: AdditionalCost? = null,
    /**
     * When true, restricts the permission to cards owned by the granter's controller.
     * Dawnhand Dissident's "cards you own exiled with this creature" — exiling an
     * opponent's graveyard card is still permitted, but only the exiler can ever
     * cast it, not the granter, so those stripped cards sit in exile permanently.
     */
    val ownedByYou: Boolean = false,
    /**
     * When true, the spell may be cast without paying its mana cost
     * (Maralen, Fae Ascendant). The spell still pays any other mandatory
     * additional costs.
     */
    val withoutPayingManaCost: Boolean = false,
    /**
     * When true, this permission may be used at most once per turn. A successful
     * cast marks the granter with [com.wingedsheep.engine.state.components.battlefield.MayCastFromLinkedExileUsedThisTurnComponent]
     * (cleared at end of turn).
     *
     * The allowance belongs to the *permanent*, not to a kind of play: when [filter] admits land
     * cards, playing a land from the pile spends the same marker a cast would. That is what
     * Hauken's Insight's "Once during each of your turns, you may play a land **or** cast a spell
     * from among the cards exiled with this permanent" asks for — one play per turn, the
     * controller's choice which.
     */
    val oncePerTurn: Boolean = false,
    /**
     * Optional cap on the cast spell's mana value. The amount is evaluated each
     * time legality is checked, so dynamic counts (e.g. "the number of Elves and
     * Faeries you control") update live as the battlefield changes.
     */
    val maxManaValue: DynamicAmount? = null,
    /**
     * When true, only cards exiled this turn are eligible (Maralen). Checked via
     * [com.wingedsheep.engine.state.components.battlefield.ExileEntryTurnComponent].
     */
    val exiledThisTurnOnly: Boolean = false,
    /**
     * Cast-this-way entry rider (CR 614-style): when set, a permanent cast from this linked-exile
     * pile *under this grant* enters the battlefield with one counter of that type on it. Mirrors
     * [MayCastFromGraveyard.entersWithCounter], but for the linked-exile cast path. Defaults to null
     * (no rider), so existing linked-exile cast cards are unaffected.
     *
     * Intrepid Paleontologist: `entersWithCounter = CounterType.FINALITY` — "If you cast a spell this
     * way, that creature enters with a finality counter on it."
     */
    val entersWithCounter: com.wingedsheep.sdk.core.CounterType? = null,
    /**
     * "…, and mana of any type can be spent to cast that spell" (CR 609.4b): when true, the colored
     * requirements of a spell cast *through this grant* may be paid with mana of any type. Scoped to
     * the permission rather than a blanket [SpendAnyManaTypeForSpells] for the same reason as
     * [MayPlayCardsFromExile.withAnyManaType] — the relaxation belongs to spells cast this way, not
     * to the card wherever it is cast from. Read by the linked-exile cast enumerator (cost display and
     * affordability) and by the cast handler's payment. Null Summoner.
     */
    val withAnyManaType: Boolean = false,
    /** Every player can use this grant on their own turn. */
    val eachActivePlayer: Boolean = false,
    val withAnyManaColor: Boolean = false,
    /** "When they do" — the player using the grant is the triggering player. */
    val onPlayRider: com.wingedsheep.sdk.scripting.effects.Effect? = null,
) : StaticAbility {
    override val description: String = buildString {
        // "pay life equal to its mana value rather than pay its mana cost" — Valgavoth, Terror Eater
        // (the grant waives the mana cost via [withoutPayingManaCost] and substitutes the life cost).
        if (additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell) {
            if (duringYourTurnOnly) append("During your turn, you may play ") else append("You may play ")
            append("cards exiled with this permanent")
            if (exiledThisTurnOnly) append(" this turn")
            append(". If you cast a spell this way, pay life equal to its mana value rather than pay its mana cost.")
            return@buildString
        }
        // An unrestricted filter admits lands, which are *played*, not cast (CR 305.1) — the
        // Valgavoth / Hauken's Insight wording. Any type predicate at all excludes them.
        val admitsLands = filter.cardPredicates.isEmpty() && filter.anyOf.isEmpty()
        val verb = if (admitsLands) "play" else "cast"
        // `GameObjectFilter.Any.description` is already the noun ("card"), so naming the filter and
        // then appending "card"/"cards" would read "a card card exiled with this permanent".
        val noun = if (admitsLands) "" else "${filter.description} "
        if (eachActivePlayer) append("During each player's turn, that player may $verb ")
        else if (duringYourTurnOnly) append("During your turn, you may $verb ")
        else append("You may $verb ")
        if (oncePerTurn) append("a ")
        append(noun)
        if (maxManaValue != null) append("with mana value less than or equal to ${maxManaValue.description} ")
        if (ownedByYou) append("cards you own ")
        else if (oncePerTurn) append("card ")
        else append("cards ")
        append("exiled with this permanent")
        if (exiledThisTurnOnly) append(" this turn")
        if (withoutPayingManaCost) append(" without paying its mana cost")
        if (additionalCost != null) append(" by ${additionalCost.description.lowercase()} in addition to paying their other costs")
        if (withAnyManaType) append(", and mana of any type can be spent to cast those spells")
        if (withAnyManaColor) append(", spending mana as though it were mana of any color")
        if (oncePerTurn) append(". This ability may be used only once each turn")
        append(".")
        onPlayRider?.let { append(" When they do, ${it.description.replaceFirstChar { c -> c.lowercase() }}.") }
        if (entersWithCounter != null) {
            append(" If you cast a spell this way, that permanent enters with a ${entersWithCounter.printed} counter on it.")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAdditional = additionalCost?.applyTextReplacement(replacer)
        val newMaxManaValue = maxManaValue?.applyTextReplacement(replacer)
        val newRider = onPlayRider?.applyTextReplacement(replacer)
        if (newFilter === filter && newAdditional === additionalCost && newMaxManaValue === maxManaValue &&
            newRider === onPlayRider
        ) return this
        return copy(filter = newFilter, additionalCost = newAdditional, maxManaValue = newMaxManaValue, onPlayRider = newRider)
    }
}

/**
 * Grants a keyword (typically a cost-modifying one like CONVOKE or DELVE) to spells cast by this
 * permanent's controller that match [spellFilter].
 *
 * Used for cards like Eirdu, Carrier of Dawn: "Creature spells you cast have convoke." The engine
 * consults battlefield permanents with this static ability when computing legal casts and alternative
 * payments, treating the granted keyword as if it were printed on the spell.
 *
 * Scoped to the controller of the source permanent — "you cast" semantics in the oracle text.
 *
 * @property keyword The keyword that matching spells gain while this permanent is in play.
 * @property spellFilter Which spells gain the keyword (defaults to creature spells).
 * @property keywordParameter Numeric parameter for parameterized keywords (e.g. Casualty N — the
 *   power threshold), or null for parameterless keywords like Convoke/Conspire. Read by the engine
 *   when the granted keyword needs a number (e.g. Silverquill: "instant and sorcery spell you cast
 *   has casualty 1" → `keyword = CASUALTY, keywordParameter = 1`).
 * @property fromZone When set, only spells cast **from** this zone gain the keyword — "Spells you
 *   cast from exile have convoke" (Hoarding Broodlord) → `fromZone = Zone.EXILE`. The zone is the
 *   one the spell left when it was cast (CR 601.2a), not where it is now; null means any zone.
 * @property fromZoneOtherThan When set, only spells cast from any other zone gain the keyword — "The
 *   first spell you cast from anywhere other than your hand each turn has demonstrate" (The Twelfth
 *   Doctor) → `fromZoneOtherThan = Zone.HAND`.
 */
@SerialName("GrantKeywordToOwnSpells")
@Serializable
data class GrantKeywordToOwnSpells(
    val keyword: Keyword,
    val spellFilter: GameObjectFilter = GameObjectFilter.Creature,
    val keywordParameter: Int? = null,
    val fromZone: Zone? = null,
    /** Only the first spell each turn that this grant covers (filter and zone alike) gets the keyword. */
    val firstEachTurn: Boolean = false,
    /** An explicit cost including colored mana, e.g. replicate {2}{U}. */
    val keywordCost: ManaCost? = null,
    /** Which players' spells receive the keyword, relative to the source controller. */
    val player: Player = Player.You,
    val fromZoneOtherThan: Zone? = null,
    /** A post-payment grant. The producing permanent's types are captured when it makes the mana. */
    val paidWithManaFrom: CardType? = null,
) : StaticAbility {
    init {
        require(fromZone == null || fromZoneOtherThan == null) { "Name one zone the spells are or aren't cast from" }
        require(player == Player.You || player == Player.Each || player == Player.EachOpponent)
        require(keyword != Keyword.RIPPLE || keywordParameter != null) { "Granted ripple needs a keywordParameter" }
    }
    override val description: String = buildString {
        val noun = if (firstEachTurn) "spell" else "spells"
        val covered = if (spellFilter == GameObjectFilter.Any) noun else "${spellFilter.description} $noun"
        append(if (firstEachTurn) "The first $covered" else covered.replaceFirstChar { it.uppercase() })
        if (player == Player.You) append(" you cast")
        if (player == Player.EachOpponent) append(" your opponents cast")
        fromZone?.let { append(" from ${it.displayName.lowercase()}") }
        fromZoneOtherThan?.let { append(" from anywhere other than ${it.displayName.lowercase()}") }
        append(if (firstEachTurn) " each turn has " else " have ")
        append(keyword.displayName.lowercase())
        keywordParameter?.let { append(" $it") }
        keywordCost?.let { append(" $it") }
        paidWithManaFrom?.let { append(" if mana from ${it.displayName.lowercase()}s was spent to cast them") }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * "As an additional cost to cast [spellFilter] spells, you may pay any amount of mana. If you do,
 * that creature enters with that many additional [counterType] counters on it." (Chorus of the
 * Conclave.)
 *
 * While a permanent with this ability is on the battlefield, every matching spell its controller
 * casts carries an optional *additional* cost of `{N}` generic mana, for an N the caster announces
 * while casting (CR 601.2b) — zero declines it. The payment rides the cast action
 * (`CastSpell.additionalManaForCounters`), is added on top of whatever else pays for the spell (an
 * additional cost survives a free or alternative cast, CR 601.2f), and is recorded on the spell; the
 * permanent the spell becomes enters with N more [counterType] counters.
 *
 * The ability matters only **as the spell is cast** (rulings): it does nothing for a creature put
 * onto the battlefield by an effect, and the source must already be on the battlefield — it can't
 * pay for itself. Once paid, the counters are the spell's: they arrive even if the source has left
 * the battlefield by the time the spell resolves. Scoped to the source's controller ("you").
 *
 * @property spellFilter Which spells may take the payment (Chorus: creature spells).
 * @property counterType The counter placed once per mana paid.
 */
@SerialName("AdditionalManaForEntryCounters")
@Serializable
data class AdditionalManaForEntryCounters(
    val spellFilter: GameObjectFilter = GameObjectFilter.Creature,
    val counterType: CounterType =
        CounterType.PLUS_ONE_PLUS_ONE
) : StaticAbility {
    override val description: String =
        "As an additional cost to cast ${spellFilter.description} spells, you may pay any amount of mana. " +
            "If you do, that creature enters with that many additional ${counterType.printed} counters on it"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * Grants **web-slinging [cost]** (CR 702.188) to spells the controller casts that match
 * [spellFilter]. Web-slinging carries a [ManaCost], which the generic [GrantKeywordToOwnSpells]
 * (keyword + optional int) cannot express, so it gets its own static. Read by the web-slinging cast
 * enumerator / handler via `WebSlinging.effectiveWebSlinging`, alongside printed web-slinging.
 *
 * Amazing Spider-Man: "Each legendary spell you cast that's one or more colors has web-slinging
 * {G}{W}{U}" → `GrantWebSlingingToSpells({G}{W}{U}, GameObjectFilter.legendary + IsColored)`.
 *
 * @property cost The granted web-slinging cost.
 * @property spellFilter Which spells you cast gain web-slinging (matched against the spell's card).
 */
@SerialName("GrantWebSlingingToSpells")
@Serializable
data class GrantWebSlingingToSpells(
    val cost: ManaCost,
    val spellFilter: GameObjectFilter
) : StaticAbility {
    override val description: String =
        "${spellFilter.description.replaceFirstChar { it.uppercase() }} spells you cast have web-slinging $cost"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * Grants **offspring [cost]** (CR 702.175) to spells the controller casts that match [spellFilter] —
 * Zinnia, Valley's Voice: "Creature spells you cast gain offspring {2} as you cast them."
 *
 * Both halves of the keyword come with the grant (CR 702.175a): the cast enumerators offer an
 * "Offspring" variant paying [cost] on top of the spell's own costs, declared under
 * [ChoiceSlot.OFFSPRING]; and the permanent a paid spell becomes has the "when this permanent
 * enters, if its offspring cost was paid, create a token that's a copy of it, except it's 1/1"
 * trigger (`Offspring.tokenCopyAbility`) — synthesized by the engine off that slot, so it fires
 * even if the granter has left by the time the spell resolves, and not if the permanent has lost
 * all abilities as it enters (the offspring rulings).
 *
 * Closest neighbours: [GrantKeywordToOwnSpells] grants a parameterless (or Int-parameterised)
 * [Keyword] and can't carry a [ManaCost]; [GrantWebSlingingToSpells] carries a cost but grants an
 * alternative cost, not an optional additional one with an enters trigger.
 *
 * A grant is one instance of offspring on top of any printed one (CR 702.175b); the cast action
 * declares one optional-cost slot, so a creature with printed offspring (or kicker) pays either its
 * own or the granted cost on a given cast, not both. Scoped to the source's controller ("you").
 *
 * @property cost The granted offspring cost.
 * @property spellFilter Which spells gain offspring (Zinnia: creature spells).
 */
@SerialName("GrantOffspringToOwnSpells")
@Serializable
data class GrantOffspringToOwnSpells(
    val cost: ManaCost,
    val spellFilter: GameObjectFilter = GameObjectFilter.Creature
) : StaticAbility {
    override val description: String =
        "${spellFilter.description.replaceFirstChar { it.uppercase() }} spells you cast gain offspring $cost as you cast them"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * Grants warp (CR 702.185) to cards in the granter's controller's hand that match [filter].
 * Models oracle text like "Artifact cards and red creature cards in your hand have warp {2}{R}."
 *
 * Read by the cast-from-hand enumerator and the cast handler the same way printed
 * [KeywordAbility.Warp] is read: the granted warp surfaces an alternative "Cast (Warp)" legal
 * action whose cost is [cost], the spell is marked `wasWarped` on resolution, and the
 * post-resolution permanent is exiled at the beginning of the next end step (CR 702.185b),
 * after which it can be cast again from exile for its regular mana cost (CR 702.185a — the
 * warp alternative cost is hand-only). The grant is controller-only — only the source
 * permanent's controller benefits.
 *
 * Hand-only by design: CR 702.185a restricts warp to the hand, and the granter's oracle text
 * scopes the grant to cards "in your hand". This static doesn't extend warp to other zones —
 * warp-exiled cards are recast from exile via the standard `MayPlayPermission` (regular mana
 * cost), independent of whether the original cast used printed or granted warp.
 *
 * @property filter Which cards in the controller's hand gain warp (e.g., artifact or red creature)
 * @property cost The warp mana cost the granted ability uses
 */
@SerialName("GrantWarpToCardsInHand")
@Serializable
data class GrantWarpToCardsInHand(
    val filter: GameObjectFilter,
    val cost: ManaCost
) : StaticAbility {
    override val description: String =
        "${filter.description.replaceFirstChar { it.uppercase() }} in your hand have warp $cost"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Grants emerge (CR 702.119) to spells the granter's controller casts that match [spellFilter], with
 * an emerge cost equal to **each spell's own mana cost** — Herigast, Erupting Nullkite: "Each
 * creature spell you cast has emerge. The emerge cost is equal to its mana cost."
 *
 * The granted emerge is read exactly like a printed [KeywordAbility.Emerge]: the caster sacrifices
 * a creature and pays the spell's mana cost reduced by that creature's mana value (generic portion
 * only). Because the cost is the spell's mana cost, the only saving is the sacrifice's reduction.
 *
 * Read wherever emerge is cast from (the hand). A printed emerge on the spell wins over the grant.
 * The grant is checked as the cast is proposed and validated, so the granter itself may be the
 * creature sacrificed (Herigast's ruling: losing control of it mid-cast doesn't matter).
 * Controller-only — the source permanent's controller is the only beneficiary.
 *
 * @property spellFilter Which spells gain emerge (Herigast: creature spells).
 */
@SerialName("GrantEmergeToOwnSpells")
@Serializable
data class GrantEmergeToOwnSpells(
    val spellFilter: GameObjectFilter = GameObjectFilter.Creature
) : StaticAbility {
    override val description: String =
        "Each ${spellFilter.description.lowercase()} spell you cast has emerge. The emerge cost is equal to its mana cost"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * Grants miracle (CR 702.94) to cards in the granter's controller's hand that match [filter].
 * Models oracle text like "Each instant and sorcery card in your hand has miracle {2}."
 * (Lorehold, the Historian).
 *
 * Read the same way printed [KeywordAbility.Miracle] is read: when a matching card is the first
 * card its owner draws in a turn, they may reveal it, and the miracle trigger ([Miracle]) lets them
 * cast it for [cost] as it resolves. Hand-only by design (CR 702.94a — the miracle ability
 * functions only while the card is in hand).
 *
 * @property filter Which cards in the controller's hand gain miracle (e.g. instant or sorcery).
 * @property cost The miracle mana cost the granted ability uses.
 */
@SerialName("GrantMiracleToCardsInHand")
@Serializable
data class GrantMiracleToCardsInHand(
    val filter: GameObjectFilter,
    val cost: ManaCost? = null,
    /** Without a fixed cost, derive the miracle cost from the drawn card's mana cost. */
    val genericReduction: Int = 0
) : StaticAbility {
    init {
        require(genericReduction >= 0 && (cost == null || genericReduction == 0))
    }

    override val description: String =
        "${filter.description.replaceFirstChar { it.uppercase() }} in your hand have miracle " +
            (cost?.toString() ?: "for their mana cost reduced by {$genericReduction}")
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Grants a cycling ability (CR 702.29) to the cards matching [filter] in the hands of [players].
 * Models oracle text like "Each creature card in your hand has cycling {1}{U}." (Rhet-Tomb Mystic)
 * and "Each Sliver card in each player's hand has slivercycling {3}." (Homing Sliver).
 *
 * Read wherever printed [KeywordAbility.Cycling] is read — the cycling enumerator, `CycleCardHandler`
 * and `TypecycleCardHandler` all go through `CyclingGrants`, so a granted cycling is paid, discarded,
 * counted and triggers exactly like a printed one. The player whose hand holds the card
 * activates it. A card that already has cycling keeps it and gains this one beside it — two separate
 * activated abilities — so the player picks which cost to pay. Hand-only by construction: cycling functions only from hand (CR 702.29a).
 *
 * @property filter Which cards in those hands gain the ability (e.g. creature cards), read relative to
 *   the granter's controller.
 * @property cycling The granted ability, as a card would print it: `KeywordAbility.cycling("{1}{U}")` or
 *   `KeywordAbility.typecycling("Sliver", "{3}")`.
 * @property players Whose hands the grant reaches, relative to the granter's controller.
 */
@SerialName("GrantCyclingToCardsInHand")
@Serializable
data class GrantCyclingToCardsInHand(
    val filter: GameObjectFilter,
    val cycling: KeywordAbility.Cycling,
    val players: Player = Player.You
) : StaticAbility {
    override val description: String =
        "Each ${filter.description} in ${players.possessive} hand has " +
            cycling.description.replaceFirstChar { it.lowercase() }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newSearch = cycling.searchFilter?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newSearch !== cycling.searchFilter) {
            copy(filter = newFilter, cycling = cycling.copy(searchFilter = newSearch))
        } else this
    }
}

/**
 * Grants madness (CR 702.35) to cards the granter's controller **owns** that match [filter] and
 * aren't on the battlefield, with the madness cost equal to each card's own mana cost. Models
 * Falkenrath Gorger: "Each Vampire creature card you own that isn't on the battlefield has madness.
 * The madness cost is equal to its mana cost."
 *
 * Cost-free by construction: "equal to its mana cost" is the only shape printed on a card, so the
 * granted cost is derived per card rather than carried here. Should a grant with a fixed cost ever
 * print, that's a second field, not a second static.
 *
 * Read by the discard path exactly where printed madness is read — `MadnessGrants` is consulted by
 * the zone-change replacement that diverts a discard to exile, so a granted madness behaves
 * identically to a printed one: same exile redirect, same CR 702.35a cast offer, same fixed
 * alternative cost stamped on the exiled card. Because the exiled card carries the cost from that
 * moment on, the grant leaving the battlefield mid-trigger doesn't revoke the offer.
 *
 * The "isn't on the battlefield" clause is the card's own wording; madness only ever *functions*
 * from a hand (CR 702.35a replaces a discard), so in practice the grant is read for cards being
 * discarded from their owner's hand.
 *
 * @property filter Which cards the controller owns gain madness (e.g. Vampire creature card).
 */
@SerialName("GrantMadnessToOwnedCards")
@Serializable
data class GrantMadnessToOwnedCards(
    val filter: GameObjectFilter
) : StaticAbility {
    override val description: String =
        "Each ${filter.description} you own that isn't on the battlefield has madness. " +
            "The madness cost is equal to its mana cost."
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * "[filter] cards in your graveyard have dredge [amount]." A whole-graveyard grant of dredge
 * (CR 702.52) to every card in the controller's graveyard matching [filter] — The Necrobloom's
 * "Land cards in your graveyard have dredge 2."
 *
 * Read by the draw-replacement gatherer exactly where printed dredge is read, so a granted dredge
 * behaves identically to a printed one: optional, needs at least [amount] cards in the library, and
 * rechecked on each draw of a multi-card instruction. A card with printed dredge that also matches
 * the grant has both abilities and its owner picks one (CR 616.1). The grant ends the moment the
 * granting permanent leaves the battlefield or changes controller.
 *
 * @property filter Which graveyard cards gain dredge (matched against the card's characteristics).
 * @property amount The granted dredge number.
 */
@SerialName("GraveyardCardsHaveDredge")
@Serializable
data class GraveyardCardsHaveDredge(
    val filter: GameObjectFilter,
    val amount: Int
) : StaticAbility {
    init {
        require(amount >= 0) { "Dredge amount must not be negative" }
    }
    override val description: String = "Each ${filter.description} card in your graveyard has dredge $amount"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * A rule granted to a player for playing lands and casting spells from graveyards.
 * [Mode.OTHERS_AS_OWN] broadens the reach of existing permissions, including flashback.
 * [Mode.PROHIBIT_OWN] overrides even an explicit permission to play a particular card.
 * Neither changes ownership, the cards available to pay costs or who may activate abilities.
 *
 * [MayCastFromGraveyard] supplies a permission of its own. [PlayersCantCastSpells] covers
 * spells alone and cannot distinguish whose graveyard the card is played from.
 */
@Serializable
@SerialName("GraveyardPlayRule")
data class GraveyardPlayRule(val mode: Mode) : StaticAbility {
    @Serializable
    enum class Mode { OTHERS_AS_OWN, PROHIBIT_OWN }

    override val description: String
        get() = when (mode) {
            Mode.OTHERS_AS_OWN -> "You may play cards from other players' graveyards as though they were in your graveyard."
            Mode.PROHIBIT_OWN -> "You can't play lands or cast spells from your graveyard."
        }
}

/**
 * You may cast spells matching [filter] from your graveyard, optionally by paying [lifeCost]
 * life in addition to their other costs. Only during your turn if [duringYourTurnOnly] is true.
 *
 * Normal timing rules still apply — instants any time you have priority, everything else only
 * at sorcery speed. A spell cast this way uses its normal mana cost (plus the optional life cost).
 *
 * Used for:
 *  - Festival of Embers: `MayCastFromGraveyard(InstantOrSorcery, lifeCost = 1, duringYourTurnOnly = true)`
 *  - Yawgmoth's Agenda: `MayCastFromGraveyard(Nonland)` — free, any spell type, any turn.
 *  - The Tomb of Aclazotz (Tarrian's Journal back): `MayCastFromGraveyard(Creature,
 *    entersWithCounter = CounterType.FINALITY, addedSubtypeOnEntry = "Vampire")` — a permanent cast
 *    from the graveyard under this grant enters with a finality counter and gains the subtype.
 *  - Gisa and Geralf: `MayCastFromGraveyard(Creature.withSubtype("Zombie"),
 *    duringYourTurnOnly = true, oncePerTurn = true)` — "Once during each of your turns, you may
 *    cast a Zombie creature spell from your graveyard."
 *
 * [entersWithCounter] and [addedSubtypeOnEntry] are the **cast-this-way entry rider** (CR 614-style):
 * they apply only to a permanent cast from the graveyard *under this grant* — when it resolves onto
 * the battlefield it enters with one counter of that type and gains the subtype "in addition to its
 * other types" (a persistent characteristic, for as long as it remains on the battlefield). Both
 * default to null (no rider), so existing graveyard-cast cards are unaffected.
 *
 * [oncePerTurn] limits the grant to a single use per turn, tracked on the *granting permanent*
 * (`MayCastFromGraveyardUsedThisTurnComponent`, cleared each cleanup step) rather than on the
 * player — so a second copy of the granter brings a second use, and a use is only consumed when
 * no unlimited grant could have authorized the same cast. Pair with [duringYourTurnOnly] for
 * "once during each of your turns".
 *
 * [exileCastThisWay] is the third member of the cast-this-way rider family, but it applies to
 * the *instant and sorcery* half rather than the permanent half — see [CastThisWayExile]:
 *  - [CastThisWayExile.INSTEAD_OF_GRAVEYARD]: an instant or sorcery cast from the graveyard under
 *    this grant is exiled if it would go to the caster's graveyard (Bilbo, Thief in the
 *    Night — "If an instant or sorcery spell cast this way would be put into your graveyard, exile
 *    it instead"). Unlike the "exile it as it resolves" triggers (Lilah, Goliath Daydreamer), this
 *    is a true replacement on the *would be put into your graveyard* event, so it also catches a
 *    spell that is countered or fizzles — per Bilbo's Adventure ruling.
 *  - [CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD]: the spell is exiled if it would go to any
 *    graveyard, including another player's. Bösium Strip and The Great Work both use this
 *    replacement despite granting access to different graveyards.
 *  - [CastThisWayExile.ON_ANY_STACK_EXIT]: exiled instead of going *anywhere* else whenever it
 *    would leave the stack — bounced to hand or put into a library too. With
 *    `additionalCost = Costs.additional.DiscardCards(1)` this is a granted jump-start (CR 702.133a:
 *    "cast this card from your graveyard … by discarding a card as an additional cost" and "exile
 *    this card instead of putting it anywhere else any time it would leave the stack") — Niv-Mizzet,
 *    Supreme's "Each instant and sorcery card in your graveyard that's exactly two colors has
 *    jump-start".
 *
 * [fromAnyGraveyard] widens *which graveyards* the permission reaches: by default only the holder's
 * own graveyard, and with it every player's (The Great Work, chapter III — "Until end of turn, you
 * may cast instant and sorcery spells from any graveyard"). A card cast from another player's
 * graveyard is still owned by that player and would return to *its owner's* graveyard, so a
 * replacement naming only "your graveyard" does not apply. Narrow it to opponents' graveyards through
 * [filter]'s ownership predicate rather than with another flag.
 *
 * [additionalCost] is a non-mana cost owed *in addition to* the spell's other costs by a cast this
 * grant authorizes — the grant-side twin of `MayCastSelfFromZones.additionalCost`. It is how a
 * *continuous* retrace grant is spelled (CR 702.81a — "You may cast this card from your graveyard
 * by discarding a land card as an additional cost to cast it"): Six's "During your turn,
 * nonland permanent cards in your graveyard have retrace" = `MayCastFromGraveyard(NonlandPermanent,
 * duringYourTurnOnly = true, additionalCost = Costs.additional.DiscardCards(1, GameObjectFilter.Land))`.
 * It is owed only when this grant is the permission the cast goes through — a card also castable
 * from the graveyard some other way (escape, a Muldrotha-style permission, a free grant the player
 * picked) doesn't pay it.
 *
 * [playsLands] turns the grant's verb from *cast* into *play* (CR 305.9: a land is played, never
 * cast): land cards matching [filter] may also be played from the graveyard, as the turn's land
 * play, under the same timing and per-turn allowance. The allowance belongs to the granting
 * permanent, not to a kind of play, so with [oncePerTurn] a land played this way spends the same
 * use a cast would — Serra Paragon's "Once during each of your turns, you may play a land from your
 * graveyard or cast a permanent spell with mana value 3 or less from your graveyard" is one grant,
 * `MayCastFromGraveyard(Permanent.manaValueAtMost(3), duringYourTurnOnly = true, oncePerTurn = true,
 * playsLands = true)` (a land's mana value is 0, so the one filter covers both halves). It is an
 * explicit axis rather than "the filter admits lands" because a "cast" filter like `Creature` admits
 * Dryad Arbor, which no cast permission may ever play. Defaults to false; unlimited land plays
 * from the graveyard with no shared allowance are still [MayPlayLandsFromGraveyard].
 *
 * [grantedAbilityOnEntry] is the last member of the entry rider family: a permanent cast — or a land
 * played — from the graveyard under this grant gains that triggered ability for as long as it stays
 * on the battlefield, even after the granter leaves (Serra Paragon's "If you do, it gains 'When this
 * permanent is put into a graveyard from the battlefield, exile it and you gain 2 life.'"). A spell
 * that never resolves never gains it.
 *
 * @property filter The filter that spells must match (e.g., instant/sorcery, or any nonland card)
 * @property lifeCost The life cost to pay in addition to other costs (0 = free)
 * @property duringYourTurnOnly If true, only castable during your turn
 * @property entersWithCounter If set, a permanent cast this way enters with one such counter
 * @property addedSubtypeOnEntry If set, a permanent cast this way gains this subtype on entry
 * @property oncePerTurn If true, this grant authorizes at most one graveyard cast per turn
 * @property exileCastThisWay Which destinations are replaced by exile when an instant or sorcery
 *   leaves the stack, including when countered or fizzled
 * @property fromAnyGraveyard If true, the permission covers every player's graveyard, not just yours
 * @property additionalCost If set, a non-mana cost a cast under this grant owes on top of its other costs
 * @property playsLands If true, land cards matching [filter] may also be played from the graveyard
 * @property grantedAbilityOnEntry If set, a permanent cast or land played this way gains this ability
 * @property withAnyManaColor Mana may be spent as any color to cast a spell through this grant.
 */
@SerialName("MayCastFromGraveyard")
@Serializable
data class MayCastFromGraveyard(
    val filter: GameObjectFilter,
    val lifeCost: Int = 0,
    val duringYourTurnOnly: Boolean = false,
    val entersWithCounter: com.wingedsheep.sdk.core.CounterType? = null,
    val addedSubtypeOnEntry: String? = null,
    val oncePerTurn: Boolean = false,
    val exileCastThisWay: CastThisWayExile = CastThisWayExile.NONE,
    val fromAnyGraveyard: Boolean = false,
    /** Only the newest card, even if it does not match the spell filter. */
    val topOnly: Boolean = false,
    val additionalCost: AdditionalCost? = null,
    val playsLands: Boolean = false,
    val grantedAbilityOnEntry: TriggeredAbility? = null,
    val withAnyManaColor: Boolean = false,
    /** A permanent played under this permission is exiled if it would leave the battlefield. */
    val exileOnLeave: Boolean = false,
    /** Once each for land plays and casts, instead of a shared allowance. */
    val separateLandAllowance: Boolean = false,
    /** A permanent cast using this grant enters tapped. */
    val entersTapped: Boolean = false,
) : StaticAbility {
    /** True when this grant carries a cast-this-way entry rider (finality counter / added subtype / granted ability). */
    val hasEntryRider: Boolean
        get() = entersWithCounter != null || addedSubtypeOnEntry != null || grantedAbilityOnEntry != null || exileOnLeave || entersTapped

    override val description: String = buildString {
        when {
            oncePerTurn && duringYourTurnOnly -> append("Once during each of your turns, y")
            oncePerTurn -> append("Once each turn, y")
            duringYourTurnOnly -> append("During your turn, y")
            else -> append("Y")
        }
        if (playsLands) append("ou may play a land or cast a ${filter.description} spell from ")
        else append("ou may cast ${filter.description} spells from ")
        if (topOnly) append("the top of ")
        append(if (fromAnyGraveyard) "any graveyard" else "your graveyard")
        if (lifeCost > 0) append(" by paying $lifeCost life in addition to their other costs")
        if (additionalCost is AdditionalCost.PayLifeEqualToManaValueOfSpell) {
            append(". Pay life equal to the spell's mana value rather than paying its mana cost")
        } else if (additionalCost != null) {
            append(" by ${additionalCost.description.replaceFirstChar { it.lowercase() }} in addition to paying their other costs")
        }
        if (entersTapped) append(". Permanents cast this way enter tapped")
        if (withAnyManaColor) append(". You may spend mana as though it were mana of any color to cast those spells")
        if (entersWithCounter != null || addedSubtypeOnEntry != null) {
            append(". If you do, it enters")
            if (entersWithCounter != null) append(" with a ${entersWithCounter.printed} counter on it")
            if (entersWithCounter != null && addedSubtypeOnEntry != null) append(" and")
            if (addedSubtypeOnEntry != null) append(" is a $addedSubtypeOnEntry in addition to its other types")
        }
        if (grantedAbilityOnEntry != null) {
            append(". If you do, it gains \"${grantedAbilityOnEntry.description}\"")
        }
        when (exileCastThisWay) {
            CastThisWayExile.NONE -> {}
            CastThisWayExile.INSTEAD_OF_GRAVEYARD, CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD -> {
                append(". If an instant or sorcery spell cast this way would be put into ")
                append(if (exileCastThisWay == CastThisWayExile.INSTEAD_OF_ANY_GRAVEYARD) "a graveyard" else "your graveyard")
                append(", exile it instead")
            }
            CastThisWayExile.ON_ANY_STACK_EXIT ->
                append(". If a spell cast this way would leave the stack, exile it instead of putting it anywhere else")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCost = additionalCost?.applyTextReplacement(replacer)
        val newAddedSubtypeOnEntry = addedSubtypeOnEntry?.let(replacer::replaceCreatureType)
        val newGrantedAbilityOnEntry = grantedAbilityOnEntry?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newCost != additionalCost ||
            newAddedSubtypeOnEntry != addedSubtypeOnEntry || newGrantedAbilityOnEntry !== grantedAbilityOnEntry)
            copy(filter = newFilter, additionalCost = newCost, addedSubtypeOnEntry = newAddedSubtypeOnEntry,
                grantedAbilityOnEntry = newGrantedAbilityOnEntry) else this
    }
}

/**
 * Where an instant or sorcery cast through a [MayCastFromGraveyard] grant (or a card's own
 * [MayCastSelfFromZones] permission) goes instead of where it
 * would otherwise go as it leaves the stack.
 */
@Serializable
enum class CastThisWayExile {
    /** No rider — the spell goes wherever it normally would. */
    NONE,

    /** "If it would be put into your graveyard, exile it instead" — resolve, counter or fizzle (Bilbo). */
    INSTEAD_OF_GRAVEYARD,

    /**
     * "Exile it instead of putting it anywhere else any time it would leave the stack" — the
     * graveyard-cast clause of flashback (CR 702.34a), aftermath (CR 702.127a) and jump-start
     * (CR 702.133a), so a bounce to hand or a put-into-library is exiled too.
     */
    ON_ANY_STACK_EXIT,

    /** "If it would be put into a graveyard, exile it instead" (Bösium Strip, The Great Work). */
    INSTEAD_OF_ANY_GRAVEYARD
}

/**
 * The graveyard-casting keyword a [GraveyardCardsHaveCastKeyword] grants. Each variant carries only
 * the data its own keyword reads, so a field never means something for one keyword and nothing for
 * another.
 */
@Serializable
sealed interface GraveyardCastKeyword {
    val keyword: Keyword

    fun applyTextReplacement(replacer: TextReplacer): GraveyardCastKeyword = this

    /** Flashback (CR 702.34), read through `FlashbackGrants`; the spell is exiled as it leaves the stack. */
    @SerialName("Flashback")
    @Serializable
    data object Flashback : GraveyardCastKeyword {
        override val keyword: Keyword get() = Keyword.FLASHBACK
    }

    /** Mayhem (CR 702.187), read through `MayhemGrants` alongside its discarded-this-turn gate. */
    @SerialName("Mayhem")
    @Serializable
    data object Mayhem : GraveyardCastKeyword {
        override val keyword: Keyword get() = Keyword.MAYHEM
    }

    /**
     * Beam me up (TRK), read through `BeamMeUp.options`. [returnFilter] narrows which creature may be
     * returned to pay a cost *this grant* offers, matched with the granter as the source — Scotty's
     * "Scotty can't be beamed up to cast a spell this way" is `Creature.notSourceItself()`, which
     * still lets Scotty be returned for a printed beam me up.
     */
    @SerialName("BeamMeUp")
    @Serializable
    data class BeamMeUp(val returnFilter: GameObjectFilter = GameObjectFilter.Creature) : GraveyardCastKeyword {
        override val keyword: Keyword get() = Keyword.BEAM_ME_UP

        override fun applyTextReplacement(replacer: TextReplacer): GraveyardCastKeyword {
            val newFilter = returnFilter.applyTextReplacement(replacer)
            return if (newFilter !== returnFilter) copy(returnFilter = newFilter) else this
        }
    }
}

/**
 * "Each [filter] card in your graveyard has [keyword] [cost]." A whole-graveyard group grant of a
 * graveyard-casting keyword, not a single-card grant like
 * [com.wingedsheep.sdk.scripting.effects.GrantFlashbackEffect] (Archmage's Newt): while the granter
 * is on the battlefield, each matching card may be cast exactly as if it had the keyword printed.
 * A null [cost] means "equal to that card's mana cost".
 *
 * Gate the grant with `staticAbility { condition = … }` (Scotty's "during your main phase"); every
 * read site resolves the wrapper against the granter. [duringYourTurnOnly] is the shared shorthand
 * the escape and may-cast-from-graveyard grants also carry.
 *
 * - Lier, Disciple of the Drowned: `GraveyardCardsHaveCastKeyword(Flashback, InstantOrSorcery)`
 * - Iroh, Grand Lotus: `GraveyardCardsHaveCastKeyword(Flashback, …withSubtype(LESSON), cost = {1}, duringYourTurnOnly = true)`
 * - Green Goblin: `GraveyardCardsHaveCastKeyword(Mayhem, Nonland)`
 * - Scotty, Miracle Worker: `GraveyardCardsHaveCastKeyword(BeamMeUp(Creature.notSourceItself()), Any)`
 *
 * @property keyword Which keyword the matching cards have, with that keyword's own data.
 * @property filter Which graveyard cards gain it (matched against the card's characteristics).
 * @property cost The granted cost, or null for "equal to that card's mana cost".
 * @property duringYourTurnOnly If true, the grant is active only during the controller's turn.
 */
@SerialName("GraveyardCardsHaveCastKeyword")
@Serializable
data class GraveyardCardsHaveCastKeyword(
    val keyword: GraveyardCastKeyword,
    val filter: GameObjectFilter,
    val cost: ManaCost? = null,
    val duringYourTurnOnly: Boolean = false,
) : StaticAbility {
    override val description: String = buildString {
        if (duringYourTurnOnly) append("During your turn, e") else append("E")
        val cards = filter.description.let { if (it.endsWith("card")) it else "$it card" }
        append("ach $cards in your graveyard has ${keyword.keyword.displayName.lowercase()}")
        if (cost != null) append(" $cost")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newKeyword = keyword.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newKeyword !== keyword || newFilter !== filter) copy(keyword = newKeyword, filter = newFilter) else this
    }
}

/**
 * "Each [filter] card in your graveyard has escape." The Escape (CR 702.138) analogue of
 * [GraveyardCardsHaveCastKeyword] — a whole-graveyard group grant of [KeywordAbility.Escape], read
 * through `EscapeCasts.effectiveEscape` (enumerator, zone permission, cost totaller, additional-cost
 * collector) so a granted escape behaves exactly like a printed one: the escaped spell is not
 * exiled on resolution, and a permanent spell enters the battlefield as usual.
 *
 * Underworld Breach: "Each nonland card in your graveyard has escape. The escape cost is equal to
 * the card's mana cost plus exile three other cards from your graveyard" —
 * `GraveyardCardsHaveEscape(Nonland, additionalCost = Costs.additional.ExileOtherCards(3))`.
 *
 * A separate type rather than a keyword axis on [GraveyardCardsHaveCastKeyword]: escape carries a
 * non-mana half ([additionalCost]) and neither exiles on resolution (flashback does) nor is gated on
 * a discard this turn (mayhem is), so one shared type would fork its meaning on every engine read.
 *
 * @property filter Which graveyard cards gain escape (matched against the card's characteristics).
 * @property cost The granted escape mana cost, or null for "equal to the card's mana cost" — a card
 *   with no mana cost then has an unpayable escape cost and can't be cast this way.
 * @property additionalCost The non-mana half of the escape cost ("exile three other cards from your
 *   graveyard").
 * @property duringYourTurnOnly If true, the grant is active only during the controller's turn.
 */
@SerialName("GraveyardCardsHaveEscape")
@Serializable
data class GraveyardCardsHaveEscape(
    val filter: GameObjectFilter,
    val cost: ManaCost? = null,
    val additionalCost: AdditionalCost? = null,
    val duringYourTurnOnly: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        if (duringYourTurnOnly) append("During your turn, e") else append("E")
        append("ach ${filter.description} card in your graveyard has escape")
        if (cost != null) append(" $cost")
        if (cost == null && additionalCost != null) {
            append(". The escape cost is equal to the card's mana cost plus ${additionalCost.description.replaceFirstChar { it.lowercase() }}")
        } else if (additionalCost != null) {
            append(", ${additionalCost.description}")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newAdditionalCost = additionalCost?.applyTextReplacement(replacer)
        return if (newFilter !== filter || newAdditionalCost !== additionalCost)
            copy(filter = newFilter, additionalCost = newAdditionalCost) else this
    }
}

/**
 * "Each [filter] card in your hand without foretell has foretell. Its foretell cost is equal to its
 * mana cost reduced by {[costReduction]}." The hand analogue of [GraveyardCardsHaveEscape] — a
 * whole-hand group grant of [KeywordAbility.Foretell] (CR 702.143) to every card in the
 * controller's hand matching [filter], read through `ForetellGrants.effectiveForetellCost` by the
 * foretell enumerator and handler. Dream Devourer:
 * `GrantForetellToCardsInHand(GameObjectFilter.Nonland, costReduction = 2)`.
 *
 * A card with a printed foretell keeps its own ("without foretell"). The granted cost is the card's
 * mana cost with [costReduction] taken off its **generic** part only — {1}{G}{G} becomes {G}{G}
 * (Dream Devourer ruling) — fixed at the moment the card is foretold: the foretold card no longer
 * has the ability once it leaves the hand, but can still be cast later for that cost even if the
 * granting permanent is gone (Dream Devourer rulings).
 *
 * @property filter Which hand cards gain foretell (matched against the card's characteristics).
 * @property costReduction Generic mana taken off the card's mana cost to form its foretell cost.
 */
@SerialName("GrantForetellToCardsInHand")
@Serializable
data class GrantForetellToCardsInHand(
    val filter: GameObjectFilter,
    val costReduction: Int = 0,
) : StaticAbility {
    override val description: String = buildString {
        append("Each ${filter.description} card in your hand without foretell has foretell. ")
        append("Its foretell cost is equal to its mana cost")
        if (costReduction > 0) append(" reduced by {$costReduction}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * "Foretelling cards from your hand … can be done on any player's turn." (Cosmos Charger.) Lifts
 * the "during their turn" clause of the foretell special action (CR 116.2h, 702.143a) for the
 * source's controller: while they control this, they may foretell any time they have priority.
 * Only the timing — the cost half of Cosmos Charger's sentence is a
 * [ModifySpecialActionCost] on [SpecialActionKind.FORETELL].
 */
@SerialName("MayForetellOnAnyTurn")
@Serializable
data object MayForetellOnAnyTurn : StaticAbility {
    override val description: String = "Foretelling cards from your hand can be done on any player's turn"
}

/**
 * "Creature cards in your graveyard have sneak [cost]. You may cast creature spells from your
 * graveyard using their sneak abilities." (Ninja Teen level 3.)
 *
 * Read by `SneakCastEnumerator` (an additive graveyard loop) and the sneak branch of
 * `CastSpellHandler`: while the controller has this grant active, their graveyard creature cards
 * may be cast for [cost] (plus the normal sneak cost of returning an unblocked attacker you
 * control to hand) during the declare-blockers sneak window — just as if they had the printed
 * Sneak keyword, but cast-from-graveyard. A creature cast this way simply enters the battlefield
 * (no exile-on-resolution, unlike flashback).
 *
 * @property cost The granted sneak mana cost (Ninja Teen: {3}{B}).
 */
@SerialName("GraveyardCreaturesHaveSneak")
@Serializable
data class GraveyardCreaturesHaveSneak(
    val cost: com.wingedsheep.sdk.core.ManaCost
) : StaticAbility {
    override val description: String = "Creature cards in your graveyard have sneak ${cost}"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility = this
}

/**
 * A per-turn cap on how many spells a player can cast, scoped along the [affected] who-axis — a
 * [Player] reference read relative to the source's controller, the same axis
 * [PlayersCantCastSpells] and [RestrictCardsDrawnPerTurn] use:
 *
 *  - [Player.You] (default) — only the permanent's **controller** ("You can't cast more than one
 *    spell each turn." — Yawgmoth's Agenda).
 *  - [Player.Each] — **every player**, whoever controls the source ("Each player can't cast more
 *    than one spell each turn." — High Noon).
 *  - [Player.EachOpponent] — the controller's opponents.
 *  - [Player.EnchantedPlayer] — the player an Aura Curse enchants ("Enchanted player can't cast
 *    more than one spell each turn." — Curse of Exhaustion).
 *
 * Spells already cast earlier in the turn count, even if cast before this permanent entered
 * (per the Yawgmoth's Agenda ruling). The engine enforces this by comparing a player's
 * spells-cast-this-turn tally against [maxPerTurn] during cast-legality checks. Copies of
 * spells and activated/triggered abilities are not "cast" and do not count. When several such
 * permanents are in play, the most restrictive (smallest [maxPerTurn]) applies.
 *
 * A non-[GameObjectFilter.Any] [spellFilter] narrows the cap to the spells it matches ("Each
 * player can't cast more than one non-Phyrexian spell each turn." — Phyrexian Censor): only
 * matching spells cast this turn count toward the cap, and only a matching spell is blocked once
 * it's reached, so non-matching spells stay castable. The count is read off the turn's cast
 * records (characteristics as cast), so a spell counts by what it was, not what it later became.
 *
 * @property maxPerTurn The maximum number of spells a restricted player may cast each turn.
 * @property affected Which players are capped, relative to the source's controller.
 * @property spellFilter Which spells are capped and counted; [GameObjectFilter.Any] caps every spell.
 */
@SerialName("RestrictSpellsCastPerTurn")
@Serializable
data class RestrictSpellsCastPerTurn(
    val maxPerTurn: Int = 1,
    val affected: Player = Player.You,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any
) : StaticAbility {
    override val description: String
        get() {
            val spell = if (spellFilter == GameObjectFilter.Any) "spell" else "${spellFilter.description} spell"
            val plural = if (maxPerTurn == 1) "" else "s"
            val who = when (affected) {
                is Player.You -> "You"
                is Player.EachOpponent -> "Each opponent"
                is Player.Each -> "Each player"
                else -> affected.description.replaceFirstChar { it.uppercase() }
            }
            return "$who can't cast more than $maxPerTurn $spell$plural each turn"
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter === spellFilter) this else copy(spellFilter = newFilter)
    }
}

/**
 * Players can't cast a spell that shares a color with the spell most recently cast this turn.
 * Used by Mana Maze (Invasion).
 *
 * This is a global continuous restriction — it applies to every player, not just the source's
 * controller. The engine tracks the colors of the most recently cast spell on
 * [com.wingedsheep.engine.state.GameState.lastCastSpellColors] (cleared at the start of each turn)
 * and, while any permanent on the battlefield has this static ability, refuses to cast a spell
 * whose colors overlap that set. A colorless spell shares no color, so it is always castable and
 * casting one (an empty color set) lifts the restriction until the next colored spell is cast.
 */
@SerialName("CantCastSpellsSharingColorWithLastCast")
@Serializable
data object CantCastSpellsSharingColorWithLastCast : StaticAbility {
    override val description: String =
        "Players can't cast a spell that shares a color with the spell most recently cast this turn"
}

/**
 * Generic "may cast a spell without paying its mana cost" battlefield permission. The static is
 * read at cast-legality time on every permanent on the battlefield; when its gates are open it
 * surfaces a `CastWithoutPayingManaCost` [com.wingedsheep.engine.legalactions.LegalAction]
 * variant routing through `CastSpell.useWithoutPayingManaCost`.
 *
 * Per CR 118.9, "without paying its mana cost" is itself an alternative cost; mandatory
 * additional costs (kicker, blight, behold, etc.) still apply, and per CR 107.3b X is treated
 * as 0 for X-cost spells cast this way. Per CR 118.9a only one alternative cost can apply to
 * a given cast, so the variant is **mutually exclusive** with `useAlternativeCost`
 * (validated in `CastSpellHandler`).
 *
 * The variant is emitted **alongside** Jodah-style [GrantAlternativeCastingCost], flashback,
 * harmonize, warp, evoke, impending, and `selfAlternativeCost` variants so the player picks
 * one explicitly — CR 118.9a leaves the choice to the player, not handler priority.
 *
 * Composable gates:
 *  - [controllerOnly] — if true, only the source permanent's controller benefits ("you cast"
 *    wording). Default false = any player benefits ("each player casts" wording).
 *  - [firstSpellOfTurnOnly] — if true, the caster must be the active player and must have cast
 *    no spells yet this turn. Default false = no first-spell gate.
 *  - [spellFilter] — only spells whose card matches this filter may be cast for free
 *    (card predicates work in any zone). Default [GameObjectFilter.Any] = every spell.
 *    Dracogenesis is `MayCastWithoutPayingManaCost(controllerOnly = true,
 *    spellFilter = GameObjectFilter.Any.withSubtype("Dragon"))`.
 *
 * Composes for Weftwalking ({4}{U}{U}, EOE: "The first spell each player casts during each of
 * their turns may be cast without paying its mana cost.") via
 * `MayCastWithoutPayingManaCost(firstSpellOfTurnOnly = true)`. A future "you may cast the first
 * spell you cast each turn without paying its mana cost" composes via
 * `MayCastWithoutPayingManaCost(controllerOnly = true, firstSpellOfTurnOnly = true)`. An
 * always-on Omniscience-style static would set both gates false (though Omniscience itself is
 * modelled via `PlayWithoutPayingCostComponent` on the spell rather than this static).
 *
 * Modelled as a static ability on a permanent so the permission tracks the permanent's
 * presence on the battlefield — removing the source in response to the cast offer immediately
 * revokes it.
 */
@SerialName("MayCastWithoutPayingManaCost")
@Serializable
data class MayCastWithoutPayingManaCost(
    val controllerOnly: Boolean = false,
    val firstSpellOfTurnOnly: Boolean = false,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    /**
     * When true, the permission may be used at most once each turn ("Once each turn, you may pay
     * {0} rather than pay the mana cost …") — on any player's turn unless [duringYourTurnOnly] also
     * holds. Unlike [firstSpellOfTurnOnly] (which forces the free cast to be the turn's *first*
     * spell), the caster may cast other spells first and still use this free cast once.
     * Each source tracks its own use via
     * `com.wingedsheep.engine.state.components.battlefield.MayCastWithoutPayingCostUsedThisTurnComponent`,
     * cleared at end of turn. As Foretold: `MayCastWithoutPayingManaCost(controllerOnly = true,
     * oncePerTurn = true, spellFilter = GameObjectFilter.Any.manaValueAtMostDynamic(
     * DynamicAmounts.countersOnSelf(CounterType.TIME)))`.
     */
    val oncePerTurn: Boolean = false,
    /**
     * The zones a spell may be **cast from** to use this permission — the zone the spell left when
     * it was cast (CR 601.2a). Null = any zone. The free cast is offered on each listed zone's cast
     * path and withheld from the rest, including on the client-supplied validation path.
     *
     *  - Warped Space (Charred Foyer // Warped Space): "Once each turn, you may pay {0} rather than
     *    pay the mana cost for a spell you cast from exile" → `fromZones = setOf(Zone.EXILE)`.
     *  - Omnipresence / Omniscience: "… from your hand without paying …" → `fromZones = setOf(Zone.HAND)`.
     *  - One with the Multiverse: "Once during each of your turns, you may cast a spell from your
     *    hand or the top of your library without paying its mana cost" → `fromZones =
     *    setOf(Zone.HAND, Zone.LIBRARY)` with `oncePerTurn = true`. A library cast is only ever the
     *    top card, offered when another permission lets the player cast from there.
     *
     * The engine gates this on the cast's source zone through [allowsCastFrom].
     */
    val fromZones: Set<Zone>? = null,
    /**
     * When true, the permission applies only while the caster is the active player ("during each
     * of your turns"). Pairs with [oncePerTurn] for "Once during each of your turns, you may cast …
     * without paying its mana cost" — Zaffai and the Tempests, One with the Multiverse.
     * ([firstSpellOfTurnOnly] already implies it: "the first spell … during each of their turns".)
     */
    val duringYourTurnOnly: Boolean = false
) : StaticAbility {
    init {
        require(fromZones == null || fromZones.isNotEmpty()) { "fromZones must be null (any zone) or non-empty" }
    }

    /**
     * Whether a spell cast from [zone] may use this permission. A null [zone] is the coarse
     * "could any spell use a free cast?" probe, which is a hand-cast probe: a hand-including (or
     * unrestricted) source counts, an exile-only one doesn't.
     */
    fun allowsCastFrom(zone: Zone?): Boolean =
        fromZones == null || (zone ?: Zone.HAND) in fromZones

    override val description: String = buildString {
        val noun = if (spellFilter == GameObjectFilter.Any) "spells" else "${spellFilter.description} spells"
        val singular = if (spellFilter == GameObjectFilter.Any) "spell" else "${spellFilter.description} spell"
        val fromZone = fromZones?.let { zones ->
            val oracleOrder = listOf(Zone.HAND, Zone.LIBRARY, Zone.GRAVEYARD, Zone.EXILE)
            " from " + zones.sortedBy { oracleOrder.indexOf(it).takeIf { i -> i >= 0 } ?: Int.MAX_VALUE }.joinToString(" or ") {
                when (it) {
                    Zone.HAND -> "your hand"
                    Zone.LIBRARY -> "the top of your library"
                    Zone.GRAVEYARD -> "your graveyard"
                    Zone.EXILE -> "exile"
                    else -> it.name.lowercase()
                }
            }
        } ?: ""
        if (oncePerTurn) {
            append("Once during each of your turns, you may cast a $singular$fromZone without paying its mana cost")
        } else if (firstSpellOfTurnOnly) {
            if (controllerOnly) append("The first spell you cast each turn may be cast without paying its mana cost")
            else append("The first spell each player casts during each of their turns may be cast without paying its mana cost")
        } else {
            if (controllerOnly) append("You may cast $noun$fromZone without paying their mana costs")
            else append("Each player may cast $noun without paying their mana costs")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        return if (newFilter !== spellFilter) copy(spellFilter = newFilter) else this
    }
}

/**
 * A continuous prohibition on casting spells, scoped along three independent axes — each a
 * reused SDK primitive, so one type covers a whole family of "can't cast" cards:
 *
 *  - **who** — [affected], a [Player] reference interpreted *relative to this permanent's
 *    controller*: `EachOpponent` / `Opponent` (your opponents), `You` (the controller), `Each`
 *    (everyone), `EnchantedPlayer` (the player this Aura enchants), `DefendingPlayer` (the player
 *    this creature is attacking — nobody while it isn't attacking; Wardscale Dragon).
 *  - **which** — [spellFilter], matched against the card being cast (card predicates work in any
 *    zone). Defaults to every spell.
 *  - **when** — [condition], evaluated in the controller's context, so `IsYourTurn` reads as
 *    "during your turn" and `IsNotYourTurn` as "during an opponent's turn". `null` = always.
 *
 * Read at cast-legality time (never on the stack), so it composes with every casting path —
 * hand, graveyard flashback/harmonize, exile, top of library. Control is read from projected
 * state, so a control-changing effect flips who is restricted.
 *
 *  - Voice of Victory: `PlayersCantCastSpells(Player.EachOpponent, condition = IsYourTurn)`
 *    ("Your opponents can't cast spells during your turn.")
 *  - Grand Abolisher's cast clause: `PlayersCantCastSpells(Player.EachOpponent)` (every turn).
 *  - Void Winnower: `PlayersCantCastSpells(Player.EachOpponent, spellFilter =
 *    GameObjectFilter(cardPredicates = listOf(CardPredicate.ManaValueIsEven)))`.
 *
 * [conditionFromCaster] moves the **when** axis to the *caster's* point of view, for restrictions
 * whose timing is relative to each restricted player rather than to this permanent's controller:
 *
 *  - Dosan the Falling Leaf: `PlayersCantCastSpells(Player.Each, condition = IsNotYourTurn,
 *    conditionFromCaster = true)` ("Players can cast spells only during their own turns.") — a
 *    controller-relative pair of statics can say this only with exactly two players.
 *  - Teferi, Time Raveler: `PlayersCantCastSpells(Player.EachOpponent, condition =
 *    Not(CouldCastSorcery), conditionFromCaster = true)` ("Each opponent can cast spells only any
 *    time they could cast a sorcery.") — CR 307.5, read from each caster's seat.
 *
 * @property affected Who is forbidden, relative to the source's controller.
 * @property spellFilter Which spells are forbidden (matched against the card being cast).
 * @property condition Optional timing/state gate, evaluated in the controller's context; null = always.
 *   [Player.Candidate] in it is the player casting: "each opponent who attacked you this turn can't
 *   cast spells" is `PlayerAttackedPlayer(attacker = Player.Candidate)` (Sandswirl Wanderglyph).
 * @property conditionFromCaster When true, [condition] is evaluated in the *casting player's*
 *   context instead, so `IsYourTurn` reads "during their own turn".
 * @property fromZones The **where** axis — the zones a forbidden spell is cast *from*, read off
 *   the card before it moves to the stack; `null` = any zone. Soulless Jailer:
 *   `PlayersCantCastSpells(Player.Each, GameObjectFilter.Noncreature,
 *   fromZones = setOf(Zone.GRAVEYARD, Zone.EXILE))`. Drannith Magistrate: `fromZones = PlayersCantCastSpells.OUTSIDE_HAND`
 *   ("can't cast spells from anywhere other than their hands").
 *
 * Read on every cast, including casts an effect makes while resolving (cascade, discover, "cast it
 * without paying its mana cost"): a forbidden one never initiates and the effect takes its
 * "if you don't cast it" branch.
 */
/**
 * Players matching [affected] can't play lands (CR 305.1) — Worms of the Earth's "players can't
 * play lands", with [Player.Each] the printed form.
 *
 * The land-play sibling of [PlayersCantCastSpells], and deliberately separate from it: playing a
 * land is a special action, not casting a spell, so a card that stops one says nothing about the
 * other. Enforced both in `PlayLandHandler` (rejecting the action) and in `EnumerationContext`
 * (never advertising it), because a legal-action list that offers a land drop the handler will
 * refuse is worse than either alone.
 *
 * Scoped along the same axes as [PlayersCantCastSpells]:
 *
 *  - **who** — [affected], relative to this permanent's controller.
 *  - **which** — [landFilter], matched against the land card being played (card predicates work
 *    in any zone, so it reads the same from hand, graveyard or exile). Defaults to every land;
 *    City in a Bottle narrows it to `originallyPrintedInSet("ARN")`.
 *  - **when** — [condition], evaluated in the controller's context; `null` = always.
 *    [conditionFromCaster] moves it to the seat of the player trying to play the land, as on
 *    [PlayersCantCastSpells], for a lock whose gate is relative to each restricted player: Ward of
 *    Bones's "Each opponent who controls more lands than you can't play lands" =
 *    `PlayersCantPlayLands(Player.EachOpponent, condition = CompareAmounts(battlefield(You, Land).count(),
 *    GT, battlefield(ControllerOfSource, Land).count()), conditionFromCaster = true)` — "you" is the
 *    would-be player, `Player.ControllerOfSource` is Ward's controller, and each opponent is
 *    tested on their own count.
 *
 * A filtered lock (`landFilter != Any`) never suppresses the land drop wholesale — it is applied
 * per candidate card during enumeration, so the unaffected lands in a hand stay playable.
 *
 * This stops the *play*. A land put onto the battlefield by an effect is a different event and
 * needs [CantEnterTheBattlefield]; Worms of the Earth prints both lines for exactly that
 * reason.
 */
/**
 * Cards matching [filter] can't enter the battlefield from [fromZones] — an entry prohibition
 * (CR 101.2: the "can't" wins over whatever effect directs the move).
 *
 *  - Worms of the Earth: `CantEnterTheBattlefield(GameObjectFilter.Land)` ("Lands can't enter the
 *    battlefield"), from anywhere.
 *  - Soulless Jailer: `CantEnterTheBattlefield(GameObjectFilter.Permanent, fromZones =
 *    setOf(Zone.GRAVEYARD))` ("Permanent cards in graveyards can't enter the battlefield").
 *  - Grafdigger's Cage: `CantEnterTheBattlefield(GameObjectFilter.Creature, fromZones =
 *    setOf(Zone.GRAVEYARD, Zone.LIBRARY))`.
 *
 * Separate from [PlayersCantPlayLands] because it catches a different event: that one stops the
 * *special action* of playing a land, this one stops a card arriving by an effect (a search, a
 * reanimation, a blink). Worms of the Earth prints both lines precisely because neither subsumes
 * the other.
 *
 * Enforced at the single zone-transition chokepoint, so every effect-driven entry honours it: the
 * card simply does not enter and stays where it was (as an instant would, CR 304.4). A spell
 * resolving from the stack enters from the stack, so a zone-scoped lock never stops a permanent
 * spell cast from a graveyard.
 *
 * @property filter Which cards are locked out, matched in the zone they are leaving.
 * @property fromZones The zones the lock watches; `null` = every zone.
 */
@SerialName("CantEnterTheBattlefield")
@Serializable
data class CantEnterTheBattlefield(
    val filter: GameObjectFilter = GameObjectFilter.Any,
    val fromZones: Set<Zone>? = null
) : StaticAbility {
    override val description: String = buildString {
        if (fromZones == null) {
            append(if (filter == GameObjectFilter.Any) "Cards" else "${filter.description.replaceFirstChar { it.uppercase() }}s")
        } else {
            val noun = if (filter == GameObjectFilter.Any) "Cards" else "${filter.description.replaceFirstChar { it.uppercase() }} cards"
            append("$noun in ${zonePhrase(fromZones, "and")}")
        }
        append(" can't enter the battlefield")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * "Permanents can't phase in" — a phase-in prohibition (CR 702.26c: phasing in is the status change
 * back to "phased in"; CR 101.2: the "can't" wins over the rule or effect that would phase it in).
 *
 *  - The City on the Edge of Forever's Human token: `CantPhaseIn`.
 *
 * The lock is owned by whichever permanent prints it, so every phase-in path asks it: the untap
 * step's turn-based phase-in (CR 702.26a) skips every phased-out permanent while it holds, and each
 * tries again at its controller's next untap step; a "phases out until [source] leaves" link
 * (Oubliette) whose source leaves while the lock holds simply ends, and the permanent phases in at
 * a later untap step like any other once the lock is gone. It never stops phasing *out*.
 *
 * Deliberately unfiltered: a filter would have to judge an Aura or Equipment that phased out
 * indirectly by its host (CR 702.26g), and no printed card asks for one yet.
 *
 * Neither neighbour takes the axis: [CantEnterTheBattlefield] is the same printer-owned lock for a
 * zone change (phasing isn't one, CR 702.26d), and `PhaseOutEffect.cantPhaseIn` is a lock the
 * phasing *effect* stamps on the one permanent it phases out, not a standing static.
 */
@SerialName("CantPhaseIn")
@Serializable
data object CantPhaseIn : StaticAbility {
    override val description: String = "Permanents can't phase in"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility = this
}

/** "graveyards", "graveyards or exile", "graveyards and libraries"-style rendering of a zone set. */
internal fun zonePhrase(zones: Set<Zone>, conjunction: String = "or"): String =
    zones.sortedBy { it.ordinal }.map {
        when (it) {
            Zone.GRAVEYARD -> "graveyards"
            Zone.LIBRARY -> "libraries"
            Zone.HAND -> "hands"
            Zone.EXILE -> "exile"
            else -> it.name.lowercase()
        }
    }.joinToString(" $conjunction ")

@SerialName("PlayersCantPlayLands")
@Serializable
data class PlayersCantPlayLands(
    val affected: Player = Player.Each,
    val condition: Condition? = null,
    val landFilter: GameObjectFilter = GameObjectFilter.Any,
    /** When true, [condition] is evaluated in the context of the player playing the land, not the controller's. */
    val conditionFromCaster: Boolean = false,
    /** An affected player may sacrifice a permanent to ignore this source's play restrictions for the turn. */
    val maySacrificeToIgnore: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        val lands = if (landFilter == GameObjectFilter.Any) "lands" else "${landFilter.description} lands"
        when (affected) {
            is Player.You -> append("You can't play $lands")
            is Player.EachOpponent -> append("Your opponents can't play $lands")
            is Player.Each -> append("Players can't play $lands")
            else -> append("${affected.description.replaceFirstChar { it.uppercase() }} can't play $lands")
        }
        condition?.let { append(" ${it.description}") }
        if (maySacrificeToIgnore) append(". An affected player may sacrifice a permanent to ignore this effect until end of turn")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = landFilter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newFilter === landFilter && newCondition === condition) this
        else copy(landFilter = newFilter, condition = newCondition)
    }
}

/**
 * Which library searches a [PlayersCantSearchLibraries] forbids its affected players to make.
 */
@Serializable
enum class LibrarySearchProhibition {
    /** Every search of every library — "Your opponents can't search libraries." (Stranglehold). */
    ANY_LIBRARY,

    /**
     * Only a search of the player's *own* library that a spell or ability *they* control causes —
     * "Spells and abilities your opponents control can't cause their controller to search their
     * library." (Ashiok, Dream Render). Their spells may still make them search another player's
     * library, and another player's spells may still make them search their own.
     */
    OWN_LIBRARY_BY_OWN_EFFECTS,
}

/**
 * A continuous prohibition on searching libraries (CR 701.23) for the [affected] players, relative
 * to the source's controller, scoped by [scope].
 *
 *  - Stranglehold: `PlayersCantSearchLibraries(Player.EachOpponent)`.
 *  - Ashiok, Dream Render: `PlayersCantSearchLibraries(Player.EachOpponent,
 *    LibrarySearchProhibition.OWN_LIBRARY_BY_OWN_EFFECTS)`.
 *
 * A forbidden search finds nothing in that library and is no search at all, so "whenever a player
 * searches their library" doesn't trigger. The rest of the instruction still happens: a mandatory
 * "search …, then shuffle" still shuffles, while a "you may search …" can't be chosen, so nothing
 * happens — not even its shuffle (Ashiok's rulings). Searching the graveyard or hand half of a
 * "search your graveyard and/or library" is untouched, and looking at or revealing the top of a
 * library is not a search.
 *
 * The static twin of the one-shot `CantSearchLibrariesEffect` (Shadow of Doubt, "Players can't
 * search libraries this turn"), which stamps the player for a duration and can't follow its
 * source off the battlefield. Not a [LimitLibrarySearch]: that replacement still lets the search
 * happen, over the top N cards, and still counts as a search.
 *
 * [ignoreCost], when set, is the opt-out CR 116.2d describes — "Any player may pay {2} for that
 * player to ignore this effect until end of turn." (Leonin Arbiter). Paying it is a special action
 * each affected player may take any time they have priority (no stack, no response); it frees only
 * the payer, and only from this permanent's prohibition, for the rest of the turn. With two such
 * permanents a player pays for each. A permanent that leaves and returns is a new object whose
 * prohibition binds again.
 */
@SerialName("PlayersCantSearchLibraries")
@Serializable
data class PlayersCantSearchLibraries(
    val affected: Player = Player.Each,
    val scope: LibrarySearchProhibition = LibrarySearchProhibition.ANY_LIBRARY,
    val ignoreCost: ManaCost? = null,
) : StaticAbility {
    override val description: String = baseDescription() +
        (ignoreCost?.let { ". Any player may pay $it for that player to ignore this effect until end of turn" } ?: "")

    private fun baseDescription(): String = when (scope) {
        LibrarySearchProhibition.ANY_LIBRARY -> when (affected) {
            is Player.You -> "You can't search libraries"
            is Player.EachOpponent -> "Your opponents can't search libraries"
            is Player.Each -> "Players can't search libraries"
            else -> "${affected.description.replaceFirstChar { it.uppercase() }} can't search libraries"
        }
        LibrarySearchProhibition.OWN_LIBRARY_BY_OWN_EFFECTS -> when (affected) {
            is Player.You -> "Spells and abilities you control can't cause you to search your library"
            is Player.EachOpponent ->
                "Spells and abilities your opponents control can't cause their controller to search their library"
            is Player.Each ->
                "Spells and abilities can't cause their controller to search their library"
            else -> "Spells and abilities ${affected.description} controls can't cause them to search their library"
        }
    }
}

/**
 * The source's controller takes over its opponents' searches of their own libraries and gets the
 * cards found — Opposition Agent: "You control your opponents while they're searching their
 * libraries. While an opponent is searching their library, they exile each card they find. You may
 * play those cards for as long as they remain exiled, and you may spend mana as though it were mana
 * of any color to cast them."
 *
 * Applies to a search (CR 701.23) an opponent of the source's controller makes of their *own*
 * library — whichever player's spell or ability tells them to. While they search, the source's
 * controller makes the search's pick, from the same eligible cards the searcher would have had
 * (so never a card the instruction doesn't ask for). Every card found — in the library or, for "search your graveyard, hand and/or library",
 * in any of those zones — is exiled instead of going where the instruction says, and the source's
 * controller may play it for as long as it stays exiled, spending mana as though it were mana of
 * any color. The rest of the instruction (the shuffle, other effects) still happens, and can't see
 * the exiled cards.
 *
 * If several apply, the one whose source entered the battlefield most recently decides (ruling).
 * Ignored while the source has lost its abilities.
 *
 * Neighbours: [PlayersCantSearchLibraries] forbids a search outright rather than taking it over;
 * `ControlPlayerDuringResolutionEffect` hands over every choice of a whole resolution, not just a
 * search's, and moves no card.
 */
@SerialName("ControlOpponentsLibrarySearches")
@Serializable
data object ControlOpponentsLibrarySearches : StaticAbility {
    override val description: String =
        "You control your opponents while they're searching their libraries. While an opponent is " +
            "searching their library, they exile each card they find. You may play those cards for as " +
            "long as they remain exiled, and you may spend mana as though it were mana of any color to cast them"
}

/**
 * A per-turn cap on how many cards a player can draw (CR 121.2b): "Each opponent can't draw more
 * than one card each turn." (Narset, Parter of Veils; Leovold, Emissary of Trest), "Each player
 * can't draw more than one card each turn." (Spirit of the Labyrinth). `maxPerTurn = 0` is the
 * outright lock "Players can't draw cards." (Maralen of the Mornsong, Omen Machine).
 *
 *  - **who** — [affected], relative to this permanent's controller, as on [PlayersCantPlayLands].
 *  - **how many** — [maxPerTurn], compared against the player's cards-drawn-this-turn tally, so
 *    cards drawn earlier in the turn count even if drawn before this permanent entered. When
 *    several caps apply, the smallest wins.
 *
 * It applies to individual draws: an instruction to draw several is partially carried out and the
 * rest are simply not drawn. A disallowed draw is not an event, so it can't be replaced (no dredge,
 * no Underrealm Lich) and an empty library doesn't make it a failed draw; a draw that *was* replaced
 * never happened, so it doesn't use up the allowance. "Draw up to N" offers at most the remaining
 * allowance. Enforced at the single draw loop shared by the draw step and every spell or ability.
 *
 * Separate from [RestrictSpellsCastPerTurn] because it caps a different event — a draw, not a
 * cast — read at the draw loop rather than at cast legality; and from [PlayersCantCastSpells] /
 * [PlayersCantPlayLands], which forbid an action outright rather than count it per turn.
 *
 * @property affected Which players are capped, relative to the source's controller.
 * @property maxPerTurn The most cards an affected player may draw each turn.
 */
@SerialName("RestrictCardsDrawnPerTurn")
@Serializable
data class RestrictCardsDrawnPerTurn(
    val affected: Player = Player.EachOpponent,
    val maxPerTurn: Int = 1
) : StaticAbility {
    override val description: String = buildString {
        val who = when (affected) {
            is Player.You -> "You"
            is Player.EachOpponent -> "Each opponent"
            is Player.Each -> "Each player"
            else -> affected.description.replaceFirstChar { it.uppercase() }
        }
        if (maxPerTurn == 0) {
            append(if (affected is Player.Each) "Players can't draw cards" else "$who can't draw cards")
        } else {
            val cards = if (maxPerTurn == 1) "one card" else "$maxPerTurn cards"
            append("$who can't draw more than $cards each turn")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility = this
}

/**
 * A per-turn cap on how many times a player can venture into the dungeon (CR 701.49): "Each
 * opponent can't venture into the dungeon more than once each turn." (Keen-Eared Sentry).
 *
 *  - **who** — [affected], relative to this permanent's controller, as on [RestrictCardsDrawnPerTurn].
 *  - **how many** — [maxPerTurn], compared against the player's ventures-this-turn tally, so a
 *    venture made earlier in the turn counts even if it happened before this permanent entered.
 *    When several caps apply, the smallest wins.
 *
 * Every venture counts — "venture into the dungeon", "venture into Undercity" (CR 701.49d), and the
 * ventures the initiative makes (CR 726.2) — and a venture the cap forbids simply doesn't happen:
 * the marker doesn't move, no dungeon is completed or entered, no room ability triggers. Enforced
 * where every venture resolves.
 *
 * Separate from [RestrictCardsDrawnPerTurn] and [RestrictSpellsCastPerTurn] because it caps a
 * different event — a venture, not a draw or a cast — counted off its own tally and read where a
 * venture resolves rather than in the draw loop or at cast legality.
 *
 * @property affected Which players are capped, relative to the source's controller.
 * @property maxPerTurn The most times an affected player may venture each turn.
 */
@SerialName("RestrictVenturesPerTurn")
@Serializable
data class RestrictVenturesPerTurn(
    val affected: Player = Player.EachOpponent,
    val maxPerTurn: Int = 1
) : StaticAbility {
    override val description: String = buildString {
        append(
            when (affected) {
                is Player.You -> "You"
                is Player.EachOpponent -> "Each opponent"
                is Player.Each -> "Each player"
                else -> affected.description.replaceFirstChar { it.uppercase() }
            }
        )
        if (maxPerTurn == 0) {
            append(" can't venture into the dungeon")
        } else {
            val times = when (maxPerTurn) { 1 -> "once"; 2 -> "twice"; else -> "$maxPerTurn times" }
            append(" can't venture into the dungeon more than $times each turn")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility = this
}

/**
 * "As you cascade, you may put a land card from among the exiled cards onto the battlefield
 * tapped." (Averna, the Chaos Bloom) — a rider on every cascade (CR 702.85b) its controller
 * resolves, read where cascade resolves.
 *
 * After the last card is exiled and before the cast offer, the cascading player may put one card
 * matching [filter] from among the cards that cascade exiled onto the battlefield under their
 * control ([tapped] when the text says so). It happens whether or not a card to cast was found,
 * and whether or not that card is then cast; the chosen card is no longer one of the exiled cards
 * put on the bottom. It is not playing a land, so it ignores land plays and timing. Each instance
 * the player controls is its own choice of one card.
 *
 * Its own type because nothing else changes how a keyword action resolves from a permanent:
 * [PlayLandsAndCastFilteredFromTopOfLibrary] grants a play permission over a hidden zone, and
 * [com.wingedsheep.sdk.scripting.effects.CascadeEffect] is the action itself, not a standing rider
 * on it.
 *
 * @property filter Which exiled cards may be put onto the battlefield.
 * @property tapped Whether the chosen card enters tapped.
 */
@SerialName("CascadeMayPutOntoBattlefield")
@Serializable
data class CascadeMayPutOntoBattlefield(
    val filter: GameObjectFilter = GameObjectFilter.Land,
    val tapped: Boolean = true
) : StaticAbility {
    override val description: String = buildString {
        append("As you cascade, you may put a ")
        append(filter.description)
        append(" card from among the exiled cards onto the battlefield")
        if (tapped) append(" tapped")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

@SerialName("PlayersCantCastSpells")
@Serializable
data class PlayersCantCastSpells(
    val affected: Player = Player.EachOpponent,
    val spellFilter: GameObjectFilter = GameObjectFilter.Any,
    val condition: Condition? = null,
    val conditionFromCaster: Boolean = false,
    val fromZones: Set<Zone>? = null
) : StaticAbility {
    override val description: String = buildString {
        val who = when (affected) {
            is Player.You -> "You"
            is Player.EachOpponent -> "Your opponents"
            is Player.Each -> "Players"
            else -> affected.description.replaceFirstChar { it.uppercase() }
        }
        val spells = (if (spellFilter == GameObjectFilter.Any) "spells" else "${spellFilter.description} spells") +
            when (fromZones) {
                null -> ""
                OUTSIDE_HAND -> if (affected is Player.You) " from anywhere other than your hand"
                    else " from anywhere other than their hands"
                else -> " from ${zonePhrase(fromZones)}"
            }
        if (conditionFromCaster && condition is IsNotYourTurn) {
            append("$who can cast $spells only during their own turns")
            return@buildString
        }
        if (conditionFromCaster && condition == NotCondition(CouldCastSorcery)) {
            append("$who can cast $spells only any time they could cast a sorcery")
            return@buildString
        }
        append("$who can't cast $spells")
        when (condition) {
            is IsYourTurn -> append(if (conditionFromCaster) " during their own turns" else " during your turn")
            is IsNotYourTurn -> append(" during your opponents' turns")
            null -> {}
            else -> append(" ${condition.description}")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = spellFilter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newFilter === spellFilter && newCondition === condition) this
        else copy(spellFilter = newFilter, condition = newCondition)
    }

    companion object {
        /** [fromZones] for "from anywhere other than their hands" (Drannith Magistrate): every zone but the hand. */
        val OUTSIDE_HAND: Set<Zone> = Zone.entries.toSet() - Zone.HAND
    }
}

/**
 * A continuous prohibition on activating activated abilities, scoped along the same three
 * independent axes as [PlayersCantCastSpells] — each a reused SDK primitive, so one type covers a
 * whole family of "can't activate" cards:
 *
 *  - **who** — [affected], a [Player] reference interpreted *relative to this permanent's
 *    controller*: `EachOpponent` / `Opponent` (your opponents), `You` (the controller), `Each`
 *    (everyone). The activating player is the controller of the permanent whose ability is being
 *    activated, so this gates by who controls the source permanent.
 *  - **which** — [permanentFilter], matched (in projected state) against the **permanent whose
 *    ability is being activated**, not the ability itself. Defaults to every permanent.
 *  - **when** — [condition], evaluated in the source's controller's context, so `IsYourTurn` reads
 *    as "during your turn". `null` = always.
 *
 * Read at ability-activation-legality time on every battlefield permanent (mirrors how
 * [PlayersCantCastSpells] is read at cast-legality time), so it composes with mana and non-mana
 * activated abilities alike. Like [PreventActivatedAbilities] this blocks the source's activated
 * abilities; unlike it, it additionally scopes by *who* is activating and *when*, which the
 * who/when-blind [PreventActivatedAbilities] (Cursed Totem) can't express.
 *
 *  - Grand Abolisher's activate clause: `PlayersCantActivateAbilities(Player.EachOpponent,
 *    permanentFilter = artifact-or-creature-or-enchantment, condition = IsYourTurn)`
 *    ("During your turn, your opponents can't activate abilities of artifacts, creatures, or
 *    enchantments.")
 *
 * Two further axes:
 *  - [abilities] — *which kinds* of activated ability on a matching source are forbidden, an
 *    [ActivatedAbilityScope]: every one (the default), all but mana abilities, only loyalty
 *    abilities, or all but mana and loyalty abilities.
 *  - [anyZone] extends the prohibition past the battlefield to abilities of cards in any zone —
 *    graveyard and hand abilities, cycling, and the crew/saddle actions — for the unqualified
 *    "players can't activate abilities" wording. Off, it speaks of permanents only.
 *
 *  - Yuriko, Blade of the Mighty's activate clause: `PlayersCantActivateAbilities(Player.Each,
 *    condition = IsInPhase(COMBAT, yoursOnly = false), abilities = NON_MANA, anyZone = true)`
 *    ("During combat, players can't … activate abilities that aren't mana abilities.")
 *  - The Immortal Sun: `PlayersCantActivateAbilities(Player.Each,
 *    permanentFilter = GameObjectFilter.Planeswalker, abilities = LOYALTY)`
 *    ("Players can't activate planeswalkers' loyalty abilities.")
 *  - Overwhelming Splendor: `PlayersCantActivateAbilities(Player.EnchantedPlayer,
 *    abilities = NON_MANA_NON_LOYALTY, anyZone = true)` ("Enchanted player can't activate
 *    abilities that aren't mana abilities or loyalty abilities.")
 *
 * [Player.EnchantedPlayer] resolves to the player this Aura is attached to, and
 * [Player.DefendingPlayer] to the player this creature is attacking (nobody while it isn't).
 *
 * @property affected Who is forbidden, relative to the source's controller.
 * @property permanentFilter Which permanents' abilities are forbidden (matched against the source).
 * @property condition Optional timing/state gate, evaluated in the controller's context unless
 *   [conditionFromActivator] is set; null = always.
 * @property abilities Which kinds of activated ability are forbidden.
 * @property anyZone When true, abilities of cards outside the battlefield are forbidden too.
 */
@SerialName("PlayersCantActivateAbilities")
@Serializable
data class PlayersCantActivateAbilities(
    val affected: Player = Player.EachOpponent,
    val permanentFilter: GameObjectFilter = GameObjectFilter.Any,
    val condition: Condition? = null,
    val abilities: ActivatedAbilityScope = ActivatedAbilityScope.ALL,
    val anyZone: Boolean = false,
    /** Evaluate the condition from the activating player's seat, as on City of Solitude. */
    val conditionFromActivator: Boolean = false
) : StaticAbility {
    override val description: String = buildString {
        if (!conditionFromActivator) when (condition) {
            is IsYourTurn -> append("During your turn, ")
            is IsNotYourTurn -> append("During your opponents' turns, ")
            else -> {}
        }
        when (affected) {
            is Player.You -> append("you can't activate ")
            is Player.EachOpponent -> append("your opponents can't activate ")
            else -> append("${affected.description} can't activate ")
        }
        append(
            when {
                permanentFilter == GameObjectFilter.Any -> abilities.phrase
                abilities == ActivatedAbilityScope.ALL -> "abilities of ${permanentFilter.description}"
                else -> "${abilities.phrase} of ${permanentFilter.description}"
            }
        )
        when (condition) {
            is IsYourTurn -> if (conditionFromActivator) append(" during their own turns")
            is IsNotYourTurn -> if (conditionFromActivator) append(" except during their own turns")
            null -> {}
            else -> append(" ${condition.description}")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = permanentFilter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newFilter === permanentFilter && newCondition === condition) this
        else copy(permanentFilter = newFilter, condition = newCondition)
    }
}

/**
 * Which kinds of activated ability an activation prohibition covers ([PlayersCantActivateAbilities],
 * [PreventActivatedAbilities]), by the two
 * ability kinds printed exemptions name: mana abilities (CR 605) and loyalty abilities (CR 606).
 * Each value is a printed wording, carried in [phrase].
 */
@Serializable
enum class ActivatedAbilityScope(val phrase: String) {
    /** "can't activate abilities" — every activated ability. */
    ALL("activated abilities"),
    /** "abilities that aren't mana abilities" (Yuriko, Blade of the Mighty). */
    NON_MANA("abilities that aren't mana abilities"),
    /** "loyalty abilities" (The Immortal Sun). */
    LOYALTY("loyalty abilities"),
    /** "abilities that aren't mana abilities or loyalty abilities" (Overwhelming Splendor). */
    NON_MANA_NON_LOYALTY("abilities that aren't mana abilities or loyalty abilities");

    /** True when an ability of the given kind is forbidden by this scope. */
    fun covers(isManaAbility: Boolean, isLoyaltyAbility: Boolean): Boolean = when (this) {
        ALL -> true
        NON_MANA -> !isManaAbility
        LOYALTY -> isLoyaltyAbility
        NON_MANA_NON_LOYALTY -> !isManaAbility && !isLoyaltyAbility
    }
}

/**
 * Which family of keyword-prefixed activation-limited abilities an [ExtraOnceOnlyActivations]
 * permission reaches.
 *
 * Exhaust and power-up install the same [com.wingedsheep.sdk.scripting.ActivationRestriction.Once]
 * on the ability they prefix; boast installs a
 * [com.wingedsheep.sdk.scripting.ActivationRestriction.OncePerTurn]. So the permission has to say
 * *which* keyword it lifts — a card that raises the power-up limit must not also raise an exhaust
 * limit, and none of them ever touches a plain `Once`/`OncePerTurn` an ordinary ability printed for
 * itself.
 */
@Serializable
enum class OnceOnlyAbilityKind {
    /** Exhaust, CR 702.177. */
    EXHAUST,

    /** Power-up, CR 702.193. */
    POWER_UP,

    /**
     * Boast, CR 702.142 — its limit is *once each turn*, so the raise applies to the per-turn count
     * and resets with it (Birgi, God of Storytelling).
     */
    BOAST;

    /** How the keyword reads inside a rules sentence. */
    val displayName: String get() = when (this) {
        EXHAUST -> "exhaust"
        POWER_UP -> "power-up"
        BOAST -> "boast"
    }

    /** The indefinite article before [displayName] — "an exhaust ability", "a boast ability". */
    val article: String get() = if (this == EXHAUST) "an" else "a"
}

/**
 * The controller may activate [kind] abilities more times than the keyword's "Activate this ability
 * only once" allows — i.e. the [com.wingedsheep.sdk.scripting.ActivationRestriction.Once] memory
 * that `isExhaust`/`isPowerUp` installs is raised by [extraActivations], or waived outright when
 * that is `null`.
 *
 * Read at ability-activation-legality time on every battlefield permanent, scoped to the activating
 * player being this permanent's controller (you can only activate abilities of permanents you
 * control, so there is no separate "who" axis), and gated by [condition], evaluated in the
 * controller's context — `null` = always.
 *
 * It is the permission counterpart of [PlayersCantActivateAbilities] but not its exact mirror:
 * that type carries a `permanentFilter`, while this one hardcodes "every [kind] ability of
 * permanents you control". Both printed cards want that scope, so the axis is deliberately absent;
 * a future "each power-up ability of *creatures* you control" would have to add it.
 *
 * Two shapes exist in print, and the [extraActivations] axis is exactly what separates them:
 *  - **Waive** — Elvish Refueler: "During your turn, as long as you haven't activated an exhaust
 *    ability this turn, you may activate exhaust abilities as though they haven't been activated."
 *    = `ExtraOnceOnlyActivations(EXHAUST, extraActivations = null, condition = IsYourTurn AND
 *    YouHaventActivatedAnExhaustAbilityThisTurn)`. The condition makes the waiver evaporate the
 *    moment the turn's first exhaust ability is activated, which is what bounds it.
 *  - **Raise by N** — Wonder Man, Hollywood Hero: "Each power-up ability of permanents you control
 *    can be activated an additional time." = `ExtraOnceOnlyActivations(POWER_UP,
 *    extraActivations = 1)`. Two copies grant two extra activations: the allowance is summed across
 *    every permanent whose condition currently holds, and compared against how many times *that*
 *    ability of *that* object has been activated.
 *  - **Boast twice** — Birgi, God of Storytelling: "Creatures you control can boast twice during
 *    each of your turns rather than once." = `ExtraOnceOnlyActivations(BOAST, extraActivations = 1,
 *    condition = IsYourTurn)`. Boast's limit is once *each turn* (CR 702.142a), so the raised
 *    ceiling is compared against the per-turn count, not the ever one.
 *
 * Abilities of the other kind, and any ability carrying a plain `Once`/`OncePerTurn` restriction it
 * printed for itself, are untouched.
 *
 * @property kind Which keyword's once-only limit this lifts. Required — a default on a two-valued
 *   discriminator would let `ExtraOnceOnlyActivations(extraActivations = 1)` compile and silently
 *   mean the wrong keyword, which is the one mistake this axis exists to prevent.
 * @property extraActivations Extra activations granted per instance; `null` = no limit at all.
 *   Must otherwise be at least 1 — 0 grants nothing and a negative would lower the ceiling below
 *   the printed activation.
 * @property condition Optional timing/state gate, evaluated in the controller's context; null = always.
 */
@SerialName("ExtraOnceOnlyActivations")
@Serializable
data class ExtraOnceOnlyActivations(
    val kind: OnceOnlyAbilityKind,
    val extraActivations: Int? = null,
    val condition: Condition? = null
) : StaticAbility {
    init {
        require(extraActivations == null || extraActivations >= 1) {
            "extraActivations must be null (waive the limit) or at least 1, was $extraActivations"
        }
    }

    override val description: String = buildString {
        // Boast abilities are a creature's (CR 702.142a), and the printed wording counts boasts.
        if (kind == OnceOnlyAbilityKind.BOAST && extraActivations != null) {
            append("Creatures you control can boast ")
            append(if (extraActivations == 1) "twice" else "${extraActivations + 1} times")
            when (condition) {
                null -> {}
                is IsYourTurn -> append(" during each of your turns")
                else -> append(" ${condition.description}")
            }
            append(" rather than once")
            return@buildString
        }
        when (condition) {
            is IsYourTurn -> append("During your turn, ")
            is IsNotYourTurn -> append("During your opponents' turns, ")
            else -> {}
        }
        when (extraActivations) {
            null -> append("you may activate ${kind.displayName} abilities as though they haven't been activated")
            1 -> append(
                "each ${kind.displayName} ability of permanents you control can be activated an additional time"
            )
            else -> append(
                "each ${kind.displayName} ability of permanents you control can be activated " +
                    "$extraActivations additional times"
            )
        }
        when (condition) {
            is IsYourTurn, is IsNotYourTurn, null -> {}
            else -> append(" ${condition.description}")
        }
    }
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newCondition === condition) this else copy(condition = newCondition)
    }
}

/** A granted permission to have another player contribute generic mana to a spell. */
@Serializable
@SerialName("GrantAssist")
data class GrantAssist(
    val firstSpellOnly: Boolean = false,
    val duringYourTurnOnly: Boolean = false,
    val whenAssisted: com.wingedsheep.sdk.scripting.effects.Effect? = null,
) : StaticAbility {
    override val description: String = buildString {
        append(if (firstSpellOnly) "The first spell you cast" else "Spells you cast")
        if (duringYourTurnOnly) append(" during each of your turns")
        append(if (firstSpellOnly) " has assist" else " have assist")
        if (whenAssisted != null) append(". When another player helps pay, ${whenAssisted.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newReward = whenAssisted?.applyTextReplacement(replacer)
        return if (newReward === whenAssisted) this else copy(whenAssisted = newReward)
    }
}

/** CR 702.33h. Each copy offers its own {1} sticker kicker, independently of other
 * optional additional costs. Its payoff is part of casting, before cast triggers. */
@Serializable
@SerialName("GrantStickerKicker")
data object GrantStickerKicker : StaticAbility {
    override val description = "Creature spells you cast have sticker kicker {1}"
}
