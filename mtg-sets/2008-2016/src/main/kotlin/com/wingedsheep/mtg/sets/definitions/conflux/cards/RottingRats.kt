package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity

/**
 * Rotting Rats
 * {1}{B}
 * Creature — Zombie Rat
 * 1/1
 * When this creature enters, each player discards a card.
 * Unearth {1}{B}
 */
val RottingRats = card("Rotting Rats") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie Rat"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, each player discards a card.\n" +
        "Unearth {1}{B} ({1}{B}: Return this card from your graveyard to the battlefield. It gains " +
        "haste. Exile it at the beginning of the next end step or if it would leave the battlefield. " +
        "Unearth only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.EachPlayerDiscards(1)
    }

    unearth("{1}{B}")

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Dave Allsop"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34dea310-8738-4fd9-b790-0361afe1e150.jpg?1783942482"
    }
}
