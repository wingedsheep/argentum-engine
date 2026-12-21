package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity

/**
 * Flamecore Elemental — Time Spiral #154
 * {2}{R}{R}
 * Creature — Elemental
 * 5/4
 * Echo {2}{R}{R}
 */
val FlamecoreElemental = card("Flamecore Elemental") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 5
    toughness = 4
    oracleText = "Echo {2}{R}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    echo(ManaCost.parse("{2}{R}{R}"))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "154"
        artist = "Dave Dorman"
        flavorText = "To a fire elemental, fools and fuels are one and the same."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/940bfe4f-bc18-4506-b6f4-13d339fd3e55.jpg?1783943222"
    }
}
