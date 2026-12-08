package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Soul's Majesty
 * {4}{G}
 * Sorcery
 * Draw cards equal to the power of target creature you control.
 *
 * [DynamicAmounts.powerOf] reads the target's projected power at resolution (Wall of Reverence's
 * read). The creature is the spell's only target, so if it is illegal on resolution the spell
 * doesn't resolve and nothing is drawn.
 */
val SoulsMajesty = card("Soul's Majesty") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Draw cards equal to the power of target creature you control."

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.DrawCards(DynamicAmounts.powerOf(creature))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "92"
        artist = "Jesper Ejsing"
        flavorText = "An avatar he sculpts of wisdom and strength."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73c0d50f-7c2b-4d01-8ae0-8d945e726874.jpg?1783942473"
        ruling(
            "2009-02-01",
            "Soul's Majesty's only target is the creature. If that creature becomes an illegal target by the time Soul's Majesty would resolve, the entire spell doesn't resolve. You won't draw any cards.",
        )
    }
}
