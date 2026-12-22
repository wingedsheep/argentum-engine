package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FloodedShoreline = card("Flooded Shoreline") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "{U}{U}, Return two Islands you control to their owner's hand: Return target creature to its " +
        "owner's hand."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{U}{U}"),
            Costs.ReturnToHand(GameObjectFilter.Land.withSubtype(Subtype.ISLAND), count = 2)
        )
        val creature = target(TargetFilter.Creature)
        effect = Effects.ReturnToHand(creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Romas Kukalis"
        flavorText = "\"Some say the sea is jealous of the land and wishes to climb its heights to meet the sky.\"\n—Afari, *Tales*"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49db9f58-380f-496e-9d3d-6776d30fb564.jpg?1783947001"
    }
}
