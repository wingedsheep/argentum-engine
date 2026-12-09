package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Trapjaw Kelpie
 * {4}{G/U}{G/U}
 * Creature — Beast
 * 3/3
 * Flash
 * Persist
 */
val TrapjawKelpie = card("Trapjaw Kelpie") {
    manaCost = "{4}{G/U}{G/U}"
    colorIdentity = "GU"
    typeLine = "Creature — Beast"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.FLASH, Keyword.PERSIST)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "164"
        artist = "Lars Grant-West"
        flavorText = "Travelers in these waters leave a bit of themselves behind."
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62615f86-0431-4709-b41c-af43f7793fdb.jpg"
    }
}
