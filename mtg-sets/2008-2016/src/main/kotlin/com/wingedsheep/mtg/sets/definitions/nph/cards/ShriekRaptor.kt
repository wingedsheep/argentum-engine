package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Shriek Raptor
 * {3}{W}{W}
 * Creature — Phyrexian Bird
 * 2/3
 *
 * Flying
 * Infect
 */
val ShriekRaptor = card("Shriek Raptor") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Bird"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.FLYING, Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "Efrem Palacios"
        flavorText = "\"That's no glint hawk. The skies have changed for the worse.\"\n—Ria Ivor, White Sun partisan"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73071a3b-9329-418e-9285-fa4765463d1f.jpg?1783941323"
    }
}
