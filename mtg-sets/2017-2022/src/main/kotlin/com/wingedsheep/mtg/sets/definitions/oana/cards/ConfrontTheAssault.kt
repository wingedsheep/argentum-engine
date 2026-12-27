package com.wingedsheep.mtg.sets.definitions.oana.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val ConfrontTheAssault = card("Confront the Assault") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Cast this spell only if a creature is attacking you.\n" +
        "Create three 1/1 white Spirit creature tokens with flying."

    spell {
        castOnlyIf(Conditions.CompareAmounts(DynamicAmounts.creaturesAttackingYou(), ComparisonOperator.GT, 0))
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Spirit"), count = 3, keywords = setOf(Keyword.FLYING))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "3"
        artist = "J.P. Targete"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fac0659e-1473-4307-83c7-ffc2a815ce28.jpg?1783934412"
    }
}
