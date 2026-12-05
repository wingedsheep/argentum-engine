package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Join the Ranks
 * {3}{W}
 * Instant
 * Create two 1/1 white Soldier Ally creature tokens.
 *
 * Plain [Effects.CreateToken] — no name or art baked in, so the Soldier Ally resolves through the
 * set's own `tokenArt` layer.
 */
val JoinTheRanks = card("Join the Ranks") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Create two 1/1 white Soldier Ally creature tokens."

    spell {
        effect = Effects.CreateToken(
            count = 2,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Soldier", "Ally"),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "9"
        artist = "Kekai Kotaki"
        flavorText = "Expeditionary houses are notorious for their rivalries. But when adventurers meet in the " +
            "wilderness, the instinct for mutual survival outweighs petty grudges."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e27e2eb4-d48b-43c3-bd19-e1748f310c54.jpg"
    }
}
