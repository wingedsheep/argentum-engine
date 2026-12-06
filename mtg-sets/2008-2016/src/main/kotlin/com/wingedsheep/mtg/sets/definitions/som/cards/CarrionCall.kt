package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Carrion Call — Scars of Mirrodin #115 (earliest printing)
 * {3}{G} · Instant
 *
 * Create two 1/1 green Phyrexian Insect creature tokens with infect.
 *
 * The token art is SOM's own Insect token, pinned explicitly because the synced sheet names it
 * "Insect" while the Oracle token is a "Phyrexian Insect".
 */
val CarrionCall = card("Carrion Call") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Create two 1/1 green Phyrexian Insect creature tokens with infect. " +
        "(They deal damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    spell {
        effect = Effects.CreateToken(
            count = 2,
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Phyrexian", "Insect"),
            keywords = setOf(Keyword.INFECT),
            imageUri = "https://cards.scryfall.io/normal/front/8/5/85f9e977-f718-41b2-b30b-77a9a17e9733.jpg?1783941681"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Adrian Smith"
        flavorText = "The natural order is out of order."
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bc3c1a8e-3bdb-42cf-9442-5de7e4670d66.jpg?1783941719"
    }
}
