package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Haruspex = card("Haruspex") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Tyranid"
    power = 2
    toughness = 2
    oracleText = "Rapacious Hunger — Whenever another creature dies, put a +1/+1 counter on this creature.\n" +
        "Devouring Monster — {T}, Remove X +1/+1 counters from this creature: Add X mana of any one color."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.RemoveXCounters(CounterType.PLUS_ONE_PLUS_ONE, self = true))
        effect = Effects.AddAnyColorMana(DynamicAmounts.countersRemovedAsCost())
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91★"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/7/1/7127218e-420a-4db5-b812-340f2558aab3.jpg?1783920878"
    }
}
