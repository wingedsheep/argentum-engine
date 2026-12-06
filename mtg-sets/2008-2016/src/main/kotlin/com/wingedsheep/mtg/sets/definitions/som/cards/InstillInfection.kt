package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Instill Infection — Scars of Mirrodin #68
 * {3}{B} · Instant
 *
 * Put a -1/-1 counter on target creature.
 * Draw a card.
 */
val InstillInfection = card("Instill Infection") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Put a -1/-1 counter on target creature.\nDraw a card."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "68"
        artist = "Chris Rahn"
        flavorText = "\"The results of our ninth inoculation were the same. The specimen was, of course, euthanized before the contagion could spread.\"\n—Vedalken research notes"
        imageUri = "https://cards.scryfall.io/normal/front/8/2/82ef2567-f798-4447-9735-c7c0d88aba85.jpg?1783941730"
    }
}
