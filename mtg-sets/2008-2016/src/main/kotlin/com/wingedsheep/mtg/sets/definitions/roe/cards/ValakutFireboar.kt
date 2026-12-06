package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Valakut Fireboar
 * {4}{R}
 * Creature — Elemental Boar
 * 1/7
 * Whenever this creature attacks, switch its power and toughness until end of turn.
 */
val ValakutFireboar = card("Valakut Fireboar") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Boar"
    power = 1
    toughness = 7
    oracleText = "Whenever this creature attacks, switch its power and toughness until end of turn."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
        description = "Whenever this creature attacks, switch its power and toughness until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "170"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "\"Just move very slowly, and for the love of Ula, do not get it mad.\"\n—Chadir the Navigator"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/5718b282-d3e9-4c68-8623-9ea8a3c937d0.jpg?1783941970"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
