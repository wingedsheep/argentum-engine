package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter


/**
 * Slay
 * {2}{B}
 * Instant
 * Destroy target green creature. It can't be regenerated.
 * Draw a card.
 */
val Slay = card("Slay") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Destroy target green creature. It can't be regenerated.\nDraw a card."
    spell {
        target(TargetFilter.Creature.withColor(Color.GREEN))
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets), noRegenerate = true)
        } then Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Ben Thompson"
        flavorText = "The elves had the edge in guile, skill, and valor. But in the end, only sheer numbers mattered."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/eccda747-2680-4793-8a13-35e49b4de12f.jpg"
    }
}
