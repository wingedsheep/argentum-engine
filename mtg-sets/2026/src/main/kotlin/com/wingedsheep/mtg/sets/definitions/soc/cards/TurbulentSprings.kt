package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val TurbulentSprings = card("Turbulent Springs") {
    colorIdentity = "UR"
    typeLine = "Land — Island Mountain"
    oracleText = "({T}: Add {U} or {R}.)\n" +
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
        collectorNumber = "57"
        artist = "Sergey Glushakov"
        flavorText = "\"The Multiverse itself is a never-ending act of creation. Do not look inward so often that you forget how to see it.\"\n—Galazeth Prismari"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a25cb813-aa6d-469c-aa29-61ffa32267f2.jpg?1783903847"
        ruling("2026-03-20", "Unlike some other dual lands, Turbulent Springs has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Frostboil Snarl (included in the Secrets of Strixhaven Commander decks).")
        ruling("2026-03-20", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
    }
}
