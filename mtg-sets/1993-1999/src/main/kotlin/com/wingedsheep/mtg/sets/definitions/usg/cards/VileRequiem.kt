package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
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
import com.wingedsheep.sdk.scripting.targets.TargetObject

val VileRequiem = card("Vile Requiem") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, you may put a verse counter on this enchantment.\n" +
        "{1}{B}, Sacrifice this enchantment: Destroy up to X target nonblack creatures, where X is the " +
        "number of verse counters on this enchantment. They can't be regenerated."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.VERSE, 1, EffectTarget.Self))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.SacrificeSelf)
        target = TargetObject(
            optional = true,
            filter = TargetFilter.Creature.notColor(Color.BLACK),
            dynamicMaxCount = DynamicAmounts.lastKnownSourceCounters(CounterType.VERSE)
        )
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0), noRegenerate = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2be44b37-2383-4bf4-ba30-d8d4e2cb8939.jpg?1783946335"
        ruling("2004-10-04", "Adding a counter is optional. If you forget to add one during your upkeep, you cannot back up and add one later.")
    }
}
