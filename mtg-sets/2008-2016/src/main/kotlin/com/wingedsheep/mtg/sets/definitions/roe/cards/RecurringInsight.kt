package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Recurring Insight — Rise of the Eldrazi #82 (canonical printing)
 * {4}{U}{U} · Sorcery
 *
 * Draw cards equal to the number of cards in target opponent's hand.
 * Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your
 * next upkeep, you may cast this card from exile without paying its mana cost.)
 *
 * The opponent's hand is counted at resolution; the rebound cast picks a fresh target opponent.
 */
val RecurringInsight = card("Recurring Insight") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw cards equal to the number of cards in target opponent's hand.\n" +
        "Rebound (If you cast this spell from your hand, exile it as it resolves. At the beginning of your next upkeep, you may cast this card from exile without paying its mana cost.)"

    keywords(Keyword.REBOUND)

    spell {
        target(Targets.Opponent)
        effect = Effects.DrawCards(DynamicAmounts.count(Player.TargetOpponent, Zone.HAND))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Zoltan Boros & Gabor Szikszai"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db92d00c-e5eb-4e69-9ebc-fec6d9c0f71e.jpg?1783941992"
    }
}
