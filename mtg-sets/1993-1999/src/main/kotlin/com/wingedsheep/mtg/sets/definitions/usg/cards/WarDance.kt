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

val WarDance = card("War Dance") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a verse counter on this enchantment.\n" +
        "Sacrifice this enchantment: Target creature gets +X/+X until end of turn, where X is the number " +
        "of verse counters on this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.lastKnownSourceCounters(CounterType.VERSE), DynamicAmounts.lastKnownSourceCounters(CounterType.VERSE), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "282"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/3/9/392b4acf-4548-47dd-be58-bdf4ca4ece7e.jpg?1783946308"
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
