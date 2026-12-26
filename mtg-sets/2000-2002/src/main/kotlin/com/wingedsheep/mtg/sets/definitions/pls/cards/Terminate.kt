package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Terminate
 * {B}{R}
 * Instant
 * Destroy target creature. It can't be regenerated.
 */
val Terminate = card("Terminate") {
    manaCost = "{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "Destroy target creature. It can't be regenerated."
    spell {
        target(TargetFilter.Creature)
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets), noRegenerate = true)
        }
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "DiTerlizzi"
        flavorText = "Like his mother before him, Darigaaz gave his life defending Dominaria from the tyranny of self-styled \"gods.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/9/190ca502-672d-4cc0-b6e0-b9de517058d0.jpg"
    }
}
