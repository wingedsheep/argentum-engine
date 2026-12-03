package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Glistener Elf
 * {G}
 * Creature — Phyrexian Elf Warrior
 * 1/1
 *
 * Infect
 */
val GlistenerElf = card("Glistener Elf") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Elf Warrior"
    power = 1
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "111"
        artist = "Steve Argyle"
        flavorText = "\"Beg me for life, and I will fill you with the glory of Phyrexian perfection.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b94f4c6-b518-43b3-be52-e889d1f3ea38.jpg?1783941301"
    }
}
