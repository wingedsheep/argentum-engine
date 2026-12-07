package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Zephyr Sprite
 * {U}
 * Creature — Faerie
 * 1/1
 * Flying
 */
val ZephyrSprite = card("Zephyr Sprite") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie"
    power = 1
    toughness = 1
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "82"
        artist = "Kev Walker"
        flavorText = "\"I've never understood why so many beings lumber around on the ground. There are three dimensions, yet they use only two.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b256f91a-e797-41d7-82a6-3dcd691bbeed.jpg"
    }
}
