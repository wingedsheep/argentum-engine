package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val RetributionOfTheMeek = card("Retribution of the Meek") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Destroy all creatures with power 4 or greater. They can't be regenerated."

    spell {
        effect = Effects.DestroyAll(GameObjectFilter.Creature.powerAtLeast(4), noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Nathalie Hertz"
        flavorText = "\"Tread upon the meek, and they shall wound your feet and make you crawl.\"\n—Asmira, Holy Avenger"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/860b8633-1bfc-426a-8666-5e6a584d4525.jpg?1783947003"
    }
}
