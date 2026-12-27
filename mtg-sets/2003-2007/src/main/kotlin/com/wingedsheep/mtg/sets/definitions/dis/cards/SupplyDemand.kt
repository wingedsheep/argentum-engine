package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val SupplyDemand = card("Supply // Demand") {
    colorIdentity = "GUW"

    layout = CardLayout.SPLIT

    face("Supply") {
        manaCost = "{X}{G}{W}"
        typeLine = "Sorcery"
        oracleText = "Create X 1/1 green Saproling creature tokens."

        spell {
            effect = Effects.CreateToken(
                count = DynamicAmounts.xValue(),
                power = 1,
                toughness = 1,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Saproling")
            )
        }
    }

    face("Demand") {
        manaCost = "{1}{W}{U}"
        typeLine = "Sorcery"
        oracleText = "Search your library for a multicolored card, reveal it, put it into your hand, then shuffle."

        spell {
            effect = Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Multicolored,
                destination = SearchDestination.HAND,
                reveal = true
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d4628887-bda4-47e4-84d1-d31a8298f9e5.jpg?1783943383"
    }
}
