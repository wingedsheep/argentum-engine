package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Puncture Blast
 * {2}{R}
 * Instant
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * Puncture Blast deals 3 damage to any target.
 *
 * - Wither is printed on the spell itself; the damage pipeline reads a spell's printed keywords
 *   while it is on the stack, so the 3 damage to a creature arrives as three -1/-1 counters.
 */
val PunctureBlast = card("Puncture Blast") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "Puncture Blast deals 3 damage to any target."

    keywords(Keyword.WITHER)

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(3, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "60"
        artist = "Carl Critchlow"
        flavorText = "Gnarltrunk didn't remember having quite that many knotholes."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bf90b4d-98cf-4953-b6ae-c41d21ab559b.jpg?1783942682"
    }
}
