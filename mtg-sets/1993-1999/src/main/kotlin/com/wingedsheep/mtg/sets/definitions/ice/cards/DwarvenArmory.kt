package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DwarvenArmory = card("Dwarven Armory") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{2}, Sacrifice a land: Put a +2/+2 counter on target creature. Activate only during any upkeep step."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Sacrifice(GameObjectFilter.Land))
        val creature = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.PLUS_TWO_PLUS_TWO, 1, creature)
        restrictions = listOf(ActivationRestriction.DuringStep(Step.UPKEEP))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "182"
        artist = "Richard Thomas"
        flavorText = "\"Few of us left, now. Confounded Yeti have opened all the vents. We'd best hide here with the weapons.\"\n—Perena Deepcutter, Dwarven Armorer"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d14a430-6e08-40cf-970a-cae84bba6ef7.jpg?1783947490"
        ruling("2004-10-04", "The ability can be activated during your opponent’s upkeep as well as your own. The upkeep restriction is there to avoid its use during combat.")
    }
}
