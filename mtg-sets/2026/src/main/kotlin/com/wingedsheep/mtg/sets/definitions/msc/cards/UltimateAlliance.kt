package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val UltimateAlliance = card("Ultimate Alliance") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Ultimate Alliance deals damage equal to the number of creatures you control to target creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(DynamicAmounts.creaturesYouControl(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "611"
        artist = "Andrew Theophilopoulos"
        flavorText = "\"When you said 'no man can equal you'? You had to know that was just begging for Jen to hit you.\"\n—Spider-Man, Peter Parker"
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b328224-fa09-41b0-aa55-8ebc841f8f7e.jpg?1783903078"
    }
}
