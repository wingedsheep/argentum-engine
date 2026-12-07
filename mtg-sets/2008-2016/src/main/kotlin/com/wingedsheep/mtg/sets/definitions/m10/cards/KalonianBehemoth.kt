package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Kalonian Behemoth
 * {5}{G}{G}
 * Creature — Beast
 * 9/9
 * Shroud (This creature can't be the target of spells or abilities.)
 */
val KalonianBehemoth = card("Kalonian Behemoth") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 9
    toughness = 9
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)"

    keywords(Keyword.SHROUD)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "188"
        artist = "Daarken"
        flavorText = "\"Do not fire upon it—it is bad luck. And a waste of arrows.\"\n" +
            "—Alera Benath, Kalonian ranger"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77064471-d0c1-4988-8c47-f767bf9635f3.jpg"
    }
}
