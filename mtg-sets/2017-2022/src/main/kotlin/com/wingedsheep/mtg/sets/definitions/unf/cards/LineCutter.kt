package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val LineCutter = card("Line Cutter") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue Guest"
    power = 3
    toughness = 4
    oracleText = "When this creature enters, roll to visit your Attractions."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.RollToVisit()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "80"
        artist = "Paolo Parente"
        flavorText = "Waiting is for chumps with flimsy spacesuits."
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d07ddf4-e86f-406e-a31b-47aede5a97c6.jpg?1783920580"
    }
}
