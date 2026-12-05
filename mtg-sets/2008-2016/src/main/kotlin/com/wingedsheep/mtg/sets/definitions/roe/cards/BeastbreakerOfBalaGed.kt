package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Beastbreaker of Bala Ged
 * {1}{G}
 * Creature — Human Warrior
 * 2/2
 *
 * Level up {2}{G} ({2}{G}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-3 — 4/4
 * LEVEL 4+ — 6/6, Trample
 */
val BeastbreakerOfBalaGed = card("Beastbreaker of Bala Ged") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Warrior"
    oracleText = "Level up {2}{G} ({2}{G}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-3\n4/4\nLEVEL 4+\n6/6\nTrample"
    power = 2
    toughness = 2

    levelUp("{2}{G}")
    levelStriation(1, 3, power = 4, toughness = 4)
    levelStriation(4, power = 6, toughness = 6) { keywords(Keyword.TRAMPLE) }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "178"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/b/2/b24c2406-ba46-428b-9d5c-38954818edc0.jpg?1783941967"
    }
}
