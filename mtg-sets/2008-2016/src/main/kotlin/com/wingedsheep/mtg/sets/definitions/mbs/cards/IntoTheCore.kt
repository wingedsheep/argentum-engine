package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Into the Core
 * {2}{R}{R}
 * Instant
 * Exile two target artifacts.
 */
val IntoTheCore = card("Into the Core") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Exile two target artifacts."

    spell {
        targets(TargetFilter.Artifact, count = 2)
        effect = Effects.ForEachTarget(Effects.Exile(EffectTarget.ContextTarget(0)))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Whit Brachna"
        flavorText = "\"They believe they're driving us back, but we're leading them to their doom.\"\n—Kethek, furnace stoker"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cb91ecb-1962-4cd1-80c1-c9e2485822ae.jpg"
    }
}
