package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SchoolOfPiranha = card("School of Piranha") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Fish"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your upkeep, sacrifice this creature unless you pay {1}{U}."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Mana("{1}{U}"), Effects.SacrificeTarget(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Daren Bader"
        flavorText = "Some schools aren't worth getting into."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71217af5-3538-4e42-9343-3949b5306671.jpg?1783946522"
    }
}
