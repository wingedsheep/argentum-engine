package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.TimingRule

val RotatingFireplace = card("Rotating Fireplace") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "This artifact enters tapped with a time counter on it.\n" +
        "{T}: Add an amount of {C} equal to the number of time counters on this artifact.\n" +
        "{4}, {T}: Time travel. Activate only as a sorcery. (For each suspended card you own and each " +
        "permanent you control with a time counter on it, you may add or remove a time counter.)"

    replacementEffect(EntersTapped())

    replacementEffect(EntersWithCounters(counterType = CounterType.TIME, count = 1))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(DynamicAmounts.countersOnSelf(CounterType.TIME))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.TimeTravel()
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Daniel Correia"
        imageUri = "https://cards.scryfall.io/normal/front/8/1/81a06389-7e2b-49f1-a4d2-bb8ea580057a.jpg?1783914614"
        ruling("2023-10-13", "Time counters are usually found on cards with suspend and vanishing, but may be found on other cards as well. Notably, Sagas use lore counters to track their progress, not time counters. You can't move a Saga's chapters forward and backward this way.")
        ruling("2023-10-13", "To time travel, look at each permanent you control with a time counter on it and each suspended card you own in exile with a time counter on it. For each of them, you choose whether you want to put a time counter on that card or permanent, remove a time counter from it, or do neither. Then those changes all happen simultaneously.")
    }
}
