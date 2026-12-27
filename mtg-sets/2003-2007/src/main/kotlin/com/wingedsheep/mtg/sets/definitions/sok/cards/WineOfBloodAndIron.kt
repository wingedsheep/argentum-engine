package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WineOfBloodAndIron = card("Wine of Blood and Iron") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}: Target creature gets +X/+0 until end of turn, where X is its power. Sacrifice this artifact at the beginning of the next end step."

    activatedAbility {
        cost = Costs.Mana("{4}")
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.powerOf(t), DynamicAmounts.fixed(0), t) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.SacrificeTarget(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "161"
        artist = "Luca Zontini"
        flavorText = "Godo never revealed what went into his special brew, but he always had more of it after great victories."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5f6f80dc-72a4-409b-bc92-69fa3885cd6d.jpg?1783944129"
    }
}
