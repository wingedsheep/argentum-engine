package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MercadianBazaar = card("Mercadian Bazaar") {
    colorIdentity = "R"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Put a storage counter on this land.\n" +
        "{T}, Remove any number of storage counters from this land: Add {R} for each storage counter " +
        "removed this way."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddCounters(CounterType.STORAGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(counterType = CounterType.STORAGE, self = true))
        effect = Effects.AddMana(Color.RED, DynamicAmounts.xValue())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "321"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6f787cb6-78cb-4baa-a9cf-cee8b7d8d6b1.jpg?1783945907"
    }
}
