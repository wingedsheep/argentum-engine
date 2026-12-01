package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Glissa's Scorn
 * {1}{G}
 * Instant
 * Destroy target artifact. Its controller loses 1 life.
 */
val GlissasScorn = card("Glissa's Scorn") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Destroy target artifact. Its controller loses 1 life."

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Destroy(t) then Effects.LoseLife(1, EffectTarget.TargetController)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "110"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f11187c1-de35-4e85-87c3-656f978b2d7e.jpg?1783941302"
    }
}
