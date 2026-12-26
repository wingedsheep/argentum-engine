package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CopperLeafAngel = card("Copper-Leaf Angel") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Angel"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{T}, Sacrifice X lands: Put X +1/+1 counters on this creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificePermanents(GameObjectFilter.Land, minCount = 0))
        effect = Effects.AddDynamicCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.xValue(), EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Christopher Moeller"
        flavorText = "\"When Serra made angels, people called her a goddess. My angels are far superior to hers.\"\n—Latulla, Keldon overseer"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7be413dd-d6e0-4bd3-8c14-4dbe44e8ee41.jpg?1783945767"
    }
}
