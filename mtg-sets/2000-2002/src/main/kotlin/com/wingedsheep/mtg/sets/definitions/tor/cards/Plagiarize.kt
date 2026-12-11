package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Plagiarize — Torment #44 (canonical printing)
 * {3}{U} · Instant
 *
 * Until end of turn, if target player would draw a card, instead that player skips that draw and
 * you draw a card.
 *
 * A turn-long draw shield aimed at the target (`Effects.ReplaceDrawsThisTurn`): every draw that
 * player would make this turn — each card of a multi-card draw separately — becomes a draw of yours.
 */
val Plagiarize = card("Plagiarize") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, if target player would draw a card, instead that player skips that draw and you draw a card."

    spell {
        val player = target(Targets.Player)
        effect = Effects.ReplaceDrawsThisTurn(Effects.DrawCards(1), player = player)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "44"
        artist = "Ben Thompson"
        flavorText = "\"Are you thinking what I'm thinking?\""
        imageUri = "https://cards.scryfall.io/normal/front/3/3/333bbcba-19a7-4307-abe7-7cffa3569e4d.jpg"
    }
}
