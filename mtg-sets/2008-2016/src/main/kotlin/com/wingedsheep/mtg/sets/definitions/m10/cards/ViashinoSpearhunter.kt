package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Viashino Spearhunter
 * {2}{R}
 * Creature — Lizard Warrior
 * 2/1
 * First strike (This creature deals combat damage before creatures without first strike.)
 */
val ViashinoSpearhunter = card("Viashino Spearhunter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Warrior"
    power = 2
    toughness = 1
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)"

    keywords(Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "161"
        artist = "Carl Critchlow"
        flavorText = "Viashino lack the majesty of their draconic ancestors, but they lash out with equal rage and twice the spite."
        imageUri = "https://cards.scryfall.io/normal/front/2/3/232226ab-918c-49b6-9f5b-fa0e0a1ba1d3.jpg"
    }
}
