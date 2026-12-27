package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val SickeningShoal = card("Sickening Shoal") {
    manaCost = "{X}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Arcane"
    oracleText = "You may exile a black card with mana value X from your hand rather than pay this spell's mana cost.\n" +
        "Target creature gets -X/-X until end of turn."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        additionalCosts = listOf(
            Costs.additional.ExileCards(
                filter = GameObjectFilter.Any.withColor(Color.BLACK).manaValueEqualsX(),
                fromZone = CostZone.HAND
            )
        )
    )

    spell {
        val t = target(TargetFilter.Creature)
        val penalty = 0 - DynamicAmounts.xValue()
        effect = Effects.ModifyStats(penalty, penalty, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d92f4129-19fc-4ee9-9e3d-77fcf1563e4b.jpg?1783944196"
    }
}
