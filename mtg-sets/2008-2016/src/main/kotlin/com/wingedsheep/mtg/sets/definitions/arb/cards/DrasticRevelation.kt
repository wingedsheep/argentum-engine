package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Drastic Revelation
 * {2}{U}{B}{R}
 * Sorcery
 * Discard your hand. Draw seven cards, then discard three cards at random.
 *
 * Behold the Beyond's hand discard followed by Goblin Lore's draw-then-random-discard, in printed order.
 */
val DrasticRevelation = card("Drastic Revelation") {
    manaCost = "{2}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Sorcery"
    oracleText = "Discard your hand. Draw seven cards, then discard three cards at random."

    spell {
        effect = Patterns.Hand.discardHand() then
            Effects.DrawCards(7) then
            Patterns.Hand.discardRandom(3)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "111"
        artist = "Trevor Claxton"
        flavorText = "Every disaster holds mystery, for lack of a sane witness."
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90f1f430-d6a5-4380-95f2-9e0fc9e81597.jpg?1783942416"
    }
}
