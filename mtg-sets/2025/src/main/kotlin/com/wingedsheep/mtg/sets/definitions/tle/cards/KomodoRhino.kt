package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KomodoRhino = card("Komodo Rhino") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Rhino"
    power = 5
    toughness = 2
    oracleText = "Trample (This creature can deal excess combat damage to the player it's attacking.)"

    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "241"
        artist = "Alexander Forssberg"
        flavorText = "The Komodo Rhino embodies the spirit of Fire Nation soldiers. They are aggressive, disciplined, and feared."
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e2b84af1-b40b-476a-87b2-ee8e3a018171.jpg?1783904776"
    }
}
