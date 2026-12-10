package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Guttural Response
 * {R/G}
 * Instant
 *
 * Counter target blue instant spell.
 */
val GutturalResponse = card("Guttural Response") {
    manaCost = "{R/G}"
    typeLine = "Instant"
    oracleText = "Counter target blue instant spell."

    spell {
        target(TargetFilter.InstantSpellOnStack.withColor(Color.BLUE))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "208"
        artist = "Matt Cavotta"
        flavorText = "Wort had a raiding-bellow that could shatter steel, melt auras, and slice countermagic in half."
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0662ab6-b475-4b8d-ae77-a9b654e611da.jpg?1783942721"
    }
}
