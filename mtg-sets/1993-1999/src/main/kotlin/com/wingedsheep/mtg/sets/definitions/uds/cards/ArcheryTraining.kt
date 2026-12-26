package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ArcheryTraining = card("Archery Training") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "At the beginning of your upkeep, you may put an arrow counter on this Aura.\n" +
        "Enchanted creature has \"{T}: This creature deals X damage to target attacking or blocking " +
        "creature, where X is the number of arrow counters on Archery Training.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.May(Effects.AddCounters(CounterType.ARROW, 1, EffectTarget.Self))
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Tap
            val t = target(TargetFilter.AttackingOrBlockingCreature)
            effect = Effects.DealDamage(
                DynamicAmounts.countersOn(EffectTarget.GrantingSource, CounterType.ARROW), t
            )
        })
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "Mark Brill"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/151232e6-68cc-4cac-a532-9ade8e925961.jpg?1783946086"
        ruling("2004-10-04", "If there is more than one Archery Training on a creature, each granted ability counts the counters on the Archery Training that granted that ability.")
        ruling("2004-10-04", "You do not remove counters when using the ability.")
        ruling("2004-10-04", "Putting on a counter is optional. If you forget, you can't go back later even if it is something you usually do.")
    }
}
