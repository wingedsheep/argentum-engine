package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AmbushParty = card("Ambush Party") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue"
    power = 3
    toughness = 1
    oracleText = "First strike, haste"

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63a"
        artist = "Mark Poole"
        flavorText = "\"Call it a cost of doing business. The best way to protect against thieves is to hire better thieves.\"\n—Eron the Relentless"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87e24788-cc7c-4f5d-84d8-dcb35e10626f.jpg?1783947287"
    }
}
