package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SkyreachManta = card("Skyreach Manta") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Fish"
    power = 0
    toughness = 0
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "Flying"

    keywords(Keyword.FLYING, Keyword.SUNBURST)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "152"
        artist = "Christopher Moeller"
        flavorText = "As the dawns break, the manta soars."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6b11e69-09ec-4e26-a64d-c129c45574b1.jpg?1783944374"
    }
}
