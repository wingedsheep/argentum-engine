package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoltenHydra = card("Molten Hydra") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Hydra"
    power = 1
    toughness = 1
    oracleText = "{1}{R}{R}: Put a +1/+1 counter on this creature.\n" +
        "{T}, Remove all +1/+1 counters from this creature: It deals damage to any target equal to the " +
        "number of +1/+1 counters removed this way."

    activatedAbility {
        cost = Costs.Mana("{1}{R}{R}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveAllCountersFromSelf(CounterType.PLUS_ONE_PLUS_ONE))
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.countersRemovedAsCost(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Greg Staples"
        flavorText = "Keep off the glass.\n—Hydra warning sign"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95234b29-9ac8-4200-b42d-9653ba51b010.jpg?1783946234"
    }
}
