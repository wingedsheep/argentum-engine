package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val TurbulentFen = card("Turbulent Fen") {
    colorIdentity = "BG"
    typeLine = "Land — Swamp Forest"
    oracleText = "({T}: Add {B} or {G}.)\n" +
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
        collectorNumber = "55"
        artist = "Sergey Glushakov"
        flavorText = "\"Life is beauty and cruelty. Pain and joy. It is the promise of certain death at the end of a glorious journey.\"\n—Beledros Witherbloom"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9737159b-256c-4004-ba5f-0417c35e1b30.jpg?1783903846"
        ruling("2026-03-20", "Unlike some other dual lands, Turbulent Fen has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Necroblossom Snarl (included in the Secrets of Strixhaven Commander decks).")
        ruling("2026-03-20", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
    }
}
