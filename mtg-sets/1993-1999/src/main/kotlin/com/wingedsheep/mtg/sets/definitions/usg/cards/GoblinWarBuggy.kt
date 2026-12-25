package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val GoblinWarBuggy = card("Goblin War Buggy") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "Haste\n" +
        "Echo {1}{R} (At the beginning of your upkeep, if this came under your control since the beginning " +
        "of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.HASTE)

    echo(ManaCost.parse("{1}{R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "196"
        artist = "DiTerlizzi"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2d0fc9e-fb6b-4a00-b422-32565f7ce454.jpg?1783946329"
    }
}
