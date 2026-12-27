package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Angel of Retribution
 * {6}{W}
 * Creature — Angel
 * 5/5
 * Flying, first strike
 */
val AngelOfRetribution = card("Angel of Retribution") {
    manaCost = "{6}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    oracleText = "Flying, first strike"
    power = 5
    toughness = 5
    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "rk post"
        flavorText = "Bitter vengeance never glowed so bright nor sang so sweet."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f3215ba-e492-4cfd-aa16-0da4818eed1b.jpg"
    }
}
