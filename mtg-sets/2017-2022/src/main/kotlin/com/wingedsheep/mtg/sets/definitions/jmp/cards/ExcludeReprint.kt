package com.wingedsheep.mtg.sets.definitions.jmp.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Exclude reprint in JMP. Canonical CardDefinition lives in its earliest set.
 */
val ExcludeReprint = Printing(
    oracleId = "a8c9f91a-b1e7-451d-b6db-ae865e2b853c",
    name = "Exclude",
    setCode = "JMP",
    collectorNumber = "152",
    scryfallId = "1455f59e-f487-4195-ab25-8fc7695903e4",
    artist = "Jehan Choo",
    imageUri = "https://cards.scryfall.io/normal/front/1/4/1455f59e-f487-4195-ab25-8fc7695903e4.jpg",
    releaseDate = "2020-07-17",
    rarity = Rarity.UNCOMMON,
)
