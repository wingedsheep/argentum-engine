package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Breakthrough — Torment #26
 * {X}{U} · Sorcery
 *
 * Draw four cards, then choose X cards in your hand and discard the rest.
 *
 * With X = 0 the whole hand is discarded; with X at least the hand size nothing is.
 */
val Breakthrough = card("Breakthrough") {
    manaCost = "{X}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw four cards, then choose X cards in your hand and discard the rest."

    spell {
        effect = Effects.DrawCards(4) then Effects.Pipeline {
            val hand = gather(Zone.HAND)
            val (_, rest) = chooseExactlySplit(
                DynamicAmounts.xValue(),
                from = hand,
                prompt = "Choose the cards to keep. You discard the rest of your hand.",
                selectedLabel = "Keep",
                remainderLabel = "Discard",
            )
            discard(rest)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "Gary Ruddell"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a59a2cea-3b65-43da-bc6e-0e3c82f25b3c.jpg?1783945165"
    }
}
