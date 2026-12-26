package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MagmaticCore = card("Magmatic Core") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your end step, this enchantment deals X damage divided as you choose among any number of target creatures, where X is the number of age counters on it."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        val x = DynamicAmounts.countersOnSelf(CounterType.AGE)
        // Each target is assigned at least 1 damage, so there can be at most X of them.
        targets(TargetFilter.Creature, minCount = 0, unlimited = true, dynamicMaxCount = x)
        effect = Effects.DividedDamage(minTargets = 0, dynamicTotal = x)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Matt Cavotta"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98db70f9-1feb-4932-97be-02db824eda70.jpg?1783943338"
    }
}
