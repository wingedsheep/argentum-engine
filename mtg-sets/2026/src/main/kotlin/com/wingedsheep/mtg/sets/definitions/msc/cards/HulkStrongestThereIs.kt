package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HulkStrongestThereIs = card("Hulk, Strongest There Is") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Gamma Berserker Hero"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "Hulk enters with a +1/+1 counter on him.\n" +
        "At the beginning of your upkeep, double the number of +1/+1 counters on each Gamma creature you " +
        "control."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 1))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Gamma")), Effects.DoubleCounters(CounterType.PLUS_ONE_PLUS_ONE, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "724"
        artist = "Julie Bell"
        flavorText = "The world seems to stand still, trembling on the brink of infinity, as his ear-splitting scream fills the air!"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/336a976b-c9db-4fcd-ac57-14eeb97962e8.jpg?1783903036"
    }
}
