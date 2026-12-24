package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DwarvenThaumaturgist = card("Dwarven Thaumaturgist") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf Shaman"
    power = 1
    toughness = 2
    oracleText = "{T}: Switch target creature's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.Creature)
        effect = Effects.SwitchPowerToughness(creature)
        description = "{T}: Switch target creature's power and toughness until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "98"
        artist = "Kipling West"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e68aa29-9f38-48a2-b00a-39aef9d91f6d.jpg?1783946727"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
        ruling("2005-11-01", "Note that the wording \"Effects that alter the creature's power alter its toughness instead, and vice versa, this turn\" has been removed.")
    }
}
