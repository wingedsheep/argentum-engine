package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Relentless Assault reprint in SLD. Canonical CardDefinition lives in its earliest set (VIS).
 * Scryfall lists this printing as a reversible card; both faces are the same card, so only the
 * front face's art is used.
 */
val RelentlessAssaultReprint = Printing(
    oracleId = "dc1c0e8c-d0c1-445c-968f-7dec91e5d5fc",
    name = "Relentless Assault",
    setCode = "SLD",
    collectorNumber = "2735",
    scryfallId = "37f88e40-2856-41ed-ad38-bef2ce8c46b5",
    artist = "Romain Kurdi",
    imageUri = "https://cards.scryfall.io/normal/front/3/7/37f88e40-2856-41ed-ad38-bef2ce8c46b5.jpg?1793956132",
    releaseDate = "2026-11-09",
    rarity = Rarity.RARE,
)
