package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Stitch in Time reprint in SLD. Canonical CardDefinition lives in its earliest set (GPT).
 * Scryfall lists this printing as a reversible card; both faces are the same card, so only the
 * front face's art is used.
 */
val StitchInTimeReprint = Printing(
    oracleId = "59b2a90e-542f-4fb0-b290-ac79dc2892a4",
    name = "Stitch in Time",
    setCode = "SLD",
    collectorNumber = "382",
    scryfallId = "087c3a0d-c710-4451-989e-596b55352184",
    artist = "Micha Huigen",
    imageUri = "https://cards.scryfall.io/normal/front/0/8/087c3a0d-c710-4451-989e-596b55352184.jpg",
    releaseDate = "2022-04-22",
    rarity = Rarity.RARE,
)
