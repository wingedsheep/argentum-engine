package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Glissa's Courier
 * {1}{G}{G}
 * Creature — Phyrexian Horror
 * 2/3
 * Mountainwalk
 */
val GlissasCourier = card("Glissa's Courier") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Horror"
    power = 2
    toughness = 3
    oracleText = "Mountainwalk (This creature can't be blocked as long as defending player controls a Mountain.)"

    keywords(Keyword.MOUNTAINWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Dave Kendall"
        flavorText = "\"So, the survivors from Oxid Ridge are on the move. Let them come and witness predation in its purest form.\"\n—Glissa"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45da44df-a83a-4974-bc22-5243dcda7cbd.jpg"
    }
}
