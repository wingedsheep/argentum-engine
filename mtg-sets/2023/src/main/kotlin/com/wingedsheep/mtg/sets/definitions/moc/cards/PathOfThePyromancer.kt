package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val PathOfThePyromancer = card("Path of the Pyromancer") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Discard all the cards in your hand. Add {R} for each card discarded this way, then draw that many " +
        "cards plus one.\n" +
        "Will of the Planeswalkers — Starting with you, each player votes for planeswalk or chaos. If " +
        "planeswalk gets more votes, planeswalk. If chaos gets more votes or the vote is tied, chaos ensues."

    spell {
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND)
            discard(hand)
            run(Effects.AddMana(Color.RED, hand.count))
            run(Effects.DrawCards(DynamicAmount.Add(hand.count, DynamicAmounts.fixed(1))))
        } then
            // The vote happens even without a planar deck.
            Effects.Vote(listOf("Planeswalk", "Chaos"))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Dominik Mayer"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4eeaf326-4521-4508-8032-627677a82dd4.jpg?1783917281"
        ruling("2023-04-14", "If your hand is empty as Path of the Pyromancer resolves, you won’t add any mana, but you will draw a card.")
    }
}
