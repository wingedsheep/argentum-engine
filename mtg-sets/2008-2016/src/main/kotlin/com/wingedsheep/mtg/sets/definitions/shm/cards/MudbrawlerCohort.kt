package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats

/**
 * Mudbrawler Cohort
 * {1}{R}
 * Creature — Goblin Warrior
 * 1/1
 * Haste
 * This creature gets +1/+1 as long as you control another red creature.
 */
val MudbrawlerCohort = card("Mudbrawler Cohort") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "This creature gets +1/+1 as long as you control another red creature."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, Filters.Self),
            condition = Conditions.YouControl(
                GameObjectFilter.Creature.withColor(Color.RED),
                excludeSelf = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Lucio Parrillo"
        flavorText = "Before a raid, the members of Wort's gang egg each other on with tales of their hunger and what they'll do to sate it, each outdoing the last."
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8fcb1f26-9a2a-40bd-b291-4ef8ce375cdf.jpg?1783942746"
    }
}
