package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val GemstoneMine = card("Gemstone Mine") {
    colorIdentity = ""
    typeLine = "Land"
    oracleText = "This land enters with three mining counters on it.\n" +
        "{T}, Remove a mining counter from this land: Add one mana of any color. If there are no mining " +
        "counters on this land, sacrifice it."

    replacementEffect(EntersWithCounters(counterType = CounterType.MINING, count = 3, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveCounterFromSelf(CounterType.MINING))
        effect = Effects.AddAnyColorMana() then Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.countersOnSelf(CounterType.MINING), ComparisonOperator.EQ, 0),
            SacrificeSelfEffect
        )
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "164"
        artist = "Brom"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09507f7f-c58f-4f57-b878-b39811a5b619.jpg?1783946709"
        ruling("2022-12-08", "If the last mining counter is removed from Gemstone Mine in some way other than activating its ability, Gemstone Mine won’t be sacrificed (and its ability can’t be activated).")
    }
}
