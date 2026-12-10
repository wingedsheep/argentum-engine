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
 * Briarberry Cohort
 * {1}{U}
 * Creature — Faerie Soldier
 * 1/1
 * Flying
 * This creature gets +1/+1 as long as you control another blue creature.
 */
val BriarberryCohort = card("Briarberry Cohort") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Soldier"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "This creature gets +1/+1 as long as you control another blue creature."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(1, 1, Filters.Self),
            condition = Conditions.YouControl(
                GameObjectFilter.Creature.withColor(Color.BLUE),
                excludeSelf = true
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Carl Critchlow"
        flavorText = "A clique can cause far more mischief than one faerie on its own."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/caf9d87a-533c-4641-9738-e7b98d92b015.jpg?1783942763"
    }
}
