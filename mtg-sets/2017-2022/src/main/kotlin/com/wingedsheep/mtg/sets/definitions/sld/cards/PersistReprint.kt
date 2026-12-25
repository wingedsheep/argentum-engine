package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Persist reprint in SLD. Canonical CardDefinition lives in its earliest set.
 */
val PersistReprint = Printing(
    oracleId = "367d4cf2-270f-4236-af10-7d5e8ea8c9fe",
    name = "Persist",
    setCode = "SLD",
    collectorNumber = "7210",
    scryfallId = "51b93788-58fb-464b-b6f3-a08d99a7b7d3",
    artist = "Owen Freeman",
    imageUri = "https://cards.scryfall.io/normal/front/5/1/51b93788-58fb-464b-b6f3-a08d99a7b7d3.jpg?1796805590",
    releaseDate = "2026-11-30",
    rarity = Rarity.RARE,
)
