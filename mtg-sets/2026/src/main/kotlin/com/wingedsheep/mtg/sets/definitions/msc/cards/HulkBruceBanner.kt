package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HulkBruceBanner = card("Hulk, Bruce Banner") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Gamma Berserker Hero"
    power = 7
    toughness = 4
    oracleText = "Trample (This creature can deal excess combat damage to the player he's attacking.)"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "850"
        artist = "Riccardo Federici"
        flavorText = "\"Hulk smash!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54e1b2c0-76c6-42d9-9a2b-0ebb605ad1a0.jpg?1783902992"
    }
}
