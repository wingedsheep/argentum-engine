package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unaryMinus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val InfusedArrows = card("Infused Arrows") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Sunburst (This artifact enters with a charge counter on it for each color of mana spent to cast " +
        "it.)\n" +
        "{T}, Remove X charge counters from this artifact: Target creature gets -X/-X until end of turn."

    keywords(Keyword.SUNBURST)

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(CounterType.CHARGE, self = true))
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(-DynamicAmounts.xValue(), -DynamicAmounts.xValue(), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Stephen Tappin"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f5fd2639-3c95-435d-8e94-cd4e4d069e3e.jpg?1783944379"
    }
}
