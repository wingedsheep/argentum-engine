package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.training
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val PaulAtreidesDucalHeir = card("Paul Atreides, Ducal Heir") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Noble"
    power = 1
    toughness = 2
    oracleText = "Vigilance\n" +
        "Training (Whenever this creature attacks with another creature with greater power, put a +1/+1 counter on this creature.)\n" +
        "{T}: Put a +1/+1 counter on each other creature you control. Activate only if Paul Atreides's power is 4 or greater."

    keywords(Keyword.VIGILANCE)
    training()

    activatedAbility {
        cost = Costs.Tap
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(
                Conditions.CompareAmounts(DynamicAmounts.sourcePower(), ComparisonOperator.GTE, 4)
            )
        )
        effect = Effects.ForEachInGroup(Filters.Group.otherCreaturesYouControl) {
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it)
        }
        description = "{T}: Put a +1/+1 counter on each other creature you control. Activate only if Paul Atreides's power is 4 or greater."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2912"
        artist = "Jodie Muir"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30473f74-454b-4622-9c38-f71dea3b7139.jpg?1796205013"
    }
}
