package com.wingedsheep.mtg.sets.definitions.isd.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostZone
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Harvest Pyre
 * {1}{R}
 * Instant
 * As an additional cost to cast this spell, exile X cards from your graveyard.
 * Harvest Pyre deals X damage to target creature.
 *
 * X may be 0, so the cost's minimum is 0; the damage reads the number of cards actually exiled.
 */
val HarvestPyre = card("Harvest Pyre") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, exile X cards from your graveyard.\n" +
        "Harvest Pyre deals X damage to target creature."

    additionalCost(
        Costs.additional.ExileVariableCards(
            minCount = 0,
            filter = GameObjectFilter.Any,
            fromZone = CostZone.GRAVEYARD
        )
    )

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.additionalCostExiledCount(), creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "146"
        artist = "Ryan Yee"
        flavorText = "Corpses destroyed by fire form the most destructive geists."
        imageUri =
            "https://cards.scryfall.io/normal/front/4/d/4d6220b4-a5b8-45c8-9422-fab9eb32322c.jpg?1783940938"
    }
}
