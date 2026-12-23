package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/** The land animation prints no duration, so it lasts as long as the land stays on the battlefield. */
val SpikeTiller = card("Spike Tiller") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spike"
    power = 0
    toughness = 0
    oracleText = "This creature enters with three +1/+1 counters on it.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Put a +1/+1 counter on target creature.\n" +
        "{2}, Remove a +1/+1 counter from this creature: Target land becomes a 2/2 creature that's still a land. " +
        "Put a +1/+1 counter on it."

    replacementEffect(EntersWithCounters(count = 3, selfOnly = true))

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
        description = "{2}, Remove a +1/+1 counter from this creature: Put a +1/+1 counter on target creature."
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{2}"),
            Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        )
        val land = target(TargetFilter.Land)
        effect = Effects.AnimateLand(land, power = 2, toughness = 2, duration = Duration.Permanent) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, land)
        description = "{2}, Remove a +1/+1 counter from this creature: Target land becomes a 2/2 creature " +
            "that's still a land. Put a +1/+1 counter on it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "218"
        artist = "Tony Szczudlo"
        imageUri = "https://cards.scryfall.io/normal/front/c/a/caf3643a-502f-4736-8063-5b567bdfbcc4.jpg?1783943207"
        ruling(
            "2008-08-01",
            "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, " +
                "only if its controller has continuously controlled that permanent since the beginning of their most " +
                "recent turn. It doesn't matter how long the permanent has been a creature."
        )
    }
}
