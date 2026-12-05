package com.wingedsheep.mtg.sets.definitions.ddp.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Hellion Eruption reprint in Duel Decks: Zendikar vs. Eldrazi. The canonical
 * [com.wingedsheep.sdk.model.CardDefinition] lives in the Rise of the Eldrazi (`roe`) `cards/`
 * package; this file contributes only per-printing presentation data.
 */
val HellionEruptionReprint = Printing(
    oracleId = "e1894a57-0faa-4e0d-8ab9-e4785f0457a4",
    name = "Hellion Eruption",
    setCode = "DDP",
    collectorNumber = "61",
    scryfallId = "31770e58-51f2-4942-b86c-cb1f089ad74e",
    artist = "Anthony Francisco",
    imageUri = "https://cards.scryfall.io/normal/front/3/1/31770e58-51f2-4942-b86c-cb1f089ad74e.jpg?1783938238",
    releaseDate = "2015-08-28",
    rarity = Rarity.RARE,
)
