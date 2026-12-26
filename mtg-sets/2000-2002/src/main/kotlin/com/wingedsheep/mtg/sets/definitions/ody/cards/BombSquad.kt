package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BombSquad = card("Bomb Squad") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 1
    toughness = 1
    oracleText = "{T}: Put a fuse counter on target creature.\n" +
        "At the beginning of your upkeep, put a fuse counter on each creature with a fuse counter on it.\n" +
        "Whenever a creature has four or more fuse counters on it, remove all fuse counters from it and " +
        "destroy it. That creature deals 4 damage to its controller."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.FUSE, 1, t)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.FUSE)),
            Effects.AddCounters(CounterType.FUSE, 1, EffectTarget.IterationEntity)
        )
    }

    stateTriggeredAbility {
        condition = Conditions.EntityMatches(
            EffectTarget.TriggeringEntity, GameObjectFilter.Creature.withCounter(CounterType.FUSE, atLeast = 4)
        )
        effect = Effects.RemoveAllCountersOfType(CounterType.FUSE, EffectTarget.TriggeringEntity) then
            Effects.Destroy(EffectTarget.TriggeringEntity) then
            Effects.DealDamage(
                4, EffectTarget.ControllerOfTriggeringEntity, damageSource = EffectTarget.TriggeringEntity
            )
        description = "Whenever a creature has four or more fuse counters on it, remove all fuse counters " +
            "from it and destroy it. That creature deals 4 damage to its controller."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "179"
        artist = "Greg Hildebrandt & Tim Hildebrandt"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e9535a5-29ea-4085-a36b-4905d85e97ac.jpg?1783945233"
        ruling("2004-10-04", "If the creature regenerates, the fuse counters are still removed and the four damage is still dealt.")
        ruling("2004-10-04", "If there are two Bomb Squads on the battlefield when a creature ends up with 4 or more fuse counters, both Bomb Squad abilities will trigger causing 4 damage each even though the first to resolve will destroy the creature.")
    }
}
