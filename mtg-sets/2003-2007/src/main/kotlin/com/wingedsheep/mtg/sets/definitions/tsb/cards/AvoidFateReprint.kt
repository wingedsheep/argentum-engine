package com.wingedsheep.mtg.sets.definitions.tsb.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Avoid Fate reprint in TSB. Canonical CardDefinition lives in its earliest set.
 */
val AvoidFateReprint = Printing(
    oracleId = "c04dd88f-fb7f-43be-b586-7fc5642073dc",
    name = "Avoid Fate",
    setCode = "TSB",
    collectorNumber = "73",
    scryfallId = "04c9f48d-2213-4f95-8eac-b23bd2d95e34",
    artist = "Phil Foglio",
    imageUri = "https://cards.scryfall.io/normal/front/0/4/04c9f48d-2213-4f95-8eac-b23bd2d95e34.jpg?1783943270",
    releaseDate = "2006-10-06",
    rarity = Rarity.SPECIAL,
)
