package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DayOfDestiny = card("Day of Destiny") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Enchantment"
    oracleText = "Legendary creatures you control get +2/+2."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.legendary().youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Daren Bader"
        flavorText = "\"Rise like the sun, stand like the mountain, charge like the lion, die as a hero.\"\n—General Takeno"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99f49ff1-54f6-4825-987b-c50a152f7275.jpg?1783944216"
    }
}
