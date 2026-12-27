package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Gilacorn = card("Gilacorn") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Creature — Lizard"
    power = 1
    toughness = 1
    oracleText = "Deathtouch (Any amount of damage this deals to a creature is enough to destroy it.)"

    keywords(Keyword.DEATHTOUCH)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "231"
        artist = "Robin Olausson"
        flavorText = "For any creature to survive in the Si Wong Desert, they must be hardworking, extremely opportunistic, or both."
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7f90eef-2393-4e44-9895-00489d3eaa92.jpg?1783904782"
    }
}
