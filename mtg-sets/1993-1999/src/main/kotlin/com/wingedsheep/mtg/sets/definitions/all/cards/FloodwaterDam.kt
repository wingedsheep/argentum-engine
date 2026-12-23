package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FloodwaterDam = card("Floodwater Dam") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}{X}{1}, {T}: Tap X target lands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{X}{1}"), Costs.Tap)
        targets(TargetFilter.Land, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTarget(Effects.Tap(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "119"
        artist = "Randy Gallegos"
        flavorText = "Viscerid dams may be of living creatures as well as bones and mud."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d272c3cb-0b68-4693-abef-8a5375b2463e.jpg?1783947163"
    }
}
