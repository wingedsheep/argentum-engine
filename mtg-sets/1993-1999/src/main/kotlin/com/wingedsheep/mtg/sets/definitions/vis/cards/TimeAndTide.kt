package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val TimeAndTide = card("Time and Tide") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Simultaneously, all phased-out creatures phase in and all creatures with phasing phase out."

    spell {
        effect = Effects.PerformPhasing(GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "George Pratt"
        flavorText = "\"Time may heal all wounds, but what heals time?\"\n—Teferi"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/152b348a-0301-4d45-a2c1-d78802c445ba.jpg?1783946997"
    }
}
