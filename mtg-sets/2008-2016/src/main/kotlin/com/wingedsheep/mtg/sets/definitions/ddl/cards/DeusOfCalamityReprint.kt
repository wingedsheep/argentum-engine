package com.wingedsheep.mtg.sets.definitions.ddl.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Deus of Calamity reprint in Duel Decks: Heroes vs. Monsters. The canonical CardDefinition lives in
 * Shadowmoor (`shm`), the card's earliest real printing; this file contributes only per-printing
 * presentation data.
 */
val DeusOfCalamityReprint = Printing(
    oracleId = "f263f9d0-2ca9-4d3f-9b41-c67bdc73281a",
    name = "Deus of Calamity",
    setCode = "DDL",
    collectorNumber = "54",
    scryfallId = "a3b03ce9-a0fb-4b0c-b02d-e4f93ef87445",
    artist = "Todd Lockwood",
    imageUri = "https://cards.scryfall.io/normal/front/a/3/a3b03ce9-a0fb-4b0c-b02d-e4f93ef87445.jpg?1783939841",
    releaseDate = "2013-09-06",
    rarity = Rarity.RARE,
)
