package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Eldrazi Monument reprint in Secret Lair Drop. Canonical [com.wingedsheep.sdk.model.CardDefinition]
 * lives in the Zendikar `cards/` package; this file contributes only presentation data.
 */
val EldraziMonumentReprint = Printing(
    oracleId = "c7ee1b21-d02e-49ef-95d6-d6dbf2f886ae",
    name = "Eldrazi Monument",
    setCode = "SLD",
    collectorNumber = "603",
    scryfallId = "72a63ff8-97ae-4ba2-a62b-4be10892a7a2",
    artist = "Cosmin Podar",
    imageUri = "https://cards.scryfall.io/normal/front/7/2/72a63ff8-97ae-4ba2-a62b-4be10892a7a2.jpg?1783926540",
    releaseDate = "2021-07-12",
    rarity = Rarity.MYTHIC,
)
