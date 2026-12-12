package com.wingedsheep.mtg.sets.definitions.inv.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * A dual land can answer either or both categories. Collect every player's choices before
 * sacrificing anything so lands granting types stay in play throughout the choices.
 */
val GlobalRuin = card("Global Ruin") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Each player chooses from the lands they control a land of each basic land type, then sacrifices the rest."

    spell {
        effect = Effects.Pipeline {
            val lands = gather(Filters.Land)
            val kept = chooseOnePerCategory(lands, Filters.BasicLandTypes)
            sacrifice(exclude(lands, kept))
        }
    }

    metadata {
        ruling("2004-10-04", "If a land counts as multiple basic land types, you can choose it for either or for both of those land types.")
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/336474b4-2cf5-44c0-b72c-f75f1a7ed928.jpg?1562905357"
    }
}
