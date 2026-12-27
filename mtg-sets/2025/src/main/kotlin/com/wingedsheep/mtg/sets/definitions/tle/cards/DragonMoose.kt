package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DragonMoose = card("Dragon Moose") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon Elk"
    power = 3
    toughness = 3
    oracleText = "Haste (This creature can attack and {T} as soon as it comes under your control.)"

    keywords(Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "235"
        artist = "Daniel Romanovsky"
        flavorText = "Noble passengers require noble transportation."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd61f469-5377-4bc1-a42b-dd66ca4ede1d.jpg?1783904780"
    }
}
