package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val NimblePilferer = card("Nimble Pilferer") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 1
    oracleText = "Flash"

    keywords(Keyword.FLASH)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Lie Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/706a38f3-8e7a-4ce5-9af9-e9f4c8afc9ec.jpg?1783929819"
    }
}
