package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/**
 * Hotheaded Giant
 * {3}{R}
 * Creature — Giant Warrior
 * 4/4
 * Haste
 * This creature enters with two -1/-1 counters on it unless you've cast another red spell this turn.
 *
 * A self [EntersWithCounters] replacement (CR 614.1c) gated on no *other* red spell in your cast
 * history, read as the Giant enters. The permanent keeps the entity id it had as a spell, which is
 * what `excludeSelf` matches, so the Giant's own cast never satisfies "another". Put onto the
 * battlefield without being cast, it still checks your red spells this turn (ruling below).
 */
val HotheadedGiant = card("Hotheaded Giant") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Warrior"
    power = 4
    toughness = 4
    oracleText = "Haste\n" +
        "This creature enters with two -1/-1 counters on it unless you've cast another red spell this turn."

    keywords(Keyword.HASTE)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 2,
            selfOnly = true,
            condition = Conditions.CompareAmounts(
                DynamicAmounts.spellsCastThisTurn(
                    filter = GameObjectFilter.Any.withColor(Color.RED),
                    excludeSelf = true,
                ),
                ComparisonOperator.LT,
                1,
            ),
        )
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "57"
        artist = "Fred Harper"
        flavorText = "As he races the moon each night, he draws a glowing equator across the world."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74481546-debc-44df-b5a9-7fde0ada0eca.jpg?1783942683"
        ruling("2008-08-01", "Hotheaded Giant doesn't check whether you've cast another red spell until Hotheaded Giant enters.")
        ruling("2008-08-01", "Although Hotheaded Giant says it looks for \"another red spell,\" there's no requirement that Hotheaded Giant actually be cast as a spell (or be red) for this part of its ability to work. For example, if a spell such as Zombify puts Hotheaded Giant directly onto the battlefield, its ability will still check whether you've cast a red spell this turn even though you didn't cast Hotheaded Giant itself as a spell.")
    }
}
