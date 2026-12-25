package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OverwhelmingEncounter = card("Overwhelming Encounter") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Creatures you control gain vigilance and trample until end of turn. Roll a d20.\n" +
        "1—9 | Creatures you control get +2/+2 until end of turn.\n" +
        "10—19 | Put two +1/+1 counters on each creature you control.\n" +
        "20 | Put four +1/+1 counters on each creature you control."

    spell {
        effect = Patterns.Group.grantKeywordToAll(Keyword.VIGILANCE, GroupFilter.AllCreaturesYouControl) then Patterns.Group.grantKeywordToAll(Keyword.TRAMPLE, GroupFilter.AllCreaturesYouControl) then Effects.Pipeline {
            val result = rollDiceResult(sides = 20)
            run(Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(9)), Patterns.Group.modifyStatsForAll(2, 2, GroupFilter.AllCreaturesYouControl), Effects.If(Conditions.CompareAmounts(result.amount, ComparisonOperator.LTE, DynamicAmounts.fixed(19)), Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.IterationEntity)), Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, EffectTarget.IterationEntity)))))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "245"
        artist = "Darek Zabrocki"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/616c498c-ac7c-4e58-8789-9bde047c2d47.jpg?1783922707"
    }
}
