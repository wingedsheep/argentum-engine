package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DeadbeatAttendant = card("Deadbeat Attendant") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Employee"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Sebastian Giacobino"
        flavorText = "Some people will hire anyone with a pulse. Myra isn't that picky."
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d850c354-6737-4b72-a5bf-fd99f866259a.jpg?1783920586"
    }
}
