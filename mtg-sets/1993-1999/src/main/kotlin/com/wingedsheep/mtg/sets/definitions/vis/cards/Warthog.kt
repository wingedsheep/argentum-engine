package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Warthog = card("Warthog") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Boar"
    power = 3
    toughness = 2
    oracleText = "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)"

    keywords(Keyword.SWAMPWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "124"
        artist = "Steve White"
        flavorText = "\"Too much work—it takes a long time to break them in, and more than a few recruits.\"\n—Grebog, goblin swine-rider"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd2510b8-52d6-4d2e-89a5-31b27b732dd8.jpg?1783946979"
    }
}
