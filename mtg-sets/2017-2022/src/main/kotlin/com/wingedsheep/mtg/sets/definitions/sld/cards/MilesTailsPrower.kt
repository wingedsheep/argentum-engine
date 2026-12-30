package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MilesTailsPrower = card("Miles \"Tails\" Prower") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Fox Artificer"
    power = 3
    toughness = 1
    oracleText = "Flash\n" +
        "Flying\n" +
        "Whenever a Vehicle you control enters, draw a card if it has flying. Otherwise, put a flying counter on it."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Permanent.withSubtype("Vehicle").youControl()).enters()
        effect = Effects.If(
            Conditions.EntityMatches(EffectTarget.TriggeringEntity, GameObjectFilter.Any.withKeyword(Keyword.FLYING)),
            Effects.DrawCards(1),
            Effects.AddCounters(CounterType.FLYING, 1, EffectTarget.TriggeringEntity)
        )
        description = "Whenever a Vehicle you control enters, draw a card if it has flying. Otherwise, put a flying counter on it."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2085"
        artist = "John Thacker"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d4bd7e1-9861-4f8a-9ad5-a41aeaee1928.jpg?1783906091"
    }
}
