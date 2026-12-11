package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Mind Spring
 * {X}{U}{U}
 * Sorcery
 *
 * Draw X cards.
 */
val MindSpring = card("Mind Spring") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw X cards."

    spell {
        effect = Effects.DrawCards(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "41"
        artist = "Mark Zug"
        flavorText = "Fragments of thought refract and multiply, surging in a geyser of dizzying insight."
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b7cd9b6-1ea8-423d-8aa0-8699fffbcf50.jpg?1783942798"
    }
}
