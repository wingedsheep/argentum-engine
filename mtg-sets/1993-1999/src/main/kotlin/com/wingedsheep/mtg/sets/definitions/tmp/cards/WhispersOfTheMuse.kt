package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

/**
 * Whispers of the Muse — Tempest #103
 * {U} · Instant
 *
 * Buyback {5} (You may pay an additional {5} as you cast this spell. If you do, put this card into
 * your hand as it resolves.)
 * Draw a card.
 */
val WhispersOfTheMuse = card("Whispers of the Muse") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Buyback {5} (You may pay an additional {5} as you cast this spell. If you do, put this card " +
        "into your hand as it resolves.)\n" +
        "Draw a card."

    keywordAbility(KeywordAbility.buyback("{5}"))

    spell {
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "103"
        artist = "Quinton Hoover"
        flavorText = "\"I followed her song only to find it was a dirge.\"\n" +
            "—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/75c5cfd1-3f7c-4250-a84d-8db83c6d7eb7.jpg?1783946647"
    }
}
