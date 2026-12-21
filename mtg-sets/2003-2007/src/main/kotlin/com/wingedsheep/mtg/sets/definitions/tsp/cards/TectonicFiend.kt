package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Tectonic Fiend — Time Spiral #181
 * {4}{R}{R}
 * Creature — Elemental
 * 7/7
 * Echo {4}{R}{R}
 * This creature attacks each combat if able.
 */
val TectonicFiend = card("Tectonic Fiend") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 7
    toughness = 7
    oracleText = "Echo {4}{R}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "This creature attacks each combat if able."

    echo(ManaCost.parse("{4}{R}{R}"))

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "181"
        artist = "Mark Tedin"
        flavorText = "The barbarians of Pardia are long dead, but its mountains still smolder with rage."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c8aaf09-312f-4c82-9e0a-bd797e7f26c3.jpg?1783943215"
    }
}
