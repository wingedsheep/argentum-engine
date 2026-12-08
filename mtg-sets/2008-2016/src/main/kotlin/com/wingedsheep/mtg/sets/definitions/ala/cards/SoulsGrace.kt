package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Soul's Grace
 * {1}{W}
 * Instant
 * You gain life equal to target creature's power.
 *
 * The power is read at resolution off the spell's own target (any creature, either side); an
 * illegal target on resolution makes the spell fizzle, so no life is gained.
 */
val SoulsGrace = card("Soul's Grace") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "You gain life equal to target creature's power."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.GainLife(DynamicAmounts.powerOf(creature))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "28"
        artist = "Christopher Moeller"
        flavorText = "An avatar he sculpts of fellowship and light."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d2e8701-f2c3-4cc1-ac81-ba1987d80fec.jpg?1783942578"
    }
}
