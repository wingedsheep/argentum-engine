package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Spire Monitor
 * {4}{U}
 * Creature — Phyrexian Drake
 * 3/3
 * Flash (You may cast this spell any time you could cast an instant.)
 * Flying
 */
val SpireMonitor = card("Spire Monitor") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Drake"
    power = 3
    toughness = 3
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Flying"

    keywords(Keyword.FLASH, Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/189f83aa-264b-4d09-b45f-099597a789d4.jpg?1783941317"
    }
}
