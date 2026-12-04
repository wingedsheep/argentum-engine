package com.wingedsheep.mtg.sets.definitions.m11.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Diminish
 * {U}
 * Instant
 * Target creature has base power and toughness 1/1 until end of turn.
 */
val Diminish = card("Diminish") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature has base power and toughness 1/1 until end of turn."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.SetBasePowerAndToughness(1, 1, creature, Duration.EndOfTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Eric Deschamps"
        flavorText = "\"'That was a narrow escape!' said Alice, a good deal frightened at the sudden change, but very glad to find herself still in existence.\"\n—Lewis Carroll,\n*Alice's Adventures in Wonderland*"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/298a8e4c-2bcf-4302-bef8-f126fe865f08.jpg"
    }
}
