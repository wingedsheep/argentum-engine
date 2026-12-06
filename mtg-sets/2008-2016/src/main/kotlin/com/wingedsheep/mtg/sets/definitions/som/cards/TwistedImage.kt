package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Twisted Image — Scars of Mirrodin #50
 * {U} · Instant
 *
 * Switch target creature's power and toughness until end of turn.
 * Draw a card.
 */
val TwistedImage = card("Twisted Image") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Switch target creature's power and toughness until end of turn.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.SwitchPowerToughness(t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Izzy"
        flavorText = "\"True strength is in the mind, for the body is too malleable a form.\"\n—Politus, vedalken emisar"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aa18c2c2-f1a1-469d-acd8-9d6e0605bcf9.jpg?1783941734"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
