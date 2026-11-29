package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Stampeding Rhino
 * {4}{G}
 * Creature — Rhino
 * 4 / 4
 *
 * Trample (This creature can deal excess combat damage to the player or planeswalker it's attacking.)
 */
val StampedingRhino = card("Stampeding Rhino") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rhino"
    oracleText = "Trample (This creature can deal excess combat damage to the player or planeswalker it's attacking.)"
    power = 4
    toughness = 4

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "204"
        artist = "Steven Belledin"
        flavorText = "\"Sometimes I wonder if our weapons and armor are a step backward.\"\n—Soron, rhox pikemaster"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5a33394-d26c-4dcd-948c-e7d370059b11.jpg"
    }
}
