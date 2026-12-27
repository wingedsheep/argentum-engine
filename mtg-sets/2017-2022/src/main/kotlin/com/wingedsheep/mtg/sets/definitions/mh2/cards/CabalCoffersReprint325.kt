package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Cabal Coffers's borderless printing in MH2, which draft boosters don't hold. Canonical CardDefinition lives in its
 * earliest set.
 */
val CabalCoffersReprint325 = Printing(
    oracleId = "7358e164-5704-4e78-9b21-6a9bf2a968ce",
    name = "Cabal Coffers",
    setCode = "MH2",
    collectorNumber = "325",
    scryfallId = "6cd01460-901c-4d75-bc29-e97ed26afc39",
    artist = "Anastasia Ovchinnikova",
    imageUri = "https://cards.scryfall.io/normal/front/6/c/6cd01460-901c-4d75-bc29-e97ed26afc39.jpg",
    releaseDate = "2021-06-18",
    rarity = Rarity.MYTHIC,
    frameEffects = listOf("inverted"),
    borderColor = "borderless",
    inBooster = false,
)
