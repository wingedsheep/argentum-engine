package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val TurbulentWilderness = card("Turbulent Wilderness") {
    colorIdentity = "UG"
    typeLine = "Land — Forest Island"
    oracleText = "({T}: Add {G} or {U}.)\n" +
        "This land enters tapped unless your opponents control eight or more lands."

    replacementEffect(EntersTapped(
        unlessCondition = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Land).count(),
            ComparisonOperator.GTE,
            8
        )
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Sergey Glushakov"
        flavorText = "\"Existence is more perfect, more informative and unknowable, than the cleverest theorem ever devised.\"\n—Tanazir Quandrix"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6ca755c-4b17-450b-b995-bfec8a55396f.jpg?1783903845"
        ruling("2026-03-20", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
        ruling("2026-03-20", "Unlike some other dual lands, Turbulent Wilderness has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Vineglimmer Snarl (included in the Secrets of Strixhaven Commander decks).")
    }
}
