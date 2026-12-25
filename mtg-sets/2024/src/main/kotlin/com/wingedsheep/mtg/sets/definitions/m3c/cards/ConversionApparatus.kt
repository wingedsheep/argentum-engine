package com.wingedsheep.mtg.sets.definitions.m3c.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val ConversionApparatus = card("Conversion Apparatus") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add {C}.\n" +
        "{3}, {T}: You get {E}{E}{E} (three energy counters).\n" +
        "{T}, Pay {E}{E}{E}: Add three mana in any combination of colors."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.GetEnergy(3)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.PayPlayerCounters(CounterType.ENERGY, 3))
        effect = Effects.AddManaInAnyCombination(3)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Alayna Danner"
        flavorText = "\"The most useful objects really ought to be the most beautiful.\"\n—Saheeli"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79193ac5-bb36-4055-bb94-d7bc0ed2760b.jpg?1783911415"
    }
}
