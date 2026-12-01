package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Slash Panther
 * {4}{R/P}
 * Artifact Creature — Phyrexian Cat
 * 4/2
 * ({R/P} can be paid with either {R} or 2 life.)
 * Haste
 */
val SlashPanther = card("Slash Panther") {
    manaCost = "{4}{R/P}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Phyrexian Cat"
    power = 4
    toughness = 2
    oracleText = "({R/P} can be paid with either {R} or 2 life.)\n" +
        "Haste"

    keywords(Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f510946-34de-4c12-8998-f61887d1a0e1.jpg?1783941305"
    }
}
