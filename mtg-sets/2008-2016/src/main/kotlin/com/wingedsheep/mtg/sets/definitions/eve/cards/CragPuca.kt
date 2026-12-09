package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CragPuca = card("Crag Puca") {
    manaCost = "{U/R}{U/R}{U/R}"
    colorIdentity = "UR"
    typeLine = "Creature — Shapeshifter"
    power = 2
    toughness = 4
    oracleText = "{U/R}: Switch this creature's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.Mana("{U/R}")
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
        description = "Switch this creature's power and toughness until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "John Franklin Howe"
        flavorText = "\"Be happy when you see a puca shaped like mischief. It's far better than one shaped like death.\"\n—Dindun of Kulrath Mine"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25c11707-1ded-4891-82b4-9827a7dfc489.jpg?1783942672"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
