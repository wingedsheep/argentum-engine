package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Ikiral Outrider
 * {1}{W}
 * Creature — Human Soldier
 * 1/2
 *
 * Level up {4} ({4}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-3 — 2/6, Vigilance
 * LEVEL 4+ — 3/10, Vigilance
 */
val IkiralOutrider = card("Ikiral Outrider") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "Level up {4} ({4}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-3\n2/6\nVigilance\nLEVEL 4+\n3/10\nVigilance"
    power = 1
    toughness = 2

    levelUp("{4}")
    levelStriation(1, 3, power = 2, toughness = 6) { keywords(Keyword.VIGILANCE) }
    levelStriation(4, power = 3, toughness = 10) { keywords(Keyword.VIGILANCE) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27"
        artist = "Kekai Kotaki"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e1532b1-6f3b-48d3-ada9-ec395e842b96.jpg?1783942007"
    }
}
