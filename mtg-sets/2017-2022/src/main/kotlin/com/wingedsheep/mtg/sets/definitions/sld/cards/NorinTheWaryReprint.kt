package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Norin the Wary reprint in SLD. Canonical CardDefinition lives in its earliest set (TSP).
 * Scryfall lists this printing as a reversible card; both faces are the same card, so only the
 * front face's art is used.
 */
val NorinTheWaryReprint = Printing(
    oracleId = "b8b51a29-a2be-4b97-a73c-ea512d3d5622",
    name = "Norin the Wary",
    setCode = "SLD",
    collectorNumber = "827",
    scryfallId = "3d89c9be-2489-47e4-8e53-f980c82442b4",
    artist = "Jarel Threat",
    imageUri = "https://cards.scryfall.io/normal/front/3/d/3d89c9be-2489-47e4-8e53-f980c82442b4.jpg?1783911500",
    releaseDate = "2024-05-13",
    rarity = Rarity.RARE,
)
