package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Caress of Phyrexia — New Phyrexia #53
 * {3}{B}{B} · Sorcery
 */
val CaressOfPhyrexia = card("Caress of Phyrexia") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Target player draws three cards, loses 3 life, and gets three poison counters."

    spell {
        val player = target(Targets.Player)
        effect = Effects.DrawCards(3, player) then
            Effects.LoseLife(3, player) then
            Effects.AddCounters(CounterType.POISON, 3, player)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Karl Kopinski"
        flavorText = "\"I am weak. Make . . . me . . . ideal.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5ef987ad-a3dc-4ef5-90ec-9a8cfa95965b.jpg?1783941315"
    }
}
