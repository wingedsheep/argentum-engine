package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Overbeing of Myth
 * {G/U}{G/U}{G/U}{G/U}{G/U}
 * Creature — Spirit Avatar
 * * / *
 * Overbeing of Myth's power and toughness are each equal to the number of cards in your hand.
 * At the beginning of your draw step, draw an additional card.
 */
val OverbeingOfMyth = card("Overbeing of Myth") {
    manaCost = "{G/U}{G/U}{G/U}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Spirit Avatar"
    oracleText = "Overbeing of Myth's power and toughness are each equal to the number of cards in your hand.\n" +
        "At the beginning of your draw step, draw an additional card."

    dynamicStats(DynamicAmounts.cardsInYourHand())

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.DRAW)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "157"
        artist = "Chippy"
        flavorText = "\"She walks among us unseen, learning from our imperfections.\"\n—*The Seer's Parables*"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/11bbc404-a456-4a4b-af88-23921d80d671.jpg?1783942659"
    }
}
