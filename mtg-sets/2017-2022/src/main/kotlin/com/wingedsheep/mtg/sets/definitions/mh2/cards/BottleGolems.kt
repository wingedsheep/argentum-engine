package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BottleGolems = card("Bottle Golems") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "When this creature dies, you gain life equal to its power."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.GainLife(DynamicAmounts.triggeringPower())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "222"
        artist = "Kev Walker"
        flavorText = "Reinforcements *and* refreshments!"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/513a36a1-b2e3-4779-b8a7-66f01c488bf0.jpg?1783926806"
        ruling("2021-06-18", "Use Bottle Golems' power when it was on the battlefield to determine the amount of life you gain. This may be different than its power in the graveyard.")
    }
}
