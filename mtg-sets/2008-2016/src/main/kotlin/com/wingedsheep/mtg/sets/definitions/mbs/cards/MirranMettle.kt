package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Mirran Mettle
 * {G}
 * Instant
 * Target creature gets +2/+2 until end of turn.
 * Metalcraft — That creature gets +4/+4 until end of turn instead if you control three or more artifacts.
 *
 * Metalcraft is checked once, as the spell resolves ([Effects.If]): the target gets either +4/+4 or
 * +2/+2, never both, and losing artifacts later in the turn doesn't shrink the bonus.
 */
val MirranMettle = card("Mirran Mettle") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature gets +2/+2 until end of turn.\n" +
        "Metalcraft — That creature gets +4/+4 until end of turn instead if you control three or more artifacts."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.If(
            Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact),
            Effects.ModifyStats(4, 4, creature),
            Effects.ModifyStats(2, 2, creature)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Karl Kopinski"
        flavorText = "\"Our land will not yield to Phyrexian corruption!\""
        imageUri = "https://cards.scryfall.io/normal/front/e/d/edbb5778-fa9a-4a1f-be4f-627630c3e3ca.jpg?1783941374"
    }
}
