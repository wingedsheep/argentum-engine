package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

val PouncingJaguar = card("Pouncing Jaguar") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat"
    power = 2
    toughness = 2
    oracleText = "Echo {G} (At the beginning of your upkeep, if this came under your control since the beginning of " +
        "your last upkeep, sacrifice it unless you pay its echo cost.)"

    echo(ManaCost.parse("{G}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "269"
        artist = "Daren Bader"
        flavorText = "One pounce, she's hungry—you die quickly. Two, she's teaching her cubs—you're in for a long day."
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d35ac6e5-3e46-4290-9683-51d6f54e4edf.jpg?1783946312"
    }
}
