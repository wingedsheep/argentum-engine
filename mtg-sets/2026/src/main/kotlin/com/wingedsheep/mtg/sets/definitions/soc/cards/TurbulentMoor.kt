package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val TurbulentMoor = card("Turbulent Moor") {
    colorIdentity = "WB"
    typeLine = "Land — Plains Swamp"
    oracleText = "({T}: Add {W} or {B}.)\n" +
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
        collectorNumber = "56"
        artist = "Sergey Glushakov"
        flavorText = "\"Where others see melancholy, I see promise. All our kindness and cruelty make such haunting poetry.\"\n—Shadrix Silverquill"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da54562d-8c09-4728-bb2b-ae8d464106b8.jpg?1783903847"
        ruling("2026-03-20", "Unlike some other dual lands, Turbulent Moor has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Shineshadow Snarl (included in the Secrets of Strixhaven Commander decks).")
        ruling("2026-03-20", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
    }
}
