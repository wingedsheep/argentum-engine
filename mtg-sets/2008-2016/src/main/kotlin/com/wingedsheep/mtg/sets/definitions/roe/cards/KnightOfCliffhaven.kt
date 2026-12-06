package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Knight of Cliffhaven
 * {1}{W}
 * Creature — Kor Knight
 * 2/2
 *
 * Level up {3} ({3}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-3 — 2/3, Flying
 * LEVEL 4+ — 4/4, Flying, vigilance
 */
val KnightOfCliffhaven = card("Knight of Cliffhaven") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Knight"
    oracleText = "Level up {3} ({3}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-3\n2/3\nFlying\nLEVEL 4+\n4/4\nFlying, vigilance"
    power = 2
    toughness = 2

    levelUp("{3}")
    levelStriation(1, 3, power = 2, toughness = 3) { keywords(Keyword.FLYING) }
    levelStriation(4, power = 4, toughness = 4) { keywords(Keyword.FLYING, Keyword.VIGILANCE) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e8332e9-7b02-4d58-b081-11004e690524.jpg?1783942007"
    }
}
