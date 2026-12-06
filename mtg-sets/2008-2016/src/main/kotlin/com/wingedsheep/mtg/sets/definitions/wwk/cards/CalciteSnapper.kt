package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Calcite Snapper
 * {1}{U}{U}
 * Creature — Turtle
 * 1/4
 * Shroud
 * Landfall — Whenever a land you control enters, you may switch this creature's power and
 * toughness until end of turn.
 *
 * Canonical printing lives in Worldwake (the earliest real printing). The switch is untargeted
 * (Self), so shroud doesn't stop it.
 */
val CalciteSnapper = card("Calcite Snapper") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Turtle"
    power = 1
    toughness = 4
    oracleText = "Shroud (This creature can't be the target of spells or abilities.)\n" +
        "Landfall — Whenever a land you control enters, you may switch this creature's power and " +
        "toughness until end of turn."

    keywords(Keyword.SHROUD)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        effect = Effects.May(Effects.SwitchPowerToughness(EffectTarget.Self))
        description = "Landfall — Whenever a land you control enters, you may switch this creature's " +
            "power and toughness until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "David Palumbo"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aec0c914-1188-45c9-a68c-c3b915dbebf7.jpg?1783942064"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
