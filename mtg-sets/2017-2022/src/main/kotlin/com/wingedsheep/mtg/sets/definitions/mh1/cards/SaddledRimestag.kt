package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SaddledRimestag = card("Saddled Rimestag") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Snow Creature — Elk"
    power = 2
    toughness = 2
    oracleText = "This creature gets +2/+2 as long as you had another creature enter the battlefield under your control this turn."

    staticAbility {
        condition = Conditions.CompareAmounts(
            DynamicAmounts.permanentsEnteredUnderControlThisTurn(GameObjectFilter.Creature, excludeSource = true),
            ComparisonOperator.GTE, 1
        )
        ability = ModifyStats(2, 2, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "177"
        artist = "Winona Nelson"
        flavorText = "Horns of hoarfrost grow every night, gleam at dawn, and melt by dusk."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a0e8491f-9c51-41c0-994e-d3f0f5f6a411.jpg?1783933093"
        ruling("2019-06-14", "Saddled Rimestag’s effect checks each turn whether it applies during that turn. It doesn’t check only during the turn it enters the battlefield.")
        ruling("2019-06-14", "Saddled Rimestag’s effect applies even if the other creature entered the battlefield under your control before Saddled Rimestag entered the battlefield, and it continues to apply even if that creature leaves the battlefield.")
        ruling("2019-06-14", "Saddled Rimestag doesn’t get more than +2/+2 if you had more than one other creature enter the battlefield under your control during a turn.")
    }
}
