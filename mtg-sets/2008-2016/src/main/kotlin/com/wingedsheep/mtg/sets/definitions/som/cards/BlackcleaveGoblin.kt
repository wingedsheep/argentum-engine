package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Blackcleave Goblin — Scars of Mirrodin #54
 * {3}{B} · Creature — Phyrexian Goblin Zombie · 2/1
 *
 * Haste
 * Infect
 */
val BlackcleaveGoblin = card("Blackcleave Goblin") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Goblin Zombie"
    power = 2
    toughness = 1
    oracleText = "Haste\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.HASTE, Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Nils Hamm"
        flavorText = "\"Bitten? Save time, amputate now.\"\n—Lephar, loxodon surgeon"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95986875-59f5-414f-867f-94f30cefa5d6.jpg?1783941734"
    }
}
