package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RadRascal = card("Rad Rascal") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Devil Employee"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "121"
        artist = "Dmitry Burmak"
        flavorText = "\"Rent a scooter and be just like Devil K. Nevil! Just don't go faster than the speed limit. Or jump over anything. Or catch on fire. Or break every bone in your body multiple times. Other than that, just like him!\""
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18961324-dbfb-4491-af66-ba8ccfbc94f4.jpg?1783920562"
    }
}
