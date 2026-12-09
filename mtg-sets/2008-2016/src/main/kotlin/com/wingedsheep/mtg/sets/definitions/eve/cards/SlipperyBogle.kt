package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Slippery Bogle
 * {G/U}
 * Creature — Beast
 * 1/1
 * Hexproof
 */
val SlipperyBogle = card("Slippery Bogle") {
    manaCost = "{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Beast"
    power = 1
    toughness = 1
    oracleText = "Hexproof (This creature can't be the target of spells or abilities your opponents control.)"

    keywords(Keyword.HEXPROOF)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "160"
        artist = "Dave Allsop"
        flavorText = "Bogles are very tasty if you can get the skin off. " +
            "It's getting a blade on them that's the problem."
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19714d6c-2bfa-4ee0-aa2f-5ccc196bc5d8.jpg"
    }
}
