package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sewn-Eye Drake
 * {2}{U/R}{B}
 * Creature — Zombie Drake
 * 3/1
 * Flying, haste
 */
val SewnEyeDrake = card("Sewn-Eye Drake") {
    manaCost = "{2}{U/R}{B}"
    colorIdentity = "UBR"
    typeLine = "Creature \u2014 Zombie Drake"
    power = 3
    toughness = 1
    oracleText = "Flying, haste"

    keywords(Keyword.FLYING, Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "135"
        artist = "Anthony S. Waters"
        flavorText = "\"Too wary to charge, too prudent to serve. Not anymore.\"\n\u2014Sedris, the Traitor King"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dbf97c08-e074-4353-b9fa-c79793622585.jpg"
    }
}
