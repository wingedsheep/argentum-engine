package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Untamed Might
 * {X}{G}
 * Instant
 * Target creature gets +X/+X until end of turn.
 */
val UntamedMight = card("Untamed Might") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +X/+X until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        val x = DynamicAmounts.xValue()
        effect = Effects.ModifyStats(x, x, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "131"
        artist = "Erica Yang"
        flavorText = "\"Beasts kill for their very survival. If you would have their strength, you must know their desperation.\"\n—Konnos, Sylvok sage"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17979f0e-bd39-449f-b4ed-9156c229223b.jpg?1783941715"
    }
}
