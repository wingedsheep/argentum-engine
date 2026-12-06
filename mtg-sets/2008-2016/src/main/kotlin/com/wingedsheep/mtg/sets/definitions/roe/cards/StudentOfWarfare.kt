package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Student of Warfare
 * {W}
 * Creature — Human Knight
 * 1/1
 *
 * Level up {W} ({W}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 2-6 — 3/3, First strike
 * LEVEL 7+ — 4/4, Double strike
 */
val StudentOfWarfare = card("Student of Warfare") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "Level up {W} ({W}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 2-6\n3/3\nFirst strike\nLEVEL 7+\n4/4\nDouble strike"
    power = 1
    toughness = 1

    levelUp("{W}")
    levelStriation(2, 6, power = 3, toughness = 3) { keywords(Keyword.FIRST_STRIKE) }
    levelStriation(7, power = 4, toughness = 4) { keywords(Keyword.DOUBLE_STRIKE) }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Volkan Baǵa"
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9f4df9be-324b-458a-9379-ab4aa437a6d2.jpg?1783942002"
    }
}
