package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Emerald Oryx
 * {3}{G}
 * Creature — Antelope
 * 2/3
 * Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)
 */
val EmeraldOryx = card("Emerald Oryx") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Antelope"
    power = 2
    toughness = 3
    oracleText = "Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)"

    keywords(Keyword.FORESTWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "179"
        artist = "Daren Bader"
        flavorText = "After the oryx dies, its flesh returns to the earth, but its emerald bones remain as a tribute to the forest."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10bf14b5-31d0-42e3-a319-2622b489f7c4.jpg"
    }
}
