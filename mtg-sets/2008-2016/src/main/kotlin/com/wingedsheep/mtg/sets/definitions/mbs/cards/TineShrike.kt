package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Tine Shrike
 * {3}{W}
 * Creature — Phyrexian Bird
 * 2/1
 *
 * Flying
 * Infect
 */
val TineShrike = card("Tine Shrike") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Bird"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.FLYING, Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "17"
        artist = "Adrian Smith"
        flavorText = "A new bird of prey—one that hunts sentience."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/845b665e-8236-4ab9-bee4-414f075461d2.jpg?1783941390"
    }
}
