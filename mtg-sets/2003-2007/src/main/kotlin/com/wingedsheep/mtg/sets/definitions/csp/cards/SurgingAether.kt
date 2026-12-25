package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ripple
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Surging Aether
 * {3}{U}
 * Instant
 *
 * Ripple 4
 * Return target permanent to its owner's hand.
 */
val SurgingAether = card("Surging Aether") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Ripple 4 (When you cast this spell, you may reveal the top four cards of your library. " +
        "You may cast spells with the same name as this spell from among those cards without paying their " +
        "mana costs. Put the rest on the bottom of your library.)\n" +
        "Return target permanent to its owner's hand."

    ripple(4)

    spell {
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.ReturnToHand(permanent)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfba9fc2-8746-4693-bb75-01b5d78f7fee.jpg?1783943354"
    }
}
