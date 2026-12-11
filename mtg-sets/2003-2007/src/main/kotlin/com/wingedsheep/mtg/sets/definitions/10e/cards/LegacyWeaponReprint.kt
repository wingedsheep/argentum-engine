package com.wingedsheep.mtg.sets.definitions.`10e`.cards

import com.wingedsheep.sdk.model.Printing
import com.wingedsheep.sdk.model.Rarity

/**
 * Legacy Weapon reprint in 10E.
 *
 * The canonical [com.wingedsheep.sdk.model.CardDefinition] (script, types) lives in
 * APC's `cards/` package (the card's earliest real printing). This file contributes only
 * the 10E-specific presentation row — set, collector number, art — picked up automatically
 * by `CardDiscovery.findPrintingsIn` and surfaced via the set's `printings`.
 */
val LegacyWeaponReprint = Printing(
    oracleId = "aa1a248d-2f76-4f15-b065-08f299af07b9",
    scryfallId = "ae2ef7bf-6e5b-40a0-8b25-478323b64bdc",
    name = "Legacy Weapon",
    setCode = "10E",
    collectorNumber = "330",
    artist = "Terese Nielsen",
    imageUri = "https://cards.scryfall.io/normal/front/a/e/ae2ef7bf-6e5b-40a0-8b25-478323b64bdc.jpg",
    releaseDate = "2007-07-13",
    rarity = Rarity.RARE,
)
