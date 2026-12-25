package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val AIMBot = card("A.I.M. Bot") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Robot Villain"
    power = 2
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "529"
        artist = "Bartek Fedyczak"
        flavorText = "\"Thank you for visiting the Advanced Idea Mechanics laboratory. You will now be eradicated. Goodbye!\""
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52b09b2a-8876-4b7d-97bd-2f46fd96849a.jpg?1783903104"
    }
}
