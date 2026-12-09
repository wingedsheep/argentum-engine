package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Rendclaw Trow
 * {2}{B/G}
 * Creature — Troll
 * 2/2
 * Wither
 * Persist
 */
val RendclawTrow = card("Rendclaw Trow") {
    manaCost = "{2}{B/G}"
    colorIdentity = "BG"
    typeLine = "Creature — Troll"
    power = 2
    toughness = 2
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.WITHER, Keyword.PERSIST)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc293a4b-abd6-47b6-99d1-578bc22580de.jpg"
    }
}
