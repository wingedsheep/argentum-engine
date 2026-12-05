package com.wingedsheep.mtg.sets.definitions.ddl.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Conquering Manticore reprint in Duel Decks: Heroes vs. Monsters. The canonical
 * [com.wingedsheep.sdk.model.CardDefinition] lives in the Rise of the Eldrazi (`roe`) `cards/`
 * package; this file contributes only per-printing presentation data.
 */
val ConqueringManticoreReprint = Printing(
    oracleId = "140b58b9-7e82-4feb-99d7-5e8b707b845c",
    name = "Conquering Manticore",
    setCode = "DDL",
    collectorNumber = "55",
    scryfallId = "95f5bf3f-3fa7-47db-981b-933cdb505398",
    artist = "Chris Rahn",
    imageUri = "https://cards.scryfall.io/normal/front/9/5/95f5bf3f-3fa7-47db-981b-933cdb505398.jpg?1783939841",
    releaseDate = "2013-09-06",
    rarity = Rarity.RARE,
)
