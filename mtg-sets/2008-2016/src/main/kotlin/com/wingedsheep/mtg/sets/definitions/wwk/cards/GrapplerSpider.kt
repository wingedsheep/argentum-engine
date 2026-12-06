package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Grappler Spider
 * {1}{G}
 * Creature — Spider
 * 2/1
 * Reach
 */
val GrapplerSpider = card("Grappler Spider") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 2
    toughness = 1
    oracleText = "Reach (This creature can block creatures with flying.)"

    keywords(Keyword.REACH)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Austin Hsu"
        flavorText = "Creatures of the air wisely avoid the darkest regions of Guul Draz—which is why " +
            "grappler spiders inhabit the few places touched by the sun's rays."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2324d0b-ac63-45e5-ba27-a643c61538c7.jpg"
    }
}
