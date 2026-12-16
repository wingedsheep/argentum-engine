package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Skizzik Surger
 * {4}{R}{R}
 * Creature — Elemental
 * 6/4
 * Haste
 * Echo—Sacrifice two lands.
 */
val SkizzikSurger = card("Skizzik Surger") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 4
    oracleText = "Haste\n" +
        "Echo—Sacrifice two lands. (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)"

    keywords(Keyword.HASTE)
    echo(Costs.pay.Sacrifice(GameObjectFilter.Land, count = 2))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "120"
        artist = "Lucio Parrillo"
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b232c36-bff1-4f5e-98a6-ce6a98591aa6.jpg?1783943101"
    }
}
