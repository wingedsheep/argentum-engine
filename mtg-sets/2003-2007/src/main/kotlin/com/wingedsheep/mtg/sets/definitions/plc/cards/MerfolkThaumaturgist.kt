package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Merfolk Thaumaturgist
 * {2}{U}
 * Creature — Merfolk Wizard
 * 1/2
 * {T}: Switch target creature's power and toughness until end of turn.
 */
val MerfolkThaumaturgist = card("Merfolk Thaumaturgist") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 2
    oracleText = "{T}: Switch target creature's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.SwitchPowerToughness(t)
        description = "{T}: Switch target creature's power and toughness until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "56"
        artist = "Steve Prescott"
        flavorText = "\"Blasted fishtails! It's not enough that they meddle with my head, but they twist my body as well.\"\n—Tahngarth of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efa3d335-f39f-4291-85e0-7430561e953b.jpg?1783943158"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
