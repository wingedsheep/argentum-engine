package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Fracturing Gust reprint in SLD. The canonical CardDefinition lives in
 * Shadowmoor (`shm`), the card's earliest real printing; this file
 * contributes only per-printing presentation data.
 */
val FracturingGustReprint = Printing(
    oracleId = "011d4f47-c6fd-434b-98f2-2f558fbff40b",
    name = "Fracturing Gust",
    setCode = "SLD",
    collectorNumber = "273",
    scryfallId = "ef7f3579-452d-4531-a00a-ee74c67a79e3",
    artist = "Minttu Hynninen",
    imageUri = "https://cards.scryfall.io/normal/front/e/f/ef7f3579-452d-4531-a00a-ee74c67a79e3.jpg?1787982281",
    releaseDate = "2021-04-26",
    rarity = Rarity.RARE,
)
