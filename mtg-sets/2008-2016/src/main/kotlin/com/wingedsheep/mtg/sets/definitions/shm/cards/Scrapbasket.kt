package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Scrapbasket
 * {4}
 * Artifact Creature — Scarecrow
 * 3/2
 * {1}: This creature becomes all colors until end of turn.
 */
val Scrapbasket = card("Scrapbasket") {
    manaCost = "{4}"
    typeLine = "Artifact Creature — Scarecrow"
    power = 3
    toughness = 2
    oracleText = "{1}: This creature becomes all colors until end of turn."

    activatedAbility {
        cost = Costs.Mana("{1}")
        effect = Effects.BecomeAllColors(EffectTarget.Self)
        description = "{1}: This creature becomes all colors until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "262"
        artist = "Heather Hudson"
        flavorText = "Once a tool of kithkin farmers, scarecrows of all shapes now skitter and lurch " +
            "across Shadowmoor, animated by residual rustic magics."
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c7f0a6d-4127-4ea4-be16-2ed6b263a3f3.jpg?1783942709"
    }
}
