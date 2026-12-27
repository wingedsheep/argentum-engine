package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FlyingDolphinFish = card("Flying Dolphin-Fish") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Whale Fish"
    power = 1
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "223"
        artist = "Daniel Romanovsky"
        flavorText = "Schools of dolphin-fish follow Fire Nation vessels, hoping to score an easy meal from broken nets."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccb61a51-cff6-4f88-ac17-f10852a27d06.jpg?1783904785"
    }
}
