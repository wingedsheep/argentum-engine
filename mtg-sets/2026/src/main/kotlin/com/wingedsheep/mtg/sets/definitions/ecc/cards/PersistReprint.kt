package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Persist reprint in ECC. Canonical CardDefinition lives in its earliest set.
 */
val PersistReprint = Printing(
    oracleId = "367d4cf2-270f-4236-af10-7d5e8ea8c9fe",
    name = "Persist",
    setCode = "ECC",
    collectorNumber = "83",
    scryfallId = "b7a56356-91bf-42f5-ab21-af2c48e78fc3",
    artist = "Milivoj Ćeran",
    imageUri = "https://cards.scryfall.io/normal/front/b/7/b7a56356-91bf-42f5-ab21-af2c48e78fc3.jpg",
    releaseDate = "2026-01-23",
    rarity = Rarity.RARE,
)
