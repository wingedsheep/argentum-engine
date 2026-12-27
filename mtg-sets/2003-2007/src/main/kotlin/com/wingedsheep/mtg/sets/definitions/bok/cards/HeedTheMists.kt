package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HeedTheMists = card("Heed the Mists") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery — Arcane"
    oracleText = "Mill a card, then draw cards equal to the milled card's mana value."

    spell {
        effect = Effects.Pipeline {
            val milled = mill(1)
            run(Effects.DrawCards(DynamicAmounts.manaValueOf(milled)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Christopher Rush"
        flavorText = "\"Once, I looked to the mists for wisdom. Now I wish only for understanding.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb953ffc-0e73-42a2-a026-e6d3041fd8ec.jpg?1783944207"
    }
}
