package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AyumiTheLastVisitor = card("Ayumi, the Last Visitor") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    power = 7
    toughness = 3
    oracleText = "Legendary landwalk (This creature can't be blocked as long as defending player controls a legendary land.)"

    keywords(Keyword.LEGENDARY_LANDWALK)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "122"
        artist = "rk post"
        flavorText = "Before Shinka's walls were built, before the torii at Okina stood, she was there, tall and proud against the sky, and she will be there long after they have fallen into dust."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f037520e-2a44-4650-b7cb-c81d93d1418d.jpg?1783944140"
        ruling("2005-06-01", "Nonland legendary permanents don’t affect whether Ayumi can be blocked or not, only legendary lands.")
    }
}
