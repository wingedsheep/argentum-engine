package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Overwhelming Stampede reprint in Marvel Super Heroes Commander. The canonical [com.wingedsheep.sdk.model.CardDefinition]
 * lives in the `m11` `cards/` package (the card's earliest real printing); this file contributes
 * only per-printing presentation data.
 */
val OverwhelmingStampedeReprint = Printing(
    oracleId = "e1e96802-fd0c-41f1-aa21-3287d75a0e88",
    name = "Overwhelming Stampede",
    setCode = "MSC",
    collectorNumber = "178",
    scryfallId = "6996b9c4-e78c-4970-91c7-9025a0a4f670",
    artist = "Daniel Landerman",
    imageUri = "https://cards.scryfall.io/normal/front/6/9/6996b9c4-e78c-4970-91c7-9025a0a4f670.jpg?1783903228",
    releaseDate = "2026-06-26",
    rarity = Rarity.RARE,
)

val OverwhelmingStampedeVariantReprint = Printing(
    oracleId = "e1e96802-fd0c-41f1-aa21-3287d75a0e88",
    name = "Overwhelming Stampede",
    setCode = "MSC",
    collectorNumber = "385",
    scryfallId = "938fb368-6b54-4884-b52a-0be3ccf2c9fb",
    artist = "Daniel Landerman",
    imageUri = "https://cards.scryfall.io/normal/front/9/3/938fb368-6b54-4884-b52a-0be3ccf2c9fb.jpg?1783903151",
    releaseDate = "2026-06-26",
    rarity = Rarity.RARE,
    frameEffects = listOf("extendedart"),
)
