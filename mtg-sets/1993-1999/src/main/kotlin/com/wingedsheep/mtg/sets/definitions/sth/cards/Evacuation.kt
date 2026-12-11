package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Evacuation
 * {3}{U}{U}
 * Instant
 * Return all creatures to their owners' hands.
 */
val Evacuation = card("Evacuation") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Return all creatures to their owners' hands."

    spell {
        effect = Patterns.Group.returnAllToHand(GroupFilter(GameObjectFilter.Creature))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Rob Alexander"
        flavorText = "The first step of every exodus is from the blood and the fire onto the trail."
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1cb8ae53-a53f-4a0f-94f7-559aca041797.jpg?1783946569"
    }
}
