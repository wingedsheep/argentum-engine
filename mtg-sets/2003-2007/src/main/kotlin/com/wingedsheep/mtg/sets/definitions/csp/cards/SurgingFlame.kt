package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ripple
import com.wingedsheep.sdk.model.Rarity

/**
 * Surging Flame
 * {1}{R}
 * Instant
 *
 * Ripple 4
 * Surging Flame deals 2 damage to any target.
 */
val SurgingFlame = card("Surging Flame") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Ripple 4 (When you cast this spell, you may reveal the top four cards of your library. " +
        "You may cast spells with the same name as this spell from among those cards without paying their " +
        "mana costs. Put the rest on the bottom of your library.)\n" +
        "Surging Flame deals 2 damage to any target."

    ripple(4)

    spell {
        val any = target(Targets.Any)
        effect = Effects.DealDamage(2, any)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9974a543-7429-458b-a24f-c84cbffbb54d.jpg?1783943335"
    }
}
