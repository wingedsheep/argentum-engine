package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Blightwidow — Mirrodin Besieged #77
 * {3}{G} · Creature — Phyrexian Spider · 2/4
 *
 * Reach
 * Infect
 */
val Blightwidow = card("Blightwidow") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Spider"
    power = 2
    toughness = 4
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.REACH, Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "77"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26da4278-ba44-4555-8837-e24627b46533.jpg?1783941376"
    }
}
