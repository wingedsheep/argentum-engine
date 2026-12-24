package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThanosDeathsConsort = card("Thanos, Death's Consort") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Eternal Villain"
    power = 3
    toughness = 3
    oracleText = "Lifelink\n" +
        "Whenever another creature dies, put a +1/+1 counter on Thanos."

    keywords(Keyword.LIFELINK)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "508"
        artist = "Kieran Yanner"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/4842d520-8bce-4b95-bcb6-bd9eb9374f90.jpg?1783903109"
    }
}
