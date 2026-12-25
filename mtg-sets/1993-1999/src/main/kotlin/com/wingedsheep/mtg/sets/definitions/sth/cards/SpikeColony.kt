package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpikeColony = card("Spike Colony") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spike"
    power = 0
    toughness = 0
    oracleText = "This creature enters with four +1/+1 counters on it.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Put a +1/+1 counter on target creature."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/a/6/a6ea4703-8521-4576-8405-4b923e0a9522.jpg?1783946548"
    }
}
