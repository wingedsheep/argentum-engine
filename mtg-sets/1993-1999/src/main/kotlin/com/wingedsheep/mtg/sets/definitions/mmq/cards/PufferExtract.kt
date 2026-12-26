package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PufferExtract = card("Puffer Extract") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}, {T}: Target creature you control gets +X/+X until end of turn. Destroy it at the beginning " +
        "of the next end step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.xValue(), t) then
            Effects.CreateDelayedTrigger(
                step = Step.END,
                watchedTarget = t,
                effect = Effects.Destroy(EffectTarget.TriggeringEntity)
            )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "310"
        artist = "Heather Hudson"
        flavorText = "The puffer's flesh is the deadliest in the sea—and therefore the most useful."
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83093cdf-0b12-419c-a748-21acf166e195.jpg?1783945910"
    }
}
