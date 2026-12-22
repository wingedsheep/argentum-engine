package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val Tithe = card("Tithe") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Search your library for a Plains card. If target opponent controls more lands than you, you may " +
        "search your library for an additional Plains card. Reveal those cards, put them into your hand, " +
        "then shuffle."

    spell {
        val opponent = target(Targets.Opponent)
        val hasMoreLands = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(opponent.asPlayer, GameObjectFilter.Land).count(),
            ComparisonOperator.GT,
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land).count()
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Land.withSubtype(Subtype.PLAINS),
            count = DynamicAmounts.conditional(hasMoreLands, ifTrue = 2, ifFalse = 1),
            reveal = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Jon J Muth"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aae08938-e563-4322-b2eb-db81913ea730.jpg?1783947003"
        ruling("2004-10-04", "Counts lands on resolution, not on announcement.")
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
