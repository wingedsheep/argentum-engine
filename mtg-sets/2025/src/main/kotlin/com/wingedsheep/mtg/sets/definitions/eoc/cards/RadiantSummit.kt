package com.wingedsheep.mtg.sets.definitions.eoc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val RadiantSummit = card("Radiant Summit") {
    colorIdentity = "WR"
    typeLine = "Land — Mountain Plains"
    oracleText = "({T}: Add {R} or {W}.)\n" +
        "This land enters tapped unless you control two or more basic lands."

    replacementEffect(EntersTapped(
        unlessCondition = Conditions.CompareAmounts(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.BasicLand).count(),
            ComparisonOperator.GTE,
            2
        )
    ))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Marco Gorlei"
        flavorText = "\"The Tapestry weaves worlds on its own. All we do is tend to the process.\"\n—Antioxa, Drix elder"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/1595f80a-b566-49ce-a64f-4289443b1b8d.jpg?1783906062"
        ruling("2025-07-25", "Unlike some other dual lands, Radiant Summit has two basic land types. It’s not basic, so effects that search for basic lands (such as the ability of a Lander token) can’t find it, but it does have the appropriate land types for effects such as that of Sunbillow Verge (from the Aetherdrift release).")
    }
}
