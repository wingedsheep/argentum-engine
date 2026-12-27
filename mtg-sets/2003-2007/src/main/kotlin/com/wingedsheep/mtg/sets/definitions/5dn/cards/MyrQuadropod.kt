package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyrQuadropod = card("Myr Quadropod") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Myr"
    power = 1
    toughness = 4
    oracleText = "{3}: Switch this creature's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.Mana("{3}")
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "138"
        artist = "Christopher Rush"
        flavorText = "Each myr was designed to fill a specific role. This one, for example, was designed to stomp on other myr."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/5576fe4d-cf12-460b-af15-996baeca5065.jpg?1783944377"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
