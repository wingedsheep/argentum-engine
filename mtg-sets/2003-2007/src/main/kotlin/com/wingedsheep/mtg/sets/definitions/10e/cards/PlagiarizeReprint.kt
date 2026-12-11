package com.wingedsheep.mtg.sets.definitions.`10e`.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Plagiarize reprint in 10E.
 *
 * The canonical [com.wingedsheep.sdk.model.CardDefinition] (script, types, P/T) lives in
 * TOR's `cards/` package (the card's earliest real printing). This file contributes only
 * the 10E-specific presentation row — set, collector number, art — picked up automatically
 * by `CardDiscovery.findPrintingsIn` and surfaced via the set's `printings`.
 */
val PlagiarizeReprint = Printing(
    oracleId = "ba4f9450-d468-4686-9f48-00fa08c6ac52",
    name = "Plagiarize",
    setCode = "10E",
    collectorNumber = "97",
    artist = "Jeremy Jarvis",
    imageUri = "https://cards.scryfall.io/normal/front/d/5/d59ae2f8-1e19-495a-86a9-8391e1e14ac5.jpg",
    releaseDate = "2007-07-13",
    rarity = Rarity.RARE,
)
