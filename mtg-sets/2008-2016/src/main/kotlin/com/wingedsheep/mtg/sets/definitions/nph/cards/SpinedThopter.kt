package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Spined Thopter
 * {2}{U/P}
 * Artifact Creature — Phyrexian Thopter
 * 2/1
 * ({U/P} can be paid with either {U} or 2 life.)
 * Flying
 */
val SpinedThopter = card("Spined Thopter") {
    manaCost = "{2}{U/P}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Phyrexian Thopter"
    power = 2
    toughness = 1
    oracleText = "({U/P} can be paid with either {U} or 2 life.)\n" +
        "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Pete Venters"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd27f71a-cd22-4b5e-9536-3e160111875a.jpg?1783941317"
    }
}
