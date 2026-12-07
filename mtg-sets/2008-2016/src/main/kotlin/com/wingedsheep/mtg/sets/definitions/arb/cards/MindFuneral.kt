package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Mind Funeral — Alara Reborn #26
 * {1}{U}{B} · Sorcery
 *
 * Target opponent reveals cards from the top of their library until four land cards are revealed.
 * That player puts all cards revealed this way into their graveyard.
 *
 * Canonical printing: Alara Reborn, the card's first printing.
 *
 * Mirko Vosk's `gatherUntilMatch(count = 4)` walk aimed at the targeted opponent: every revealed
 * card — the four lands included — goes to that player's graveyard, and with fewer than four lands
 * left the walk runs the whole library out into the graveyard, per the ruling.
 */
val MindFuneral = card("Mind Funeral") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "Target opponent reveals cards from the top of their library until four land cards are revealed. " +
        "That player puts all cards revealed this way into their graveyard."

    spell {
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val (_, allRevealed) = gatherUntilMatch(
                GameObjectFilter.Land,
                player = opponent.asPlayer,
                count = DynamicAmounts.fixed(4)
            )
            reveal(allRevealed)
            toGraveyard(allRevealed, player = opponent.asPlayer)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "26"
        artist = "rk post"
        flavorText = "\"The soul is only as eternal as I say it is.\"\n—Sharuum the Hegemon"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/335168b9-bc12-4459-9b7e-56f568a8887a.jpg"
        ruling(
            "2009-05-01",
            "The four land cards, as well as all the other cards revealed during this process, are put into " +
                "the graveyard. If there aren't four land cards left in the targeted opponent's library, that " +
                "player's entire library is put into the graveyard."
        )
    }
}
