package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Merrow Witsniper — Morningtide #40
 * {U} · Creature — Merfolk Rogue · 1/1
 *
 * When this creature enters, target player mills a card.
 */
val MerrowWitsniper = card("Merrow Witsniper") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, target player mills a card."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val player = target(Targets.Player)
        effect = Patterns.Library.mill(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "40"
        artist = "Steve Prescott"
        flavorText = "\"The world above the waterline must be monitored—and, when necessary, adjusted.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5b4e77f-012f-47f4-8b44-930148250b1d.jpg"
    }
}
