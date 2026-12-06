package com.wingedsheep.mtg.sets.definitions.ddp.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Emrakul's Hatcher reprint in Duel Decks: Zendikar vs. Eldrazi. The canonical
 * [com.wingedsheep.sdk.model.CardDefinition] lives in the Rise of the Eldrazi (`roe`) `cards/`
 * package; this file contributes only per-printing presentation data.
 */
val EmrakulsHatcherReprint = Printing(
    oracleId = "1ee811fb-c25d-4cf5-b396-539c36e8f90f",
    name = "Emrakul's Hatcher",
    setCode = "DDP",
    collectorNumber = "59",
    scryfallId = "35fab29d-1bcc-4ba0-90bf-427d95bf6699",
    artist = "Jaime Jones",
    imageUri = "https://cards.scryfall.io/normal/front/3/5/35fab29d-1bcc-4ba0-90bf-427d95bf6699.jpg?1783938240",
    releaseDate = "2015-08-28",
    rarity = Rarity.COMMON,
)
