package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Pulling Teeth — Morningtide #75
 * {1}{B} · Sorcery
 *
 * Clash with an opponent. If you win, target player discards two cards. Otherwise, that player
 * discards a card.
 *
 * The target player is chosen on cast; the clash opponent is chosen on resolution and need not
 * be the same player (2008-04-01 ruling).
 */
val PullingTeeth = card("Pulling Teeth") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Clash with an opponent. If you win, target player discards two cards. Otherwise, that player " +
        "discards a card. (Each clashing player reveals the top card of their library, then puts that card on " +
        "their choice of the top or bottom. A player wins if their card had a greater mana value.)"

    spell {
        val player = target(Targets.Player)
        effect = Patterns.Mechanic.clash(
            ifYouWin = Effects.Discard(2, player),
            otherwise = Effects.Discard(1, player)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Jim Pavelec"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cdce79d-c8a6-4172-8211-7cf2dcb8bf2d.jpg?1783942790"
        ruling("2008-04-01", "The opponent you clash with doesn't have to be the player targeted by Pulling Teeth.")
    }
}
