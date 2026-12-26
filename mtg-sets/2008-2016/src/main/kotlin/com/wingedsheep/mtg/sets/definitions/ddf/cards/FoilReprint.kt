package com.wingedsheep.mtg.sets.definitions.ddf.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Foil reprint in DDF. Canonical CardDefinition lives in its earliest set.
 */
val FoilReprint = Printing(
    oracleId = "7dde4eb6-e9d7-4259-abc2-3af738e0f00f",
    name = "Foil",
    setCode = "DDF",
    collectorNumber = "70",
    scryfallId = "f6869304-a130-4a46-92b0-0c8bfa633c5c",
    artist = "Bradley Williams",
    imageUri = "https://cards.scryfall.io/normal/front/f/6/f6869304-a130-4a46-92b0-0c8bfa633c5c.jpg?1783941753",
    releaseDate = "2010-09-03",
    rarity = Rarity.UNCOMMON,
)
