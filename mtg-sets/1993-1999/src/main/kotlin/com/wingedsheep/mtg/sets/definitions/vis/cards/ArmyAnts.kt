package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ArmyAnts = card("Army Ants") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Insect"
    power = 1
    toughness = 1
    oracleText = "{T}, Sacrifice a land: Destroy target land."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Land))
        val land = target(TargetFilter.Land)
        effect = Effects.Destroy(land)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Geofrey Darrow & I. Rabarot"
        flavorText = "\"Do not underestimate the power of many against one.\"\n—Sidar Jabari"
        imageUri = "https://cards.scryfall.io/normal/front/7/e/7e129be5-e2c5-4f69-b8e8-539ac2085c7a.jpg?1783946979"
    }
}
