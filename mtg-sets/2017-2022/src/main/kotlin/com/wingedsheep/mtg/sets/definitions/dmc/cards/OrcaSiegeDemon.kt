package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.AnyTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OrcaSiegeDemon = card("Orca, Siege Demon") {
    manaCost = "{5}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Demon"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Whenever another creature dies, put a +1/+1 counter on Orca.\n" +
        "When Orca dies, it deals damage equal to its power divided as you choose among any number of " +
        "targets."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        target = AnyTarget(minCount = 0, unlimited = true, dynamicMaxCount = DynamicAmounts.sourcePower())
        effect = Effects.DividedDamage(dynamicTotal = DynamicAmounts.sourcePower(), minTargets = 0, maxTargets = Int.MAX_VALUE)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/8511fc1e-cff2-4d6c-b9c3-0a7f70ac3528.jpg?1783921463"
        ruling("2022-09-09", "If Orca, Siege Demon's last ability has multiple targets, and some but not all of them are illegal targets when the ability resolves, Orca, Siege Demon will still deal damage to the remaining legal targets according to the original damage division.")
        ruling("2022-09-09", "You announce how the damage will be divided as part of putting Orca, Siege Demon's last triggered ability on the stack. Each chosen target must receive at least 1 damage.")
        ruling("2022-09-09", "If all of the targets are illegal when the ability tries to resolve, it won't resolve and none of its effects will happen. Nothing will be dealt damage.")
    }
}
