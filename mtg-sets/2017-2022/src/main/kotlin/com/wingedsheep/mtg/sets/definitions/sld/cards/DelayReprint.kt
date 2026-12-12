package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Delay reprint in SLD. Canonical CardDefinition lives in its earliest set.
 */
val DelayReprint = Printing(
    oracleId = "983caa3f-7089-4e66-825d-4086a5adb9bb",
    name = "Delay",
    setCode = "SLD",
    collectorNumber = "1788",
    scryfallId = "2d256283-be94-4a34-805e-fc17503c7fbd",
    artist = "Jordan Speer",
    imageUri = "https://cards.scryfall.io/normal/front/2/d/2d256283-be94-4a34-805e-fc17503c7fbd.jpg",
    releaseDate = "2024-08-27",
    rarity = Rarity.RARE,
)
