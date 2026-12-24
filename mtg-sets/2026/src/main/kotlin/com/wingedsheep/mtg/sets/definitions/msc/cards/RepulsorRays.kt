package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RepulsorRays = card("Repulsor Rays") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Repulsor Rays deals 3 damage to target creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "854"
        artist = "Bastien L. Deharme"
        flavorText = "\"Negotiations have failed. Time to take matters into my own hands.\"\n—Iron Man, Tony Stark"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a47c9cb7-1b7d-4e89-8d4a-79dc515ac858.jpg?1783902991"
    }
}
