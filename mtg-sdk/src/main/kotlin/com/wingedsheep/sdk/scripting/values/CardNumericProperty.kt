package com.wingedsheep.sdk.scripting.values

import kotlinx.serialization.Serializable

/**
 * A numeric property of a card that can be aggregated over.
 * Used with [DynamicAmount.AggregateBattlefield].
 */
@Serializable
enum class CardNumericProperty(val description: String, val pluralDescription: String = "${description}s") {
    STICKER_POWER("power of stickers", "powers of stickers"),
    STICKER_TOUGHNESS("toughness of stickers", "toughness values of stickers"),
    MANA_VALUE("mana value"),
    POWER("power"),
    TOUGHNESS("toughness", "toughness values"),
    /**
     * Counters of every kind on the permanent — "the number of counters on permanents you control"
     * (Hydra Trainer). A single kind is [DynamicAmount.AggregateBattlefield.counterType] instead.
     */
    COUNTERS("counters", "counter counts"),
    /**
     * The number of colors the object has (CR 105.2), 0–5 — projected on the battlefield, so a
     * layer-5 color change counts. Compared against a late-bound amount it reads "a creature card
     * that's exactly that many colors plus one" (Evolving Door) via
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.CompareNumericProperty]; a fixed
     * count stays [com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasExactlyColors].
     */
    COLOR_COUNT("number of colors", "numbers of colors"),
    /**
     * The object's power plus its toughness — "a creature card with the same total power and
     * toughness" (Wild Pair) via
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.CompareNumericProperty]; a fixed cap
     * stays [com.wingedsheep.sdk.scripting.predicates.CardPredicate.TotalPowerAndToughnessAtMost].
     */
    TOTAL_POWER_AND_TOUGHNESS("total power and toughness", "totals of power and toughness"),
    /**
     * The object's power minus its toughness, compared with 0 to relate the two: "whose power and
     * toughness aren't equal" (Gilt-Leaf Winnower) is `NEQ` 0.
     */
    POWER_MINUS_TOUGHNESS("power minus toughness", "differences of power and toughness")
}

/**
 * An aggregation function applied to a collection of battlefield entities.
 * Used with [DynamicAmount.AggregateBattlefield].
 */
@Serializable
enum class Aggregation {
    COUNT, MAX, MIN, SUM,
    /** Count distinct card types across all matched entities */
    DISTINCT_TYPES,
    /**
     * Count distinct *permanent* card types across all matched entities (CR 110.4: artifact,
     * battle, creature, enchantment, land, planeswalker). Like [DISTINCT_TYPES] but non-permanent
     * card types — instant, sorcery, and kindred (CR 300.2b: a kindred card is a permanent only
     * via its *other* type) — never contribute. Used for "N or more permanent types among …"
     * (Matzalantli, the Great Door).
     */
    DISTINCT_PERMANENT_TYPES,
    /** Count distinct colors across all matched entities */
    DISTINCT_COLORS,
    /**
     * Count the distinct *color pairs* contributed by the matched entities — one pair per entity
     * that is exactly two colors (CR 105.2c), the same pair on two entities counting once. There
     * are ten pairs in Magic, so the value is bounded by 10.
     *
     * Entities of one, three, four, or five colors — and colorless ones — contribute nothing:
     * "color pair" names an *exactly two colors* object, so the "that are exactly two colors"
     * clause is part of this aggregation rather than something the filter has to spell.
     * Used for "the number of different color pairs among permanents you control that are
     * exactly two colors" (Niv-Mizzet, Guildpact).
     */
    DISTINCT_COLOR_PAIRS,
    /** Count distinct English card names across all matched entities */
    DISTINCT_NAMES,
    /**
     * Count distinct basic land subtypes (Plains, Island, Swamp, Mountain, Forest)
     * across all matched entities. Used for the Domain ability word.
     * Bounded by 5; nonbasic lands with basic subtypes (e.g., Tundra → Plains+Island)
     * contribute each of their basic subtypes.
     */
    DISTINCT_BASIC_LAND_SUBTYPES,
    /**
     * Count distinct planeswalker types (CR 205.3j) across all matched entities that are
     * planeswalkers — "the number of planeswalker types among planeswalkers you control" (Tam, the
     * Possibility). Two Jaces count once; a planeswalker with no subtype contributes nothing.
     *
     * A planeswalker's subtypes are planeswalker types unless it has also become another card
     * type (an animated Gideon is also a Human Soldier creature, CR 205.3d), so creature types
     * are excluded rather than a fixed list of planeswalker types included: that list grows with
     * every set, and a stale copy would silently undercount a new walker.
     */
    DISTINCT_PLANESWALKER_SUBTYPES,
    /**
     * Count distinct creature types (CR 205.3m) across all matched entities — "the number of
     * creature types among non-Borg creatures you control" (Star Trek's Federation ability word).
     * A Human Officer and a Human Scientist count three; non-creature subtypes (Equipment, Forest,
     * Jace) never count. Reads projected subtypes on the battlefield, so a type-changing effect
     * is honoured and a changeling contributes every creature type (CR 702.73a).
     */
    DISTINCT_CREATURE_TYPES,
    /**
     * Count distinct kinds of counters across all matched entities — i.e. the number of
     * different [com.wingedsheep.sdk.core.CounterType]s present on at least one matched
     * permanent. A permanent with both +1/+1 and finality counters contributes two kinds;
     * the same kind on several permanents still counts once. Used for "different kinds of
     * counters among <group>" (e.g. Hundred-Battle Veteran).
     */
    DISTINCT_COUNTER_TYPES,
    /**
     * Count distinct values of the configured [CardNumericProperty] (power, toughness, or mana
     * value) across all matched entities — e.g. "the number of different powers among creatures
     * you control" (Selvala, Eager Trailblazer). Requires `property` to be set; two creatures with
     * the same power count once.
     */
    DISTINCT_VALUES,
    /**
     * Count distinct *mana costs* (CR 202.1) across all matched entities — the printed symbols,
     * not the mana value: {2}{B} and {1}{B}{B} are two costs, {X} and {0} are two costs, and a
     * hybrid {B/R} is its own symbol, neither {B} nor {R}. Symbol order doesn't matter, so
     * {1}{B} and {B}{1} are one cost. An object with no mana cost (CR 202.1b — a land, a card
     * with no mana symbols, a token, a face-down permanent) contributes nothing, while a printed
     * {0} counts. A split card off the battlefield has its halves' costs combined (CR 709.4b), so
     * Fire // Ice is {2}{U}{R}; a Room on the battlefield has only its unlocked halves' costs
     * (CR 709.5). Used for "for each different mana cost among nonland cards in your graveyard"
     * (Embodiment of Agonies).
     */
    DISTINCT_MANA_COSTS,
    /**
     * The size of the largest group of matched entities that share one name — "<N> or more
     * artifacts with the same name as one another" (Mechanized Production). Group the matched
     * entities by name and take the biggest group; zero when nothing matches. Names come from
     * the projection where a name-changing effect set one, falling back to the card's own name,
     * so a token copy shares the name of what it copied. A face-down permanent has no name and
     * so shares one with nothing (CR 201.2a, 708.2a).
     */
    LARGEST_SAME_NAME_GROUP
}
