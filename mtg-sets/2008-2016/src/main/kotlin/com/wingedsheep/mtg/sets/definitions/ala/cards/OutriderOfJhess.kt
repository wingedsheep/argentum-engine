package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Outrider of Jhess — Shards of Alara #52 (canonical printing)
 * {3}{U} · Creature — Human Knight · 2/2
 *
 * Exalted
 */
val OutriderOfJhess = card("Outrider of Jhess") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Knight"
    oracleText = "Exalted (Whenever a creature you control attacks alone, that creature gets +1/+1 until end of turn.)"
    power = 2
    toughness = 2

    keywords(Keyword.EXALTED)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Alan Pollack"
        flavorText = "The island nation of Jhess is under constant siege from Valeron on the mainland. " +
            "Riders traverse the coastline, always on the lookout for sails or aven."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3b681c8-6d20-4e43-95f8-e83d34626145.jpg?1783942572"
    }
}
