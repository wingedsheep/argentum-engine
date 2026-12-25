package com.wingedsheep.mtg.sets.definitions.soc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val ScorchedGeyser = card("Scorched Geyser") {
    colorIdentity = "UR"
    typeLine = "Land — Island Mountain"
    oracleText = "({T}: Add {U} or {R}.)\n" +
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
        collectorNumber = "54"
        artist = "Manuel Castañón"
        flavorText = "The mana currents around Spectacle Summit are so thoroughly infused with Prismari patterns that a simple drumbeat is enough to make them whirl in response."
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5abdcad7-3b7a-43f6-a0ad-3aa99ee55c91.jpg?1783903847"
        ruling("2026-03-20", "If this land enters the battlefield at the same time as any number of basic lands, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
        ruling("2026-03-20", "Unlike some other dual lands, Scorched Geyser has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Frostboil Snarl (included in the Secrets of Strixhaven Commander decks).")
    }
}
