package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Batwing Brume reprint in SLD. Canonical CardDefinition lives in its earliest set (EVE).
 */
val BatwingBrumeReprint = Printing(
    oracleId = "fc8247f5-f7b2-4fc4-a9ea-90babad5fa42",
    name = "Batwing Brume",
    setCode = "SLD",
    collectorNumber = "2469",
    scryfallId = "8e6a1cd0-4036-46d3-9708-42cbea2d3e55",
    artist = "Bryan Sola",
    imageUri = "https://cards.scryfall.io/normal/front/8/e/8e6a1cd0-4036-46d3-9708-42cbea2d3e55.jpg?1783903509",
    releaseDate = "2026-04-27",
    rarity = Rarity.RARE,
    frameEffects = listOf("inverted"),
)
