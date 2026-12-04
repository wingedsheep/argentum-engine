package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Cystbearer
 * {2}{G}
 * Creature — Phyrexian Beast
 * 2/3
 *
 * Infect
 */
val Cystbearer = card("Cystbearer") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Phyrexian Beast"
    power = 2
    toughness = 3
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Kev Walker"
        flavorText = "Phyrexia strives to simulate natural life, but it can't resist improving on the design."
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6c10302-f0b3-4076-ae5c-a8c8c09a7d41.jpg?1783941719"
    }
}
