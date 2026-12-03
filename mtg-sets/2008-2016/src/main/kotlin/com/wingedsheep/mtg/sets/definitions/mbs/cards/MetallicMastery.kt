package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Metallic Mastery
 * {2}{R}
 * Sorcery
 * Gain control of target artifact until end of turn. Untap that artifact.
 * It gains haste until end of turn.
 */
val MetallicMastery = card("Metallic Mastery") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Gain control of target artifact until end of turn. Untap that artifact. It gains haste until end of turn."

    spell {
        val artifact = target(TargetFilter.Artifact)
        effect = Effects.GainControl(artifact, Duration.EndOfTurn) then
            Effects.Untap(artifact) then
            Effects.GrantKeyword(Keyword.HASTE, artifact)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "71"
        artist = "Erica Yang"
        flavorText = "\"All will be reforged in the fires of glory.\"\n—Urabrask the Hidden"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b939ded0-7033-4fee-864c-9e235d8720bb.jpg?1783941377"
    }
}
