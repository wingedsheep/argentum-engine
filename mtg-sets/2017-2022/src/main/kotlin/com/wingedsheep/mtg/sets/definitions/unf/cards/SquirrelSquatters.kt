package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SquirrelSquatters = card("Squirrel Squatters") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Squirrel"
    power = 4
    toughness = 4
    oracleText = "When this creature enters, open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)\n" +
        "Whenever this creature attacks, create a 1/1 green Squirrel creature token that's tapped and attacking for each Attraction you've visited this turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.OpenAttraction()
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateToken(
            count = DynamicAmounts.attractionsVisitedThisTurn(),
            power = 1, toughness = 1, colors = setOf(Color.GREEN),
            creatureTypes = setOf("Squirrel"), tapped = true, attacking = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Andrea Radeck"
        flavorText = "Such plush accommodations."
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1ba935d-43b9-4661-8d2c-9e6b457c5b68.jpg?1783920546"
    }
}
