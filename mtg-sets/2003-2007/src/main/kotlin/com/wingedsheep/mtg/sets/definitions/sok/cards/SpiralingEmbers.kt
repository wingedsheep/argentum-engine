package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpiralingEmbers = card("Spiraling Embers") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery — Arcane"
    oracleText = "Spiraling Embers deals damage to any target equal to the number of cards in your hand."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.cardsInYourHand(), t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116"
        artist = "Chippy"
        flavorText = "The akki knew to stay indoors on the days the oni flew their kites."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73503423-30d8-42bc-a697-6d986e4945c8.jpg?1783944143"
    }
}
