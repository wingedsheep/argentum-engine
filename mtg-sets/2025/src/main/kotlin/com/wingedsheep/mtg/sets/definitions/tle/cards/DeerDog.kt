package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val DeerDog = card("Deer-Dog") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elk Dog"
    power = 1
    toughness = 3
    oracleText = "First strike (This creature deals combat damage before creatures without first strike.)"

    keywords(Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "Ionomycin"
        flavorText = "A predator once abundant in the dunes of ages past, now most commonly found as pets napping in the shady areas of the Misty Palms Oasis."
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54ec5233-6b27-4655-b68c-4c1aaf64d89b.jpg?1783904823"
    }
}
