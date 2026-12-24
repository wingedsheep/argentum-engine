package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val TurbulentSteppe = card("Turbulent Steppe") {
    colorIdentity = "WR"
    typeLine = "Land — Mountain Plains"
    oracleText = "({T}: Add {R} or {W}.)\n" +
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
        collectorNumber = "58"
        artist = "Sergey Glushakov"
        flavorText = "\"Respect for the past is respect for oneself. It's an admission that we too shall pass into history.\"\n—Velomachus Lorehold"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0c73dd5-0a88-4a94-9c01-c1473433e46f.jpg?1783903845"
        ruling("2026-03-20", "Unlike some other dual lands, Turbulent Steppe has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Furycalm Snarl (included in the Secrets of Strixhaven Commander decks).")
        ruling("2026-03-20", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
    }
}
