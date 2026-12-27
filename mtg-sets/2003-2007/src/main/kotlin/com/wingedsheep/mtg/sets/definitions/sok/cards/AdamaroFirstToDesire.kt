package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val AdamaroFirstToDesire = card("Adamaro, First to Desire") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spirit"
    oracleText = "Adamaro's power and toughness are each equal to the number of cards in the hand of the opponent with the most cards in hand."

    dynamicStats(DynamicAmounts.greatestAmongPlayers(DynamicAmounts.cardsInYourHand(), Player.EachOpponent))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "91"
        artist = "Paolo Parente"
        flavorText = "\"Beware Adamaro! In him all pain and anger is perfected.\"\n—Isao, Enlightened Bushi"
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2fa85ea-f5d5-4be3-a874-ce246c3e4245.jpg?1783944150"
    }
}
