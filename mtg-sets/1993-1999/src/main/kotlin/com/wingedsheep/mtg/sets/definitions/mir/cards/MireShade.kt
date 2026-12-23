package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MireShade = card("Mire Shade") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Shade"
    power = 1
    toughness = 1
    oracleText = "{B}, Sacrifice a Swamp: Put a +1/+1 counter on this creature. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Swamp")))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Randy Gallegos"
        flavorText = "\"We realized the bog had not given up a soul but had come to claim a new one.\"\n—Scout Ekemet, final journal"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/120822b8-02ae-411f-bda5-a774c21db66c.jpg?1783947090"
    }
}
