package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ConsumingFerocity = card("Consuming Ferocity") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant non-Wall creature\n" +
        "Enchanted creature gets +1/+0.\n" +
        "At the beginning of your upkeep, put a +1/+0 counter on enchanted creature. If that creature has " +
        "three or more +1/+0 counters on it, it deals damage equal to its power to its controller, then " +
        "destroy that creature and it can't be regenerated."

    auraTarget = TargetObject(filter = TargetFilter.Creature.notSubtype(Subtype.WALL))

    staticAbility {
        ability = ModifyStats(1, 0)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = EffectTarget.EnchantedCreature
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ZERO, 1, creature) then Effects.If(
            Conditions.EnchantedPermanentMatches(GameObjectFilter.Any.withCounter(CounterType.PLUS_ONE_PLUS_ZERO, atLeast = 3)),
            Effects.DealDamage(
                DynamicAmounts.powerOf(creature),
                EffectTarget.PlayerRef(Player.ControllerOf("enchanted creature", creature)),
                damageSource = creature
            ) then Effects.Destroy(creature, noRegenerate = true)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "166"
        artist = "Scott Kirschner"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05835e35-f4f8-4513-b5a1-9e31b21168f0.jpg?1783947080"
    }
}
