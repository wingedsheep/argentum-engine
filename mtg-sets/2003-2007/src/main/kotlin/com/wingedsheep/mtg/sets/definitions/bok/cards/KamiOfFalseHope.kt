package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KamiOfFalseHope = card("Kami of False Hope") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Spirit"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Prevent all combat damage that would be dealt this turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.PreventAllCombatDamage()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10"
        artist = "Daren Bader"
        flavorText = "\"Across the rift of battle, a bridge of gossamer. And for one moment, it holds.\"\n—Snow-Fur, kitsune poet"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44e4f5e6-935e-429f-89b4-4571376f442e.jpg?1783944214"
    }
}
