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
 * Ballynock Cohort
 * {2}{W}
 * Creature — Kithkin Soldier
 * 2/2
 * First strike
 * This creature gets +1/+1 as long as you control another white creature.
 */
val BallynockCohort = card("Ballynock Cohort") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kithkin Soldier"
    power = 2
    toughness = 2
    oracleText = "First strike\n" +
        "This creature gets +1/+1 as long as you control another white creature."

    keywords(Keyword.FIRST_STRIKE)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, Filters.Self),
            condition = Conditions.YouControl(
                GameObjectFilter.Creature.withColor(Color.WHITE),
                excludeSelf = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "3"
        artist = "Jesper Ejsing"
        flavorText = "A kithkin's worst enemy is solitude."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5c54ec5-2917-4acf-b56f-8273781477f6.jpg?1783942770"
    }
}
