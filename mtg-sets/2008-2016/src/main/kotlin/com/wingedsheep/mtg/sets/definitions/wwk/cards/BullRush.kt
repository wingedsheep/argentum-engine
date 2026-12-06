package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Bull Rush
 * {R}
 * Instant
 * Target creature gets +2/+0 until end of turn.
 */
val BullRush = card("Bull Rush") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+0 until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 0, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "73"
        artist = "Christopher Moeller"
        flavorText = "\"It's gone mad! Loose the chains and save what you can!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/e/9ed55a4d-d99c-44ae-a5b9-fd9d1b8477f9.jpg"
    }
}
