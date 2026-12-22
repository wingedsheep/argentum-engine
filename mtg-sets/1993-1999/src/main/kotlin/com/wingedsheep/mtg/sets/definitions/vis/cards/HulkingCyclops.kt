package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock


/**
 * Hulking Cyclops
 * {3}{R}{R}
 * Creature — Cyclops
 * 5/5
 * This creature can't block.
 */
val HulkingCyclops = card("Hulking Cyclops") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Cyclops"
    oracleText = "This creature can't block."
    power = 5
    toughness = 5
    staticAbility {
        ability = CantBlock()
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "DiTerlizzi"
        flavorText = "\"Some say a great cyclops turns the world in its hands, looking down upon it with its one bright eye.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/a/3/a3ee5ea8-7023-4dde-ab51-d3ba234d74b9.jpg"
    }
}
