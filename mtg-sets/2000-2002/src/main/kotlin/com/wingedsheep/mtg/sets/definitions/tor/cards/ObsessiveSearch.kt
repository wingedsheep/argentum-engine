package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity

/**
 * Obsessive Search — Torment #43
 * {U} · Instant
 *
 * Draw a card.
 * Madness {U}
 */
val ObsessiveSearch = card("Obsessive Search") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Draw a card.\n" +
        "Madness {U} (If you discard this card, discard it into exile. When you do, cast it for " +
        "its madness cost or put it into your graveyard.)"

    spell {
        effect = Effects.DrawCards(1)
    }

    madness("{U}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "43"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79977d84-7a20-47ef-930f-0ce7a5eff88e.jpg?1783945161"
    }
}
