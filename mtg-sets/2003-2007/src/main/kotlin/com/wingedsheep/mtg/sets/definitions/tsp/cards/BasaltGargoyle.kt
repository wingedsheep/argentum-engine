package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Basalt Gargoyle — Time Spiral #145
 * {2}{R}
 * Creature — Gargoyle
 * 3/2
 * Flying
 * Echo {2}{R}
 * {R}: This creature gets +0/+1 until end of turn.
 */
val BasaltGargoyle = card("Basalt Gargoyle") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Gargoyle"
    power = 3
    toughness = 2
    oracleText = "Flying\n" +
        "Echo {2}{R} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "{R}: This creature gets +0/+1 until end of turn."

    keywords(Keyword.FLYING)

    echo(ManaCost.parse("{2}{R}"))

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "Clint Langley"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f34945e1-b982-48a0-8c03-9b97c13cc73d.jpg?1783943224"
    }
}
