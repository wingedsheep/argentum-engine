package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val GoblinPatrol = card("Goblin Patrol") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 1
    oracleText = "Echo {R} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)"

    echo(ManaCost.parse("{R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "193"
        artist = "Greg Staples"
        flavorText = "\"Take the sharp metal stick and make a lotta holes.\"\n—Jula, goblin raider"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0fcd8d3-f159-49a1-8dd9-582ae4a0adc3.jpg?1783946329"
    }
}
