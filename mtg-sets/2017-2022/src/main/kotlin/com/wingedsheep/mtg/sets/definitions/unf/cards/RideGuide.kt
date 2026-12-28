package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RideGuide = card("Ride Guide") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Employee"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "José Parodi"
        flavorText = "\"When riding Erebos's Whip, remember to keep your arms, legs, and any strange flailing appendages inside the vehicle at all times.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/5/3541f80d-f4f2-4a2a-8e17-1d6835e24469.jpg?1783920608"
    }
}
