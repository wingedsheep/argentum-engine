package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WallOfRazors = card("Wall of Razors") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    power = 4
    toughness = 1
    oracleText = "Defender (This creature can't attack.)\n" +
        "First strike"

    keywords(Keyword.DEFENDER, Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Michael Sutfin"
        flavorText = "\"In this blessed structure let the very walls baptize themselves in the blood of intruders.\"\n—Stronghold architect, journal"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0bb37bcd-0bbd-4f3f-9623-803885750344.jpg?1783946552"
    }
}
