package com.wingedsheep.mtg.sets.definitions.ecc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val SoddenVerdure = card("Sodden Verdure") {
    colorIdentity = "UG"
    typeLine = "Land — Forest Island"
    oracleText = "({T}: Add {G} or {U}.)\n" +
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
        collectorNumber = "24"
        artist = "Raymond Bonilla"
        flavorText = "Lorwyn contains many such places: not bustling, not frenetic, but teeming with life in their own, quiet way."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd5e526a-2507-4c3c-ad6f-98d4253962df.jpg?1783904600"
        ruling("2025-11-17", "This land has two basic land types. It's not basic, so cards such as Tend the Sprigs can't find it, but it does have the appropriate land types for effects such as that of Kishla Village (from the Tarkir: Dragonstorm release).")
    }
}
