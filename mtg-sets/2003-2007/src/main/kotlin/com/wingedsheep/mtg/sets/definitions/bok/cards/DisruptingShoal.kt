package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DisruptingShoal = card("Disrupting Shoal") {
    manaCost = "{X}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant — Arcane"
    oracleText = "You may exile a blue card with mana value X from your hand rather than pay this spell's mana cost.\n" +
        "Counter target spell if its mana value is X."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                filter = GameObjectFilter.Any.withColor(Color.BLUE).manaValueEqualsX(),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val t = target(TargetFilter.SpellOnStack)
        effect = Effects.If(
            Conditions.CompareAmounts(DynamicAmounts.manaValueOf(t), ComparisonOperator.EQ, DynamicAmounts.xValue()),
            Effects.CounterSpell()
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/15589745-4c0a-4edf-ad45-3b7fa45e70c5.jpg?1783944208"
        ruling("2005-02-01", "Disrupting Shoal can target any spell, but does nothing unless that spell's mana value is X.")
        ruling("2018-12-07", "If a card in your hand has {X} in its mana cost, X is considered to be 0.")
        ruling("2018-12-07", "If a spell has {X} in its mana cost, include the value chosen for that X when determining the mana value of that spell, even if it was cast for an alternative cost and no mana was spent on X.")
    }
}
