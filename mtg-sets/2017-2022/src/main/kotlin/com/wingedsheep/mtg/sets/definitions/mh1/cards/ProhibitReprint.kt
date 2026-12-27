package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Prohibit reprint in MH1. Canonical CardDefinition lives in its earliest set.
 */
val ProhibitReprint = Printing(
    oracleId = "d95f1797-56f9-41be-a5fe-8398961f4b8b",
    name = "Prohibit",
    setCode = "MH1",
    collectorNumber = "64",
    scryfallId = "0ae544bf-7229-4b82-99ad-32c3af36e30f",
    artist = "Adam Rex",
    imageUri = "https://cards.scryfall.io/normal/front/0/a/0ae544bf-7229-4b82-99ad-32c3af36e30f.jpg",
    releaseDate = "2019-06-14",
    rarity = Rarity.COMMON,
)
