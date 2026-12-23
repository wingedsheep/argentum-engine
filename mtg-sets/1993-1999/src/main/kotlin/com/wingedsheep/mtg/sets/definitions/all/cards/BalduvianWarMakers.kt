package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BalduvianWarMakers = card("Balduvian War-Makers") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Barbarian"
    power = 3
    toughness = 3
    oracleText = "Haste\n" +
        "Rampage 1 (Whenever this creature becomes blocked, it gets +1/+1 until end of turn for each " +
        "creature blocking it beyond the first.)"

    keywords(Keyword.HASTE)
    rampage(1)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "66a"
        artist = "Mike Kimble"
        flavorText = "\"Those mewling Barbarians will cower before my righteous steel!\"\n—General Varchild"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/12fd561e-6a26-4140-a033-1204f5dda5f3.jpg?1783947180"
    }
}
