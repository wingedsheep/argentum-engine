package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EssenceBottle = card("Essence Bottle") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Put an elixir counter on this artifact.\n" +
        "{T}, Remove all elixir counters from this artifact: You gain 2 life for each elixir counter " +
        "removed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Effects.AddCounters(CounterType.ELIXIR, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveAllCountersFromSelf(CounterType.ELIXIR))
        effect = Effects.GainLife(DynamicAmounts.countersRemovedAsCost() * 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "286"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e3c7760-04d8-424d-a097-df0ca8297837.jpg?1783946605"
    }
}
