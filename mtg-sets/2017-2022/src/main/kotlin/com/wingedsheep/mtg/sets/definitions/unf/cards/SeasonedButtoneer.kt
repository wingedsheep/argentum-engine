package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SeasonedButtoneer = card("Seasoned Buttoneer") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Employee"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "58"
        artist = "Tomek Larek"
        flavorText = "Everyone comments on the buttons, but few appreciate the pedals."
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d43a529-5005-463f-98f7-8931d955b07e.jpg?1783920592"
    }
}
