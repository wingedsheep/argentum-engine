package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustBlock

val RazorgrassScreen = card("Razorgrass Screen") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 2
    toughness = 1
    oracleText = "Defender (This creature can't attack.)\n" +
        "This creature blocks each combat if able."

    keywords(Keyword.DEFENDER)

    staticAbility {
        ability = MustBlock()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "Tony Szczudlo"
        flavorText = "Hand-stitched, and marked by the blood of the Auriok."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21e79f57-2214-414a-ab34-2b737d4bb972.jpg?1783944375"
    }
}
