package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Inside Out — Eventide #103 (canonical printing)
 * {1}{U/R} · Instant
 *
 * Switch target creature's power and toughness until end of turn.
 * Draw a card.
 *
 * Strange Inversion's switch (Layer 7d, applied after every other P/T effect) followed by a draw.
 */
val InsideOut = card("Inside Out") {
    manaCost = "{1}{U/R}"
    colorIdentity = "UR"
    typeLine = "Instant"
    oracleText = "Switch target creature's power and toughness until end of turn.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.SwitchPowerToughness(t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Seyden's temperament didn't take well to the puca's magic. Nor did his face."
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a51180ee-8677-4d5a-9685-3861c67a1d1f.jpg?1783942672"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
