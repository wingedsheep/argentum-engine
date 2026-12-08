package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Kresh the Bloodbraided reprint in New Capenna Commander. The canonical
 * [com.wingedsheep.sdk.model.CardDefinition] lives in Shards of Alara's `cards/` package; this
 * file contributes only the New Capenna Commander presentation row.
 */
val KreshTheBloodbraidedReprint = Printing(
    oracleId = "6343cf6f-b1e3-49ce-8933-8fe6c9dc83f3",
    name = "Kresh the Bloodbraided",
    setCode = "NCC",
    collectorNumber = "345",
    scryfallId = "8b4b3c5f-32ea-4208-86d4-bb86e3b8d7d5",
    artist = "Raymond Swanland",
    imageUri = "https://cards.scryfall.io/normal/front/8/b/8b4b3c5f-32ea-4208-86d4-bb86e3b8d7d5.jpg",
    releaseDate = "2022-04-29",
    rarity = Rarity.MYTHIC,
)
