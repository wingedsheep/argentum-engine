package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Roterothopter = card("Roterothopter") {
    manaCost = "{1}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Thopter"
    power = 0
    toughness = 2
    oracleText = "Flying\n" +
        "{2}: This creature gets +1/+0 until end of turn. Activate no more than twice each turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        restrictions = listOf(ActivationRestriction.MaxPerTurn(2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "109"
        artist = "Amy Weber"
        flavorText = "\"The Roterothopter is as insidious as it is ingenious. It is one of the few creations of our school that I take no pride in.\"\n—Baki, Wizard Attendant"
        imageUri = "https://cards.scryfall.io/normal/front/2/2/22148a1a-2172-4718-8ee4-08770eafed9f.jpg?1783947273"
    }
}
