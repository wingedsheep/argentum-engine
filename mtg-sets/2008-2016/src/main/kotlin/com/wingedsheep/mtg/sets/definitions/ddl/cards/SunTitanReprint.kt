package com.wingedsheep.mtg.sets.definitions.ddl.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Sun Titan reprint in DDL. Canonical CardDefinition lives in its earliest set.
 */
val SunTitanReprint = Printing(
    oracleId = "b2e950fb-cb7e-40a0-a311-5bbdd0477b29",
    name = "Sun Titan",
    setCode = "DDL",
    collectorNumber = "1",
    scryfallId = "f7bdf6bd-472e-4109-9864-68a2df757775",
    artist = "Karl Kopinski",
    imageUri = "https://cards.scryfall.io/normal/front/f/7/f7bdf6bd-472e-4109-9864-68a2df757775.jpg",
    releaseDate = "2013-09-06",
    rarity = Rarity.MYTHIC,
)
