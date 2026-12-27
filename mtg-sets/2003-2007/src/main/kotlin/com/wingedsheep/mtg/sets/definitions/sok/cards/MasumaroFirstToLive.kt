package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity

val MasumaroFirstToLive = card("Masumaro, First to Live") {
    manaCost = "{3}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Spirit"
    oracleText = "Masumaro's power and toughness are each equal to twice the number of cards in your hand."

    dynamicStats(DynamicAmounts.cardsInYourHand() * 2)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "Adam Rex"
        flavorText = "\"In the waning moments of war, humanity's most ancient ancestors return. But whose side shall they make their own?\"\n—Isao, Enlightened Bushi"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2c4625b7-c8b1-4fdf-af9f-935313436b35.jpg?1783944136"
    }
}
