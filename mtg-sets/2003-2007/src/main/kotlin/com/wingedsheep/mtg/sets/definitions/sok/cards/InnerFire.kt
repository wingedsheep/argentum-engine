package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val InnerFire = card("Inner Fire") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Add {R} for each card in your hand."

    spell {
        effect = Effects.AddMana(Color.RED, DynamicAmounts.cardsInYourHand())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Christopher Moeller"
        flavorText = "\"Heart of Sokenzan, I call to you! Lend me your fire.\""
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1d886a2-ae83-4d95-9ec0-582c563181e6.jpg?1783944146"
    }
}
