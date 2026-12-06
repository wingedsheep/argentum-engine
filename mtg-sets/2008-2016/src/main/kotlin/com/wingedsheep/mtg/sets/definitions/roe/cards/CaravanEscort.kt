package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Caravan Escort
 * {W}
 * Creature — Human Knight
 * 1/1
 *
 * Level up {2} ({2}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-4 — 2/2
 * LEVEL 5+ — 5/5, First strike
 */
val CaravanEscort = card("Caravan Escort") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    oracleText = "Level up {2} ({2}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-4\n2/2\nLEVEL 5+\n5/5\nFirst strike"
    power = 1
    toughness = 1

    levelUp("{2}")
    levelStriation(1, 4, power = 2, toughness = 2)
    levelStriation(5, power = 5, toughness = 5) { keywords(Keyword.FIRST_STRIKE) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Goran Josic"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/8452b0b7-8157-4a3f-8bef-a34e322b9463.jpg?1783942010"
    }
}
