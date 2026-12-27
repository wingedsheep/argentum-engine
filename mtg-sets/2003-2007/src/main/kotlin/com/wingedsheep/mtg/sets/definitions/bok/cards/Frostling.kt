package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Frostling = card("Frostling") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: It deals 1 damage to target creature."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Carl Critchlow"
        flavorText = "Its bite will take off more than a toe."
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53bb08f9-355d-443e-8f08-a20ef7322e78.jpg?1783944190"
    }
}
