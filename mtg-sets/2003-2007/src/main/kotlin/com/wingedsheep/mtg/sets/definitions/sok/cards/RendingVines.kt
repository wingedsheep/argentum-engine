package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RendingVines = card("Rending Vines") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Arcane"
    oracleText = "Destroy target artifact or enchantment if its mana value is less than or equal to the number of cards in your hand.\n" +
        "Draw a card."

    spell {
        val t = target(TargetFilter.ArtifactOrEnchantment)
        effect = Effects.If(
            Conditions.CompareAmounts(
                DynamicAmounts.manaValueOf(t), ComparisonOperator.LTE, DynamicAmounts.cardsInYourHand()
            ),
            Effects.Destroy(t)
        ) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "143"
        artist = "Dan Frazier"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34cf7931-d086-496e-98dc-5daa60e01f5b.jpg?1783944135"
    }
}
