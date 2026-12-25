package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SpellgorgerBarbarian = card("Spellgorger Barbarian") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Nightmare Barbarian"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, discard a card at random.\n" +
        "When this creature leaves the battlefield, draw a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Hand.discardRandom(1)
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Mark Romanoski"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/043fcf80-dd20-4cc2-a0d5-4bb22b8b0789.jpg"
    }
}
