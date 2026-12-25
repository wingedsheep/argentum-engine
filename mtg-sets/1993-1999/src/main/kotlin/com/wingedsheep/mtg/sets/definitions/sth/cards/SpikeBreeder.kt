package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SpikeBreeder = card("Spike Breeder") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spike"
    power = 0
    toughness = 0
    oracleText = "This creature enters with three +1/+1 counters on it.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Put a +1/+1 counter on target creature.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Create a 1/1 green Spike creature token."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 3, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        effect = Effects.CreateToken(1, 1, setOf(Color.GREEN), setOf("Spike"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Adam Rex"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7e11ef7-18a9-4ab1-981e-b337b1488ebd.jpg?1783946548"
    }
}
