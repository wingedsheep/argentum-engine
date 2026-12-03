package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Scourge Servant — Mirrodin Besieged #54
 * {4}{B} · Creature — Phyrexian Zombie · 3/3
 *
 * Infect
 */
val ScourgeServant = card("Scourge Servant") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Zombie"
    power = 3
    toughness = 3
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "54"
        artist = "Daarken"
        flavorText = "\"The union of the oil and necrogen has produced many pleasing reactions.\"\n—Sheoldred, Whispering One"
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45ded51b-2ced-46d6-a1d4-0f49d4b1ed2d.jpg?1783941381"
    }
}
