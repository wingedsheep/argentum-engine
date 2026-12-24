package com.wingedsheep.mtg.sets.definitions.onc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VulshokFactory = card("Vulshok Factory") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Artifact"
    oracleText = "{T}: Add {R}. Put a charge counter on this artifact.\n" +
        "{2}{R}, {T}, Sacrifice this artifact: Create an X/X colorless Golem artifact creature token with " +
        "haste, where X is the number of charge counters on Vulshok Factory. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED) then Effects.AddCounters(CounterType.CHARGE, 1, EffectTarget.Self)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 1,
            creatureTypes = setOf("Golem"),
            keywords = setOf(Keyword.HASTE),
            artifactToken = true,
            dynamicPower = DynamicAmounts.lastKnownSourceCounters(CounterType.CHARGE),
            dynamicToughness = DynamicAmounts.lastKnownSourceCounters(CounterType.CHARGE),
            imageUri = "https://cards.scryfall.io/normal/front/6/2/621738c7-24f6-469e-9e44-8c80cd85ba08.jpg?1783918172"
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Cristi Balanescu"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1c40dd7-6839-49ae-9901-443fd5748877.jpg?1783918158"
    }
}
