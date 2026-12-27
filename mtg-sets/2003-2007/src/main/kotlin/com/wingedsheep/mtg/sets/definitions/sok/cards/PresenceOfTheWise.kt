package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity

val PresenceOfTheWise = card("Presence of the Wise") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "You gain 2 life for each card in your hand."

    spell {
        effect = Effects.GainLife(DynamicAmounts.cardsInYourHand() * 2)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "23"
        artist = "Christopher Moeller"
        flavorText = "\"Humbly I bow. Silently I wait. Deeply I listen.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6aedb5a-48f5-47db-9469-14075e2b9269.jpg?1783944168"
    }
}
