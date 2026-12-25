package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MethodsOfTheMighty = card("Methods of the Mighty") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Choose one or more —\n" +
        "• Destroy target artifact.\n" +
        "• Destroy target tapped creature.\n" +
        "• Put a +1/+1 counter on each creature you control."

    spell {
        modal(chooseCount = 3, minChooseCount = 1) {
            mode("Destroy target artifact") {
                val t = target(TargetFilter.Artifact)
                effect = Effects.Destroy(t)
            }
            mode("Destroy target tapped creature") {
                val t = target(TargetFilter(GameObjectFilter.Creature.tapped()))
                effect = Effects.Destroy(t)
            }
            mode("Put a +1/+1 counter on each creature you control") {
                effect = Effects.ForEachInGroup(GroupFilter.AllCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "David Seeley"
        flavorText = "\"WHAT DO YOU MEAN 'BIG THREE'?!\"\n—Hulk"
        imageUri = "https://cards.scryfall.io/normal/front/f/3/f3699f46-6173-47e1-97b2-a7632224fb6c.jpg?1783903298"
    }
}
