package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GuardianKirin = card("Guardian Kirin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Kirin"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever another creature you control dies, put a +1/+1 counter on this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Anastasia Ovchinnikova"
        flavorText = "Followed the kirin\n—Ojutai expression meaning\n\"died a hero's death\""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/754b4061-3009-46e4-8602-8349c6367cbf.jpg?1783926891"
        ruling("2021-06-18", "If Guardian Kirin and another creature you control die simultaneously (perhaps because they were both attacking or blocking), Guardian Kirin won't be on the battlefield as its triggered ability resolves. It can't be saved by the +1/+1 counter that would have been put on it.")
    }
}
