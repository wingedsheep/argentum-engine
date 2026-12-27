package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KindlyCustomer = card("Kindly Customer") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Citizen"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, draw a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "Enishi"
        flavorText = "\"I've seen that girl in here quite a lot. Seems to me she has quite a little crush on you.\"\n—Iroh, to Zuko"
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84332812-367a-4ac4-9be5-2adc57562c9d.jpg?1783904835"
    }
}
