package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Halimar Wavewatch
 * {1}{U}
 * Creature — Merfolk Soldier
 * 0/3
 *
 * Level up {2} ({2}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-4 — 0/6
 * LEVEL 5+ — 6/6, Islandwalk
 */
val HalimarWavewatch = card("Halimar Wavewatch") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Soldier"
    oracleText = "Level up {2} ({2}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-4\n0/6\nLEVEL 5+\n6/6\nIslandwalk (This creature can't be blocked as long as defending player controls an Island.)"
    power = 0
    toughness = 3

    levelUp("{2}")
    levelStriation(1, 4, power = 0, toughness = 6)
    levelStriation(5, power = 6, toughness = 6) { keywords(Keyword.ISLANDWALK) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0ff68d2f-6758-45ee-8109-4e8909f49de8.jpg?1783941995"
    }
}
