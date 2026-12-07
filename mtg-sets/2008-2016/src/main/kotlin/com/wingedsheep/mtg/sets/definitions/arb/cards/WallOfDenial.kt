package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Wall of Denial
 * {1}{W}{U}
 * Creature — Wall
 * 0/8
 * Defender, flying
 * Shroud (This creature can't be the target of spells or abilities.)
 */
val WallOfDenial = card("Wall of Denial") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature \u2014 Wall"
    power = 0
    toughness = 8
    oracleText = "Defender, flying\nShroud (This creature can't be the target of spells or abilities.)"

    keywords(Keyword.DEFENDER, Keyword.FLYING, Keyword.SHROUD)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Howard Lyon"
        flavorText = "It provides what every discerning mage requires\u2014time to think."
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dd66cb50-6ef5-4b1f-b6c3-ad1210d2d380.jpg"
    }
}
