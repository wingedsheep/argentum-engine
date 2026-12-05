package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Marsh Threader
 * {1}{W}
 * Creature — Kor Scout
 * 2/1
 * Swampwalk
 */
val MarshThreader = card("Marsh Threader") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kor Scout"
    power = 2
    toughness = 1
    oracleText = "Swampwalk (This creature can't be blocked as long as defending player controls a Swamp.)"

    keywords(Keyword.SWAMPWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "David Palumbo"
        flavorText = "\"Give me a sturdy rope over the advice of any so-called expert. " +
            "I can thread the dark wilds better than anyone.\""
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b0c439a-25e4-4ff7-8080-b3be59d5dbe6.jpg"
    }
}
