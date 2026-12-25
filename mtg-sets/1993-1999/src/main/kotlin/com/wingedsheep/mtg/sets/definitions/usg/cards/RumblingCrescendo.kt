package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RumblingCrescendo = card("Rumbling Crescendo") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a verse counter on this enchantment.\n" +
        "{R}, Sacrifice this enchantment: Destroy up to X target lands, where X is the number of verse " +
        "counters on this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.SacrificeSelf)
        val chosen = targets(TargetFilter.Land, optional = true, dynamicMaxCount = DynamicAmounts.countersOn(EffectTarget.Self, CounterType.VERSE))
        effect = Effects.ForEachTargetOf(chosen, Effects.Destroy(EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "210"
        artist = "Lawrence Snelly"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/ddf267c2-c3d5-48ba-93af-dd0af133add3.jpg?1783946325"
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
