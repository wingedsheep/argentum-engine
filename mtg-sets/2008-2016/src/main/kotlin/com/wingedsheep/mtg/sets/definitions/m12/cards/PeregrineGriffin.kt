package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Peregrine Griffin
 * {4}{W}
 * Creature — Griffin
 * 2 / 4
 *
 * Flying
 * First strike (This creature deals combat damage before creatures without first strike.)
 */
val PeregrineGriffin = card("Peregrine Griffin") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    oracleText = "Flying\nFirst strike (This creature deals combat damage before creatures without first strike.)"
    power = 2
    toughness = 4

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "29"
        artist = "Steve Prescott"
        flavorText = "A griffin is not just an eagle's wings and a lion's claws. It is also the fiercest of hearts."
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0296eaa6-f9fe-4fb8-af9c-04928d99e2e2.jpg"
    }
}
