package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Porcelain Legionnaire
 * {2}{W/P}
 * Artifact Creature — Phyrexian Soldier
 * 3/1
 * ({W/P} can be paid with either {W} or 2 life.)
 * First strike
 */
val PorcelainLegionnaire = card("Porcelain Legionnaire") {
    manaCost = "{2}{W/P}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Phyrexian Soldier"
    power = 3
    toughness = 1
    oracleText = "({W/P} can be paid with either {W} or 2 life.)\n" +
        "First strike"

    keywords(Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/2616aa0e-8413-4e63-877c-bffd5263f552.jpg?1783941324"
    }
}
