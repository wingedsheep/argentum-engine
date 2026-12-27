package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KoalaSheep = card("Koala-Sheep") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bear Sheep"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, you gain 3 life."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.GainLife(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Dee Nguyen"
        flavorText = "Koala-sheep can fall asleep anywhere, and often do."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7785ddfe-f8ae-473a-8064-549884c5aabc.jpg?1783904834"
    }
}
