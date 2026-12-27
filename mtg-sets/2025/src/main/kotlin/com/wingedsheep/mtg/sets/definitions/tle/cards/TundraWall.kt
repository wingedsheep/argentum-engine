package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TundraWall = card("Tundra Wall") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 4
    oracleText = "Defender (This creature can't attack.)"

    keywords(Keyword.DEFENDER)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "220"
        artist = "Slawek Fedorczuk"
        flavorText = "Wolf Cove's snow fort doubles as Sokka's watchtower and a playground for Water Tribe children."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49ae7f36-4b37-415e-ab39-5fa1e3f2e3e9.jpg?1783904786"
    }
}
