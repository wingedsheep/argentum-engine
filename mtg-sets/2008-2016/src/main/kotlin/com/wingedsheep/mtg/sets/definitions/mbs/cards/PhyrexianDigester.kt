package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Phyrexian Digester
 * {3}
 * Artifact Creature — Phyrexian Construct
 * 2/1
 * Infect
 */
val PhyrexianDigester = card("Phyrexian Digester") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Phyrexian Construct"
    power = 2
    toughness = 1
    oracleText = "Infect (This creature deals damage to creatures in the form of -1/-1 counters and to players in the form of poison counters.)"

    keywords(Keyword.INFECT)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Dave Allsop"
        flavorText = "\"Our cause will ripen in the fertile flesh of the unworthy.\"\n—Sheoldred, Whispering One"
        imageUri = "https://cards.scryfall.io/normal/front/f/9/f9112062-1a1b-462b-85d3-821ea91778b8.jpg?1783941367"
    }
}
