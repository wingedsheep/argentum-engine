package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val NourishingShoal = card("Nourishing Shoal") {
    manaCost = "{X}{G}{G}"
    colorIdentity = "G"
    typeLine = "Instant — Arcane"
    oracleText = "You may exile a green card with mana value X from your hand rather than pay this spell's mana cost.\n" +
        "You gain X life."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                filter = GameObjectFilter.Any.withColor(Color.GREEN).manaValueEqualsX(),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        effect = Effects.GainLife(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a6af212-2a94-4ddf-acdc-d70fafa1c5ee.jpg?1783944181"
        ruling("2018-12-07", "If a card in a player's hand has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-12-07", "If a spell has {X} in its mana cost, include the value chosen for that X when determining the mana value of that spell, even if it was cast for an alternative cost and no mana was spent on X.")
    }
}
