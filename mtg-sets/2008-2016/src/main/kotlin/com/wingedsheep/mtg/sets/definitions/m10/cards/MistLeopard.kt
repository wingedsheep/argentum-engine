package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Mist Leopard
 * {3}{G}
 * Creature — Cat
 * 3/2
 * Shroud (This creature can't be the target of spells or abilities.)
 */
val MistLeopard = card("Mist Leopard") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat"
    power = 3
    toughness = 2
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)"

    keywords(Keyword.SHROUD)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "John Matson"
        flavorText = "\"I can't claim to hunt all creatures. There are some things in the jungle that simply can't be hunted.\"\n" +
            "—Garruk Wildspeaker"
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3f3a26c7-e028-4741-803d-6384925b8500.jpg"
    }
}
