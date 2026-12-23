package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect

val HungryMist = card("Hungry Mist") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 6
    toughness = 2
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you pay {G}{G}."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Mana(ManaCost.parse("{G}{G}")),
            suffer = SacrificeSelfEffect
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "88a"
        artist = "Heather Hudson"
        flavorText = "\"All things must eat, after all. Even the air can hunger.\"\n—Gemma, Willow Priestess"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/085973eb-56cd-4bb5-aefd-bdf36f2d2a3e.jpg?1783947279"
    }
}
