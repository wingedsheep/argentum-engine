package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val BlazingShoal = card("Blazing Shoal") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant — Arcane"
    oracleText = "You may exile a red card with mana value X from your hand rather than pay this spell's mana cost.\n" +
        "Target creature gets +X/+0 until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                filter = GameObjectFilter.Any.withColor(Color.RED).manaValueEqualsX(),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(DynamicAmounts.xValue(), DynamicAmounts.fixed(0), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b915daa-d239-4460-bd6b-e1327fdf7f51.jpg?1783944191"
    }
}
