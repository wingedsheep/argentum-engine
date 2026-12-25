package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ripple
import com.wingedsheep.sdk.model.Rarity

/**
 * Surging Sentinels
 * {2}{W}
 * Creature — Human Soldier
 * 2/1
 *
 * First strike
 * Ripple 4
 */
val SurgingSentinels = card("Surging Sentinels") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    oracleText = "First strike\n" +
        "Ripple 4 (When you cast this spell, you may reveal the top four cards of your library. " +
        "You may cast spells with the same name as this spell from among those cards without paying their " +
        "mana costs. Put the rest on the bottom of your library.)"
    power = 2
    toughness = 1

    keywords(Keyword.FIRST_STRIKE)
    ripple(4)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/264d120a-d7e2-4b9e-ac85-c66e976c577b.jpg?1783943366"
    }
}
