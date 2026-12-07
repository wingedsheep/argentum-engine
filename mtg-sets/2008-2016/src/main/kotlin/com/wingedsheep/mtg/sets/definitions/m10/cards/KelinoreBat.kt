package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Kelinore Bat
 * {2}{B}
 * Creature — Bat
 * 2/1
 * Flying
 */
val KelinoreBat = card("Kelinore Bat") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bat"
    power = 2
    toughness = 1
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Dave Kendall"
        flavorText = "The nesting bats of Kelinore sleep soundly while the sun passes, nestled among their grisly collections."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/542b3ec9-7800-4dea-bf39-b51a11b58339.jpg"
    }
}
