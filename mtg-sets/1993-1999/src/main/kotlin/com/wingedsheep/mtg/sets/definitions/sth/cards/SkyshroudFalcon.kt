package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SkyshroudFalcon = card("Skyshroud Falcon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying, vigilance"

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Mike Raabe"
        flavorText = "The falcon slits the sky to let the light drip through.\n—Kor saying"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/afb86621-1a6e-4d56-ab0e-531105775c56.jpg?1783946572"
        ruling("2004-10-04", "No it is not a Falcon creature type. It is a Bird.")
    }
}
