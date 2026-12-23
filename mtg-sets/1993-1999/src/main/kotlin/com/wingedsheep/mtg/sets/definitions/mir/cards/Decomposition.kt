package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Decomposition = card("Decomposition") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant black creature\n" +
        "Enchanted creature has \"Cumulative upkeep—Pay 1 life.\" (At the beginning of its controller's " +
        "upkeep, that player puts an age counter on it, then sacrifices it unless they pay its upkeep cost " +
        "for each age counter on it.)\n" +
        "When enchanted creature dies, its controller loses 2 life."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Creature.withColor(Color.BLACK)))

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.you.beginningOf(Step.UPKEEP),
                interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD),
                effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self) then
                    Effects.MayPay(
                        cost = Effects.PayDynamicLife(DynamicAmounts.countersOn(EffectTarget.Self, CounterType.AGE)),
                        then = Effects.Nothing,
                        otherwise = Effects.SacrificeTarget(EffectTarget.Self),
                        descriptionOverride = "Pay 1 life for each age counter or sacrifice this creature?"
                    ),
                descriptionOverride = "Cumulative upkeep—Pay 1 life."
            ),
            filter = Filters.EnchantedCreature
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.LoseLife(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "212"
        artist = "Drew Tucker"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b0ea46a1-ea65-4802-812c-4f0e0f3088d2.jpg?1783947067"
        ruling("2013-04-15", "If a permanent has multiple instances of cumulative upkeep, each triggers separately. However, the age counters are not connected to any particular ability; each cumulative upkeep ability will count the total number of age counters on the permanent at the time that ability resolves.")
    }
}
