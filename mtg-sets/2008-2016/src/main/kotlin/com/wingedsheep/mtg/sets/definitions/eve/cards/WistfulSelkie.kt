package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Wistful Selkie
 * {G/U}{G/U}{G/U}
 * Creature — Merfolk Wizard
 * 2/2
 * When this creature enters, draw a card.
 */
val WistfulSelkie = card("Wistful Selkie") {
    manaCost = "{G/U}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Merfolk Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, draw a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "165"
        artist = "Mark Tedin"
        flavorText = "Selkies call to a sea they never swam, in a tongue they never spoke, with a song " +
            "they never learned."
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d3e6feb-3d78-4463-9315-5ba27ab33733.jpg"
    }
}
