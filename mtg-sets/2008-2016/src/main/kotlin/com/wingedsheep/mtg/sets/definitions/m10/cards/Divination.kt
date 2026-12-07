package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Divination
 * {2}{U}
 * Sorcery
 * Draw two cards.
 */
val Divination = card("Divination") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw two cards."

    spell {
        effect = Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Howard Lyon"
        flavorText = "\"The key to unlocking this puzzle is within you.\"\n" +
            "—Doriel, mentor of Mistral Isle"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/3102cec9-1cdc-4946-a2dd-caf04eaa8b97.jpg"
    }
}
