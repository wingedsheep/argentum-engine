package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ComplaintsClerk = card("Complaints Clerk") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Sloth Beast Employee"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)\n" +
        "Whenever you roll a 1, create a 1/1 white Clown Robot artifact creature token."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    triggeredAbility {
        trigger = Triggers.you.rollsDie(1, 1)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, colors = setOf(Color.WHITE),
            creatureTypes = setOf("Clown", "Robot"), artifactToken = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Michael Phillippi"
        flavorText = "The longest lines in the park."
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c733e915-aead-4f82-92d0-37eabbfd0017.jpg?1783920617"
    }
}
