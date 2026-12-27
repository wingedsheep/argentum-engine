package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Aeromoeba = card("Aeromoeba") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental Beast"
    power = 2
    toughness = 4
    oracleText = "Flying\n" +
        "Discard a card: Switch this creature's power and toughness until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "37"
        artist = "Victor Adame Minguez"
        flavorText = "Some clouds heed no wind."
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a304f7e-0b9e-4ef6-9ad8-34350839f7d9.jpg?1783926882"
        ruling("2021-06-18", "Because damage remains marked on a creature until the cleanup step or an effect removes that damage, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-06-18", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you switch Aeromoeba's power and toughness and then give it +2/+0 later in the turn, it's a 4/4 creature, not a 6/2 creature.")
        ruling("2021-06-18", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
