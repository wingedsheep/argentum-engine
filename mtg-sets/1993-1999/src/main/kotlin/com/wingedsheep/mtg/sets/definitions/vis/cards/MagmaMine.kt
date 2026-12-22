package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagmaMine = card("Magma Mine") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{4}: Put a pressure counter on this artifact.\n" +
        "{T}, Sacrifice this artifact: It deals damage equal to the number of pressure counters on it to " +
        "any target."

    activatedAbility {
        cost = Costs.Mana("{4}")
        effect = Effects.AddCounters(CounterType.PRESSURE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.SacrificeSelf)
        val anyTarget = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.PRESSURE), anyTarget)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "149"
        artist = "Ron Spencer"
        flavorText = "BOOM!"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aecc3df-7ce6-419c-b3d6-60fc28bfe941.jpg?1783946974"
    }
}
