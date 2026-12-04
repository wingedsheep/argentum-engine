package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Overwhelming Stampede reprint in Duskmourn Commander. The canonical [com.wingedsheep.sdk.model.CardDefinition]
 * lives in the `m11` `cards/` package (the card's earliest real printing); this file contributes
 * only per-printing presentation data.
 */
val OverwhelmingStampedeReprint = Printing(
    oracleId = "e1e96802-fd0c-41f1-aa21-3287d75a0e88",
    name = "Overwhelming Stampede",
    setCode = "DSC",
    collectorNumber = "192",
    scryfallId = "cbb081ca-75ab-40e4-b071-50ed387c90e4",
    artist = "Steven Belledin",
    imageUri = "https://cards.scryfall.io/normal/front/c/b/cbb081ca-75ab-40e4-b071-50ed387c90e4.jpg?1783909603",
    releaseDate = "2024-09-27",
    rarity = Rarity.RARE,
)
