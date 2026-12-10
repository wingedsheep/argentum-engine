package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Dream Salvage
 * {U/B}
 * Instant
 * Draw cards equal to the number of cards target opponent discarded this turn.
 *
 * The count is [DynamicAmounts.cardsDiscardedThisTurn] over [Player.TargetOpponent] — the
 * per-player discard tally (every discard site records into it, and it is a fact of the turn, so
 * a discarded card that has since left the graveyard still counts). Read on resolution.
 */
val DreamSalvage = card("Dream Salvage") {
    manaCost = "{U/B}"
    typeLine = "Instant"
    oracleText = "Draw cards equal to the number of cards target opponent discarded this turn."

    spell {
        target(Targets.Opponent)
        effect = Effects.DrawCards(DynamicAmounts.cardsDiscardedThisTurn(Player.TargetOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "160"
        artist = "Howard Lyon"
        flavorText = "Awylla tried hard to forget the horrors she had seen, but someone else had developed a keen interest in them."
        imageUri = "https://cards.scryfall.io/normal/front/c/a/cac999cc-c5c0-4309-a255-3eb7399af340.jpg?1783942732"
    }
}
