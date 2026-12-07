package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Sanity Gnawers
 * {1}{B}{R}
 * Creature — Rat
 * 1/1
 * When this creature enters, target player discards a card at random.
 */
val SanityGnawers = card("Sanity Gnawers") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Rat"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, target player discards a card at random."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Patterns.Hand.discardRandom(1, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "44"
        artist = "Pete Venters"
        flavorText = "The last thought to go through their victim's mind is the one they tear out through the scalp."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c088d28d-16c2-4dd2-b036-946dfdb8ec98.jpg"
    }
}
