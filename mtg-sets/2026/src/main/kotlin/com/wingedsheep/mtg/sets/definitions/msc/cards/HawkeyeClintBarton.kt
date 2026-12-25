package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val HawkeyeClintBarton = card("Hawkeye, Clint Barton") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Archer Hero"
    power = 3
    toughness = 5
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)"

    keywords(Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "518"
        artist = "Taurin Clarke"
        flavorText = "\"What can you do with arrows? A whole lot.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bdf5aed-0164-4b5c-9d4f-0c424c313235.jpg?1783903105"
    }
}
