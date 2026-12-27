package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TurtleSeals = card("Turtle-Seals") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Turtle Seal"
    power = 2
    toughness = 4
    oracleText = "Vigilance (Attacking doesn't cause this creature to tap.)"

    keywords(Keyword.VIGILANCE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "226"
        artist = "Gemi"
        flavorText = "Their underwater ice caves weave throughout the north pole, providing traversal for those willing to brave the cold."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a144e7f-e0f7-4346-a4e8-f4a358c3b4a9.jpg?1783904784"
    }
}
