package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Steady Progress
 * {2}{U}
 * Instant
 * Proliferate. Draw a card.
 */
val SteadyProgress = card("Steady Progress") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Proliferate. (Choose any number of permanents and/or players, " +
        "then give each another counter of each kind already there.)\nDraw a card."

    spell {
        effect = Effects.Proliferate() then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Efrem Palacios"
        flavorText = "\"More of that strange oil . . . It's probably nothing.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fe212ed-31cb-4f10-8ba7-e97af1d30d24.jpg?1783941737"
    }
}
