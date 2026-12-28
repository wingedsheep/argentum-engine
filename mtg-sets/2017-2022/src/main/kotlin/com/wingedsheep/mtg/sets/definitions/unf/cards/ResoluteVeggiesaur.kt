package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ResoluteVeggiesaur = card("Resolute Veggiesaur") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dinosaur Employee"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever you roll your third die each turn, put a +1/+1 counter on this creature."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.rollsDie(ordinalThisTurn = 3)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Leonardo Santanna"
        flavorText = "This dinosaur doesn't know what will kill him, but he's determined it won't be heart disease."
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b95cc18-128e-45ca-9255-49b15307f271.jpg?1783920548"
        ruling("2022-10-07", "Remember that if a die is rerolled, that counts only as a single roll. The original roll doesn’t count. Similarly, any die roll that’s ignored doesn’t count.")
        ruling("2022-10-07", "If you roll multiple dice at the same time, and one of them is your third die roll that turn, Resolute Veggiesaur’s ability will trigger. It’s not necessary (or, in some cases, possible) to identify which roll was the third.")
    }
}
