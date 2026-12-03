package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Koth's Courier
 * {1}{R}{R}
 * Creature — Human Rogue
 * 2/3
 * Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)
 */
val KothsCourier = card("Koth's Courier") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 3
    oracleText = "Forestwalk (This creature can't be blocked as long as defending player controls a Forest.)"

    keywords(Keyword.FORESTWALK)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Wayne Reynolds"
        flavorText = "Koth sent partisans into the Tangle to bring survivors to the safe haven of the tunnels below Kuldotha."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/978cc53c-c038-4442-bd46-e0b9e8cdd924.jpg"
    }
}
