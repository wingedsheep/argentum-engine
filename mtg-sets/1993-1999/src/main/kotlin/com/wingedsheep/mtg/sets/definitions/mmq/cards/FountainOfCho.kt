package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FountainOfCho = card("Fountain of Cho") {
    colorIdentity = "W"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Put a storage counter on this land.\n" +
        "{T}, Remove any number of storage counters from this land: Add {W} for each storage counter " +
        "removed this way."

    replacementEffect(EntersTapped())

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddCounters(CounterType.STORAGE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(counterType = CounterType.STORAGE, self = true))
        effect = Effects.AddMana(Color.WHITE, DynamicAmounts.xValue())
        manaAbility = true
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "317"
        artist = "Scott Hampton"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/41f352c3-4b63-4174-b2b4-6c19fb8c06ff.jpg?1783945908"
    }
}
