package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ZhaoTheSeethingFlame = card("Zhao, the Seething Flame") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Soldier"
    power = 5
    toughness = 5
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)"

    keywords(Keyword.MENACE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "245"
        artist = "Rafater"
        flavorText = "\"Stand and fight, Avatar!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3fa493e-b58a-4b77-88e8-b8890eefb2b7.jpg?1783904775"
    }
}
