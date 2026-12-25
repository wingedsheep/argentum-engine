package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ripple
import com.wingedsheep.sdk.model.Rarity

/**
 * Surging Dementia
 * {1}{B}
 * Sorcery
 *
 * Ripple 4
 * Target player discards a card.
 */
val SurgingDementia = card("Surging Dementia") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Ripple 4 (When you cast this spell, you may reveal the top four cards of your library. " +
        "You may cast spells with the same name as this spell from among those cards without paying their " +
        "mana costs. Put the rest on the bottom of your library.)\n" +
        "Target player discards a card."

    ripple(4)

    spell {
        val player = target(Targets.Player)
        effect = Effects.Discard(1, player)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72"
        artist = "Hideaki Takamura"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eb7cb72-24f7-433b-9858-26009189daaa.jpg?1783943345"
    }
}
