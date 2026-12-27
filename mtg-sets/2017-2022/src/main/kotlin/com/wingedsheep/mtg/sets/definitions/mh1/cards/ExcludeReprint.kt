package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Exclude reprint in MH1. Canonical CardDefinition lives in its earliest set.
 */
val ExcludeReprint = Printing(
    oracleId = "a8c9f91a-b1e7-451d-b6db-ae865e2b853c",
    name = "Exclude",
    setCode = "MH1",
    collectorNumber = "48",
    scryfallId = "077ffa65-542f-4b83-9fcb-d3384b74633c",
    artist = "Jehan Choo",
    imageUri = "https://cards.scryfall.io/normal/front/0/7/077ffa65-542f-4b83-9fcb-d3384b74633c.jpg",
    releaseDate = "2019-06-14",
    rarity = Rarity.UNCOMMON,
)
