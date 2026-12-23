package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val EbonyRhino = card("Ebony Rhino") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Rhino"
    power = 4
    toughness = 5
    oracleText = "Trample"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "106"
        artist = "Amy Weber"
        flavorText = "\"That Rhino would fetch us a tidy sum, Joven. Perhaps it's time to make it ours.\"\n—Chandler"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81db749e-a1df-4615-9449-94731fa23a9f.jpg?1783947274"
    }
}
