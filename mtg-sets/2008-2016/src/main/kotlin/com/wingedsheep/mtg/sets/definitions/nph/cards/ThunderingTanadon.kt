package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Thundering Tanadon
 * {4}{G/P}{G/P}
 * Artifact Creature — Phyrexian Beast
 * 5/4
 * ({G/P} can be paid with either {G} or 2 life.)
 * Trample
 */
val ThunderingTanadon = card("Thundering Tanadon") {
    manaCost = "{4}{G/P}{G/P}"
    colorIdentity = "G"
    typeLine = "Artifact Creature — Phyrexian Beast"
    power = 5
    toughness = 4
    oracleText = "({G/P} can be paid with either {G} or 2 life.)\n" +
        "Trample"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2fab443-0f4b-45ea-8a6d-435b93803409.jpg?1783941299"
    }
}
