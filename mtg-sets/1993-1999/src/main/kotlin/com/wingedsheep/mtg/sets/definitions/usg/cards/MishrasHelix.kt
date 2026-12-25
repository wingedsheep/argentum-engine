package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MishrasHelix = card("Mishra's Helix") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Tap X target lands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val chosen = targets(TargetFilter.Land, exactly = DynamicAmounts.xValue())
        effect = Effects.ForEachTargetOf(chosen, Effects.Tap(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "302"
        artist = "Berry"
        flavorText = "The helix was the finest example of Mishra's campaign strategy: if he couldn't have Argoth, no one could."
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c62507f-465d-45e9-96bf-06671d19e79e.jpg?1783946305"
        ruling("2004-10-04", "You can target already tapped lands.")
    }
}
