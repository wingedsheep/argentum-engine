package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lay Bare
 * {2}{U}{U}
 * Instant
 * Counter target spell. Look at its controller's hand.
 */
val LayBare = card("Lay Bare") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. Look at its controller's hand."

    spell {
        target(TargetFilter.SpellOnStack)
        // Look at the hand while the spell is still on the stack so `TargetController` reads
        // its controller (as Undermine does); countering moves the card to its owner's
        // graveyard, never to a hand, so the hand seen is identical either way.
        effect = Effects.LookAtHand(EffectTarget.TargetController) then Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Chippy"
        flavorText = "\"It's good to learn from your failures, but I prefer to learn from the failures of others.\"\n—Jace Beleren"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/0454c2a8-b17d-4cdf-8562-9a28bc6cf0be.jpg?1783941995"
    }
}
