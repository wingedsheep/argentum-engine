package com.wingedsheep.mtg.sets.definitions.ddl.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Condemn reprint in DDL. Canonical CardDefinition lives in its earliest set.
 */
val CondemnReprint = Printing(
    oracleId = "377d31b5-0a48-4d5b-91bd-b5a62d4f7899",
    name = "Condemn",
    setCode = "DDL",
    collectorNumber = "17",
    scryfallId = "23cb1217-029d-42af-bd38-971fbc26f92d",
    artist = "Daren Bader",
    imageUri = "https://cards.scryfall.io/normal/front/2/3/23cb1217-029d-42af-bd38-971fbc26f92d.jpg",
    releaseDate = "2013-09-06",
    rarity = Rarity.UNCOMMON,
)
