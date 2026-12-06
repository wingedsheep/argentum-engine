package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Hellkite Charger reprints in CMM — #232 and #540. Canonical CardDefinition lives in its earliest set (ZEN).
 */
val HellkiteChargerReprint = Printing(
    oracleId = "d4f28a4b-d821-4132-bdec-4c528318f8e2",
    name = "Hellkite Charger",
    setCode = "CMM",
    collectorNumber = "232",
    scryfallId = "6836c646-83ff-4bf8-96dd-4cbdd6c7e861",
    artist = "Jaime Jones",
    imageUri = "https://cards.scryfall.io/normal/front/6/8/6836c646-83ff-4bf8-96dd-4cbdd6c7e861.jpg?1783915650",
    releaseDate = "2023-08-04",
    rarity = Rarity.RARE,
)

val HellkiteChargerEtchedReprint = Printing(
    oracleId = "d4f28a4b-d821-4132-bdec-4c528318f8e2",
    name = "Hellkite Charger",
    setCode = "CMM",
    collectorNumber = "540",
    scryfallId = "95300918-0273-4066-9a58-38ca77fc8b5a",
    artist = "Jaime Jones",
    imageUri = "https://cards.scryfall.io/normal/front/9/5/95300918-0273-4066-9a58-38ca77fc8b5a.jpg?1783915547",
    releaseDate = "2023-08-04",
    rarity = Rarity.RARE,
)
