package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SandstoneNeedle = card("Sandstone Needle") {
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "This land enters tapped with two depletion counters on it.\n" +
        "{T}, Remove a depletion counter from this land: Add {R}{R}. If there are no depletion counters on " +
        "this land, sacrifice it."

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithCounters(counterType = CounterType.DEPLETION, count = 2, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.DEPLETION))
        effect = Effects.AddMana(Color.RED, 2) then Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.countersOnSelf(CounterType.DEPLETION), ComparisonOperator.EQ, 0),
            Effects.SacrificeTarget(EffectTarget.Self)
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "326"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82bc7c6b-2e3d-42d1-b2bb-b37b6f34d33b.jpg?1783945904"
    }
}
