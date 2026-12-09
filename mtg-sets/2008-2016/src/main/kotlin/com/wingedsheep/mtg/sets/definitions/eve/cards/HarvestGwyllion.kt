package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Harvest Gwyllion
 * {2}{W/B}{W/B}
 * Creature — Hag
 * 2/4
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 */
val HarvestGwyllion = card("Harvest Gwyllion") {
    manaCost = "{2}{W/B}{W/B}"
    colorIdentity = "BW"
    typeLine = "Creature — Hag"
    power = 2
    toughness = 4
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)"

    keywords(Keyword.WITHER)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "90"
        artist = "Nils Hamm"
        flavorText = "\"She speaks only in vile epithets, spitting out curses and obscenities that harm others " +
            "just by the hearing.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a0491d1-343d-453e-aa52-a3d3daa1478e.jpg"
    }
}
