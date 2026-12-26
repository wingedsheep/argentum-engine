package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Incendiary = card("Incendiary") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, you may put a fuse counter on this Aura.\n" +
        "When enchanted creature dies, this Aura deals X damage to any target, where X is the number of " +
        "fuse counters on this Aura."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.FUSE, 1, EffectTarget.Self))
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.countersOnSelf(CounterType.FUSE), t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "89"
        artist = "Jeff Laubenstein"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/854f4775-29b1-4ed1-94d9-db5930a35157.jpg?1783946066"
        ruling("2004-10-04", "Putting on a counter is optional. If you forget, you can't go back later even if it is something you usually do.")
    }
}
