package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val FirstFamily = card("First Family") {
    manaCost = "{2}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Instant"
    oracleText = "You draw X cards and gain X life, where X is the number of colors among permanents you control " +
        "and spells you've cast this turn."

    spell {
        val colors = Color.entries.map { color ->
            val matching = GameObjectFilter.Any.withColor(color)
            DynamicAmounts.conditional(
                Conditions.Any(Conditions.YouControl(GameObjectFilter.Permanent.withColor(color)), Conditions.YouCastSpellsThisTurn(1, matching)),
                1, 0
            )
        }.reduce { a, b -> DynamicAmount.Add(a, b) }
        effect = Effects.DrawCards(colors) then Effects.GainLife(colors)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Viktor Fetsch"
        flavorText = "\"Matchstick, you're on toast. Suzie's got the waffles. Stretch, keep that OJ coming. The kids and I will stand here and look pretty.\"\n—The Thing, Ben Grimm"
        imageUri = "https://cards.scryfall.io/normal/front/9/6/96679821-f850-4de1-b5f9-21e0681647ee.jpg?1783903271"
    }
}
