package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Regenerate
 * {1}{G}
 * Instant
 *
 * Regenerate target creature.
 */
val Regenerate = card("Regenerate") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Regenerate target creature. (The next time that creature would be destroyed this turn, instead tap it, remove it from combat, and heal all damage on it.)"

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.Regenerate(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "202"
        artist = "Rebecca Guay"
        flavorText = "\"This wound shall be like the chills of winter: swiftly forgotten when spring shoots rise.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a1026f4-b11a-48aa-9191-e0bb51c515a6.jpg?1783942358"
    }
}
