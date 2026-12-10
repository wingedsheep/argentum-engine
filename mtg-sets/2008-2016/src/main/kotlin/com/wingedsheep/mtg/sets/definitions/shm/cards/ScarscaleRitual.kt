package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Scarscale Ritual
 * {1}{U/B}
 * Sorcery
 *
 * As an additional cost to cast this spell, put a -1/-1 counter on a creature you control.
 * Draw two cards.
 */
val ScarscaleRitual = card("Scarscale Ritual") {
    manaCost = "{1}{U/B}"
    colorIdentity = "UB"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, put a -1/-1 counter on a creature you control.\n" +
        "Draw two cards."

    additionalCost(Costs.additional.PutCountersOnPermanent(CounterType.MINUS_ONE_MINUS_ONE))

    spell {
        effect = Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "175"
        artist = "Richard Sardinha"
        flavorText = "Some words are too important to trust to something as fragile as memory."
        imageUri = "https://cards.scryfall.io/normal/front/7/1/71d3f64a-ffb9-4f66-91c0-463b5d2d381b.jpg?1783942729"
        ruling("2008-05-01", "If you don't control any creatures, you can't cast Scarscale Ritual.")
    }
}
