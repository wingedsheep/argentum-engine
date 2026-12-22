package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Corrosion = card("Corrosion") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {1} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of your upkeep, put a rust counter on each artifact target opponent controls. " +
        "Then destroy each artifact with mana value less than or equal to the number of rust counters on " +
        "it. Artifacts destroyed this way can't be regenerated.\n" +
        "When this enchantment leaves the battlefield, remove all rust counters from all permanents."

    cumulativeUpkeep(ManaCost.parse("{1}"))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        target(Targets.Opponent)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Artifact.targetOpponentControls()),
            Effects.AddCounters(CounterType.RUST, 1, EffectTarget.IterationEntity)
        ) then Effects.Pipeline {
            val rusted = collectFrom(GroupFilter(GameObjectFilter.Artifact)) {
                storeEntity(onlyIf = Conditions.CompareAmounts(
                    DynamicAmounts.manaValueOf(EffectTarget.IterationEntity),
                    ComparisonOperator.LTE,
                    DynamicAmounts.countersOn(EffectTarget.IterationEntity, CounterType.RUST)
                ))
            }
            destroy(rusted, noRegenerate = true)
        }
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Permanent.withCounter(CounterType.RUST)),
            Effects.RemoveAllCountersOfType(CounterType.RUST, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "128"
        artist = "Michael Danza"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/176122b2-f60f-4150-8c0c-757c8f8914d2.jpg?1783946979"
        ruling("2006-02-01", "Only puts rust counters on artifacts your opponents control, but destroys all artifacts with rust counters on them, even your own. When it leaves the battlefield, it removes all rust counters, not just those that happen to be on artifacts.")
        ruling("2004-10-04", "It does count rust counters put on artifacts by other Corrosion cards. This means that having more than one of these can result in fast destruction of artifacts.")
        ruling("2004-10-04", "In multiplayer games, you can choose a new target player each upkeep.")
    }
}
