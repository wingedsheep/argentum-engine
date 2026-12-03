package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Horrifying Revelation
 * {B}
 * Sorcery
 * Target player discards a card, then mills a card.
 */
val HorrifyingRevelation = card("Horrifying Revelation") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player discards a card, then mills a card."

    spell {
        val player = target(Targets.Player)
        effect = Patterns.Hand.discardCards(1, player) then Patterns.Library.mill(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Shelly Wan"
        flavorText = "\"Ours is a glorious transmission! Behold a future where all bow to the Father of Machines.\"\n" +
            "—Isila, Priest of Sheoldred"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27ff5fbd-7ce8-4188-8228-0eab0d69a7a1.jpg?1783941384"
        ruling("2011-06-01", "If the player has no cards in their hand or no cards in their library, the other effect still happens.")
    }
}
