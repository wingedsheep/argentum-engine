package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Carnophage = card("Carnophage") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your upkeep, tap this creature unless you pay 1 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.PayLife(1), Effects.Tap(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Pete Venters"
        flavorText = "Eating is all it knows."
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d17c057f-cb1b-4895-831a-fb35c75d3845.jpg?1783946520"
    }
}
