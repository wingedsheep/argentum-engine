package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Aquamoeba — Torment #24
 * {1}{U} · Creature — Elemental Beast · 1/3
 *
 * Discard a card: Switch this creature's power and toughness until end of turn.
 */
val Aquamoeba = card("Aquamoeba") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental Beast"
    power = 1
    toughness = 3
    oracleText = "Discard a card: Switch this creature's power and toughness until end of turn."

    activatedAbility {
        cost = Costs.DiscardCard
        effect = Effects.SwitchPowerToughness(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1243552a-ca57-42ce-817e-d6268fc673e0.jpg?1783945165"
        ruling("2021-03-19", "Effects that switch a creature's power and toughness apply after all other effects, regardless of when those effects began to apply. For instance, if you target a 1/2 creature then give it +2/+0 later in the turn, it's a 2/3 creature, not a 4/1 creature.")
        ruling("2021-03-19", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a creature may become lethal if you switch its power and toughness during that turn.")
        ruling("2021-03-19", "Switching a creature's power and toughness twice (or any even number of times) effectively returns the creature to the power and toughness it had before any switches.")
    }
}
