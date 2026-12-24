package com.wingedsheep.mtg.sets.definitions.tmp.cards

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

val TortureChamber = card("Torture Chamber") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, put a pain counter on this artifact.\n" +
        "At the beginning of your end step, this artifact deals damage to you equal to the number of pain " +
        "counters on it.\n" +
        "{1}, {T}, Remove all pain counters from this artifact: It deals damage to target creature equal " +
        "to the number of pain counters removed this way."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.PAIN, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.PAIN), EffectTarget.Controller)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.RemoveAllCountersFromSelf(CounterType.PAIN))
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.countersRemovedAsCost(), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "313"
        artist = "Thomas Gianni"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/5648158d-38d4-4167-8af5-ee5d7d6fd7cb.jpg?1783946599"
    }
}
