package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Wall of Torches
 * {1}{R}
 * Creature — Wall
 * 4 / 1
 *
 * Defender (This creature can't attack.)
 */
val WallOfTorches = card("Wall of Torches") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    oracleText = "Defender (This creature can't attack.)"
    power = 4
    toughness = 1

    keywords(Keyword.DEFENDER)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "159"
        artist = "Mike Bierek"
        flavorText = "The foolish try to leap through the unlit spaces. The arrogant believe the fires harmless. The wise find a different door."
        imageUri = "https://cards.scryfall.io/normal/front/7/6/76f69b92-7435-4aa8-9d90-89ea078befb1.jpg"
    }
}
