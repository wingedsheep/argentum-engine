package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FireNationSoldier = card("Fire Nation Soldier") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 2
    oracleText = "Haste (This creature can attack and {T} as soon as it comes under your control.)"

    keywords(Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "238"
        artist = "Boell Oyino"
        flavorText = "Fire Nation soldiers spread like wildfire during the Hundred Year War."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58e59eba-3cf5-4ebe-8bc1-28568921650b.jpg?1783904779"
    }
}
