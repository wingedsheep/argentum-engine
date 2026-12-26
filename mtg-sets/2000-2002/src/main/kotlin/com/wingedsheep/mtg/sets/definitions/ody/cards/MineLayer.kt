package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MineLayer = card("Mine Layer") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 1
    toughness = 1
    oracleText = "{1}{R}, {T}: Put a mine counter on target land.\n" +
        "Whenever a land with a mine counter on it becomes tapped, destroy it.\n" +
        "When this creature leaves the battlefield, remove all mine counters from all lands."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val t = target(TargetFilter.Land)
        effect = Effects.AddCounters(CounterType.MINE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.withCounter(CounterType.MINE)).becomesTapped()
        effect = Effects.Destroy(EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Land.withCounter(CounterType.MINE)),
            Effects.RemoveAllCountersOfType(CounterType.MINE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "205"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/497efda1-5013-45d2-b717-b0296218c42b.jpg?1783945228"
    }
}
