package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VashtaNerada = card("Vashta Nerada") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Alien Horror"
    power = 1
    toughness = 1
    oracleText = "Indestructible\n" +
        "Shadow (This creature can block or be blocked by only creatures with shadow.)\n" +
        "Morbid — At the beginning of each end step, if a creature died this turn, put a +1/+1 counter on " +
        "this creature."

    keywords(Keyword.INDESTRUCTIBLE, Keyword.SHADOW)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        interveningIf = Conditions.CreatureDiedThisTurn
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Fang Xinyu"
        flavorText = "\"Hey, who turned out the lights?\""
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8bb2765f-4016-4e41-9db4-5ad463faceab.jpg?1783914656"
    }
}
