package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Talon Trooper
 * {1}{W}{U}
 * Creature — Bird Scout
 * 2/3
 * Flying
 */
val TalonTrooper = card("Talon Trooper") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature \u2014 Bird Scout"
    power = 2
    toughness = 3
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Matt Stewart"
        flavorText = "\"The volcanic winds make a maze of the skies of Jund. If we mean to invade, we must first learn their invisible paths.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/6/266a6a0d-5c56-47f5-92d0-f883f1bb7630.jpg"
    }
}
