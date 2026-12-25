package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Windfall reprint in OTC. Canonical CardDefinition lives in its earliest set.
 */
val WindfallReprint = Printing(
    oracleId = "08becc07-28bc-4a2f-a6b0-28a2998d2f50",
    name = "Windfall",
    setCode = "OTC",
    collectorNumber = "123",
    scryfallId = "9ce7113b-08f7-4584-b65f-a7b5caa90c2f",
    artist = "Scott Murphy",
    imageUri = "https://cards.scryfall.io/normal/front/9/c/9ce7113b-08f7-4584-b65f-a7b5caa90c2f.jpg",
    releaseDate = "2024-04-19",
    rarity = Rarity.UNCOMMON,
)
