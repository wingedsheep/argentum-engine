package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters

val EtchedOracle = card("Etched Oracle") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wizard"
    power = 0
    toughness = 0
    oracleText = "Sunburst (This creature enters with a +1/+1 counter on it for each color of mana spent to cast it.)\n" +
        "{1}, Remove four +1/+1 counters from this creature: Target player draws three cards."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.colorsOfManaSpent()))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, count = 4))
        val t = target(Targets.Player)
        effect = Effects.DrawCards(3, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7fcd005-9b54-42c1-8ce1-a20665d0fd8b.jpg?1783944381"
    }
}
