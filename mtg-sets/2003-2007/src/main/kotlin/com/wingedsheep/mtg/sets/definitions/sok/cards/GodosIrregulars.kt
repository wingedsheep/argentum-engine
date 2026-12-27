package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GodosIrregulars = card("Godo's Irregulars") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Warrior"
    power = 1
    toughness = 1
    oracleText = "{R}: This creature deals 1 damage to target creature blocking it."

    activatedAbility {
        cost = Costs.Mana("{R}")
        val t = target(TargetFilter.Creature.blockingSource())
        effect = Effects.DealDamage(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Greg Hildebrandt"
        flavorText = "Godo trained their muscles and honed their skills, but he left their hearts wild and empty."
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7a7afc5-be73-459d-8bd1-116a0bf1210f.jpg?1783944147"
    }
}
