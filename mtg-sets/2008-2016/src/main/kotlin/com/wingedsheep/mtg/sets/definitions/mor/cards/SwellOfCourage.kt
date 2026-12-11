package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Swell of Courage
 * {3}{W}{W}
 * Instant
 *
 * Creatures you control get +2/+2 until end of turn.
 * Reinforce X—{X}{W}{W} ({X}{W}{W}, Discard this card: Put X +1/+1 counters on target creature.)
 *
 * Reinforce X is the Burrenton Bombardier shape (activated from hand, [Costs.DiscardSelf]) with an
 * {X} in the cost, read back by [DynamicAmounts.xValue] — Roaring Earth's channel.
 */
val SwellOfCourage = card("Swell of Courage") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +2/+2 until end of turn.\n" +
        "Reinforce X—{X}{W}{W} ({X}{W}{W}, Discard this card: Put X +1/+1 counters on target creature.)"

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.ModifyStats(2, 2, EffectTarget.IterationEntity)
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{W}{W}"), Costs.DiscardSelf)
        activateFromZone = Zone.HAND
        val t = target(TargetFilter.Creature)
        effect = Effects.AddDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            amount = DynamicAmounts.xValue(),
            target = t,
        )
        description = "Reinforce X—{X}{W}{W}: Put X +1/+1 counters on target creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Jim Nelson"
        flavorText = "Tideshaping is more than creating a few new puddles."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/162bba28-667d-4acd-97ed-3421d12e0453.jpg?1783942802"
    }
}
