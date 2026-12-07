package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Messenger Falcons
 * {2}{G/U}{W}
 * Creature — Bird
 * 2/2
 * Flying
 * When this creature enters, draw a card.
 */
val MessengerFalcons = card("Messenger Falcons") {
    manaCost = "{2}{G/U}{W}"
    colorIdentity = "GUW"
    typeLine = "Creature — Bird"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "When this creature enters, draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "145"
        artist = "David Palumbo"
        flavorText = "So many aven had died scouting the distant fronts that the knight-captains recruited Nayan " +
            "falcons as couriers."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f088f625-9c72-4949-8e53-c2313397a197.jpg"
    }
}
