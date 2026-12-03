package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Crush
 * {R}
 * Instant
 * Destroy target noncreature artifact.
 *
 * Canonical printing: Mirrodin Besieged (MBS) — its only printing.
 */
val Crush = card("Crush") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Destroy target noncreature artifact."

    spell {
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature()))
        effect = Effects.Destroy(t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "61"
        artist = "Matt Stewart"
        flavorText = "A golem's hands know no tenderness."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a29d5e01-6f83-4749-8340-774054bd2956.jpg?1783941380"
    }
}
