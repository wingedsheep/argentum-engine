package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CantBlock

/**
 * Inkfathom Infiltrator
 * {U/B}{U/B}
 * Creature — Merfolk Rogue
 * 2/1
 * This creature can't block and can't be blocked.
 */
val InkfathomInfiltrator = card("Inkfathom Infiltrator") {
    manaCost = "{U/B}{U/B}"
    typeLine = "Creature — Merfolk Rogue"
    power = 2
    toughness = 1
    oracleText = "This creature can't block and can't be blocked."

    staticAbility {
        ability = CantBlock()
    }

    staticAbility {
        ability = CantBeBlocked()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Jesper Ejsing"
        flavorText = "No one can navigate the dank maze of Shadowmoor's rivers better than the cruel and covetous merrows. They use the currents to steal—and to steal away."
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28854f0f-48d3-4a54-8811-c6329ad2e88e.jpg?1783942731"
    }
}
