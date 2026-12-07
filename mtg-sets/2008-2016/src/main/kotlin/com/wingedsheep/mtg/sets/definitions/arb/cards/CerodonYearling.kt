package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Cerodon Yearling
 * {R}{W}
 * Creature — Beast
 * 2/2
 * Vigilance, haste
 */
val CerodonYearling = card("Cerodon Yearling") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "Vigilance, haste"

    keywords(Keyword.VIGILANCE, Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "96"
        artist = "Christopher Moeller"
        flavorText = "The unit of measurement used to chart a cerodon's growth is \"persons consumed.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6a85165-5aed-4e26-a314-1370d4638deb.jpg"
    }
}
