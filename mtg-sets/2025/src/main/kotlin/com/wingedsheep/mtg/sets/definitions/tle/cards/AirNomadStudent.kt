package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AirNomadStudent = card("Air Nomad Student") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Monk"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "At the beginning of your end step, if this creature didn't attack this turn, put a +1/+1 counter " +
        "on it."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.Not(Conditions.SourceAttackedThisTurn)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Tky"
        flavorText = "\"Hey everybody! I'm doing it!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18e539c8-f0c5-4715-97a5-b060d996eef2.jpg?1783904836"
    }
}
