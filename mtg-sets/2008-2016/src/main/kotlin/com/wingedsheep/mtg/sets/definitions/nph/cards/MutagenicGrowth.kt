package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mutagenic Growth
 * {G/P}
 * Instant
 * ({G/P} can be paid with either {G} or 2 life.)
 * Target creature gets +2/+2 until end of turn.
 */
val MutagenicGrowth = card("Mutagenic Growth") {
    manaCost = "{G/P}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "({G/P} can be paid with either {G} or 2 life.)\n" +
        "Target creature gets +2/+2 until end of turn."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(2, 2, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af2d23da-70a1-49ba-91bf-c110cc4bbedc.jpg?1783941300"
    }
}
