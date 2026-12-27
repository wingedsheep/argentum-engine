package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ElephantRat = card("Elephant-Rat") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Elephant Rat"
    power = 1
    toughness = 3
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)"

    keywords(Keyword.MENACE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "228"
        artist = "Eduardo Francisco"
        flavorText = "\"The rats that scurried across the floor of my cage were nothing more than skins filled with liquid.\"\n—Hama"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/0568f28f-e830-4a7a-91d3-43e78bb86c8f.jpg?1783904782"
    }
}
