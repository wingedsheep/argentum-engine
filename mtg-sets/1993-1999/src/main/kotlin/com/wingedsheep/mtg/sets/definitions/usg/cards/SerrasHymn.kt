package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SerrasHymn = card("Serra's Hymn") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a verse counter on this enchantment.\n" +
        "Sacrifice this enchantment: Prevent the next X damage that would be dealt this turn to any number " +
        "of targets, divided as you choose, where X is the number of verse counters on this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        xDefinedAs = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.VERSE)
        cost = Costs.SacrificeSelf
        targets(AnyTarget(
            minCount = 0, optional = true, unlimited = true,
            dynamicMaxCount = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.VERSE)
        ))
        effect = Effects.PreventDamage(amount = DynamicAmounts.xValue(), dividedAmongTargets = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "48"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74b8205a-608e-4274-a32c-802a7ce52d9c.jpg?1783946367"
        ruling("2004-10-04", "You count the number of counters, then divide up the prevention during the announcement of the ability. Each targeted creature receives the appropriate amount of damage prevention when the ability resolves.")
        ruling("2004-10-04", "You can activate the ability (choosing no targets) even if there are no verse counters on it. It doesn’t do anything useful if you do this.")
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
