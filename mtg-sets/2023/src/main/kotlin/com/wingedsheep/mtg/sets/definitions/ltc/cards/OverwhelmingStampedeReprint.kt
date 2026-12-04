package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Overwhelming Stampede reprint in Tales of Middle-earth Commander. The canonical [com.wingedsheep.sdk.model.CardDefinition]
 * lives in the `m11` `cards/` package (the card's earliest real printing); this file contributes
 * only per-printing presentation data.
 */
val OverwhelmingStampedeReprint = Printing(
    oracleId = "e1e96802-fd0c-41f1-aa21-3287d75a0e88",
    name = "Overwhelming Stampede",
    setCode = "LTC",
    collectorNumber = "254",
    scryfallId = "8b7d65b9-5f66-4cf7-b3ef-c47e7c6a131b",
    artist = "Viko Menezes",
    imageUri = "https://cards.scryfall.io/normal/front/8/b/8b7d65b9-5f66-4cf7-b3ef-c47e7c6a131b.jpg?1783915914",
    releaseDate = "2023-06-23",
    rarity = Rarity.RARE,
)
