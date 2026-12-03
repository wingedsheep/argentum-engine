package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Priests of Norn
 * {2}{W}
 * Creature — Phyrexian Cleric
 * 1/4
 *
 * Vigilance
 * Infect
 */
val PriestsOfNorn = card("Priests of Norn") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Cleric"
    power = 1
    toughness = 4
    oracleText = "Vigilance\n" +
        "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.VIGILANCE, Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Igor Kieryluk"
        flavorText = "\"May our blessings sever the tongues of the forsaken.\"\n—Elesh Norn, Grand Cenobite"
        imageUri = "https://cards.scryfall.io/normal/front/a/9/a978c49d-483a-42fe-971c-858288d07e40.jpg?1783941395"
    }
}
