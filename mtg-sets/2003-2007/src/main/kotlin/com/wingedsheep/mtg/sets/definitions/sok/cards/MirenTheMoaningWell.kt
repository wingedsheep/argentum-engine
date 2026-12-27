package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val MirenTheMoaningWell = card("Miren, the Moaning Well") {
    colorIdentity = ""
    typeLine = "Legendary Land"
    oracleText = "{T}: Add {C}.\n" +
        "{3}, {T}, Sacrifice a creature: You gain life equal to the sacrificed creature's toughness."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.GainLife(DynamicAmounts.sacrificedToughness())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "163"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53d414f0-15ae-446b-a8d7-56c1b502740c.jpg?1783944127"
    }
}
