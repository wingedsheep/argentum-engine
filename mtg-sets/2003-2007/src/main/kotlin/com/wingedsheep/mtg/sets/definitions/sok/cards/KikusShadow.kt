package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KikusShadow = card("Kiku's Shadow") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target creature deals damage to itself equal to its power."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.powerOf(t), t, damageSource = t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "77"
        artist = "Pete Venters"
        flavorText = "\"Me? No, I'm not going to kill you. I won't even lay a finger on you. I promise.\"\n—Kiku, Night's Flower"
        imageUri = "https://cards.scryfall.io/normal/front/3/8/38700c7d-2f24-47e4-a899-d294daed5549.jpg?1783944154"
    }
}
