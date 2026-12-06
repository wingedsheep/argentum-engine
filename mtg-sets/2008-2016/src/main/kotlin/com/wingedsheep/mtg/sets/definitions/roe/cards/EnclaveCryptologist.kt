package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.levelStriation
import com.wingedsheep.sdk.dsl.levelUp
import com.wingedsheep.sdk.model.Rarity

/**
 * Enclave Cryptologist
 * {U}
 * Creature — Merfolk Wizard
 * 0/1
 *
 * Level up {1}{U} ({1}{U}: Put a level counter on this. Level up only as a sorcery.)
 * LEVEL 1-2 — 0/1, "{T}: Draw a card, then discard a card."
 * LEVEL 3+ — 0/1, "{T}: Draw a card."
 */
val EnclaveCryptologist = card("Enclave Cryptologist") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    oracleText = "Level up {1}{U} ({1}{U}: Put a level counter on this. Level up only as a sorcery.)\n" +
        "LEVEL 1-2\n0/1\n{T}: Draw a card, then discard a card.\n" +
        "LEVEL 3+\n0/1\n{T}: Draw a card."
    power = 0
    toughness = 1

    levelUp("{1}{U}")
    levelStriation(1, 2, power = 0, toughness = 1) {
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.DrawCards(1) then Patterns.Hand.discardCards(1)
        }
    }
    levelStriation(3, power = 0, toughness = 1) {
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.DrawCards(1)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "66"
        artist = "Igor Kieryluk"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20d3b541-40aa-469e-be97-20496a7632d4.jpg?1783941996"
        ruling("2010-06-15", "A creature's level is based on how many level counters it has on it, not how many times its level up ability has been activated or has resolved.")
    }
}
