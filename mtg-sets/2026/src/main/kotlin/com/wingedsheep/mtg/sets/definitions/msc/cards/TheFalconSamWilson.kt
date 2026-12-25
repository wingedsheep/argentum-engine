package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFalconSamWilson = card("The Falcon, Sam Wilson") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "When The Falcon enters, put a +1/+1 counter on each other creature you control."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(GroupFilter.OtherCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "837"
        artist = "Svetlin Velinov"
        flavorText = "\"You've never seen a falcon with moves like these!\""
        imageUri = "https://cards.scryfall.io/normal/front/7/8/781828a9-dfec-4cf0-9c30-ff519af8fd59.jpg?1783902996"
    }
}
