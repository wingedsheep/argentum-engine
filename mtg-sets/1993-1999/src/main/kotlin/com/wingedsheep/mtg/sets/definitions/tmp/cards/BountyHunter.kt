package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val BountyHunter = card("Bounty Hunter") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Archer Minion"
    power = 2
    toughness = 2
    oracleText = "{T}: Put a bounty counter on target nonblack creature.\n" +
        "{T}: Destroy target creature with a bounty counter on it."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.notColor(Color.BLACK))
        effect = Effects.AddCounters(CounterType.BOUNTY, 1, t)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature.withCounter(CounterType.BOUNTY))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Brian Snõddy"
        flavorText = "\"Once they've marked you,\" Starke said, \"the world is made of glass.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98319fd3-0aad-4fc3-bb83-3c027d0ed652.jpg?1783946646"
    }
}
