package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AssaultZeppelid = card("Assault Zeppelid") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "Flying, trample"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Jeremy Jarvis"
        flavorText = "\"Show them to Razia and then to the Azorius sky marshals. We could create a fine bidding war—enough to fund the final stages of Project Kraj.\"\n—Momir Vig"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12bf6443-c941-418a-a766-05bba088a117.jpg?1783943406"
    }
}
