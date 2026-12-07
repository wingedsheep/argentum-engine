package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Deny Reality
 * {3}{U}{B}
 * Sorcery
 * Cascade
 * Return target permanent to its owner's hand.
 *
 * [Keyword.CASCADE] is display-only; the cascade itself is the `Triggers.self.isCast()` trigger
 * feeding [Effects.Cascade] — the same shape as `arb/cards/BituminousBlast.kt`.
 */
val DenyReality = card("Deny Reality") {
    manaCost = "{3}{U}{B}"
    colorIdentity = "BU"
    typeLine = "Sorcery"
    oracleText = "Cascade (When you cast this spell, exile cards from the top of your library until you " +
        "exile a nonland card that costs less. You may cast it without paying its mana cost. Put " +
        "the exiled cards on the bottom in a random order.)\n" +
        "Return target permanent to its owner's hand."

    keywords(Keyword.CASCADE)

    // Cascade — the cast trigger the keyword abbreviates.
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ReturnToHand(permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Jean-Sébastien Rossbach"
        imageUri = "https://cards.scryfall.io/normal/front/f/1/f138fe9f-3cb9-4f16-adc4-76fcb0c7e064.jpg"
    }
}
