package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SabertoothWyvern = card("Sabertooth Wyvern") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Drake"
    power = 3
    toughness = 2
    oracleText = "Flying, first strike"

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "99"
        artist = "Keith Parkinson"
        flavorText = "Most creatures grow out of their baby teeth, but sabertooth wyverns grow into theirs."
        imageUri = "https://cards.scryfall.io/normal/front/8/4/84c1d384-d341-4bab-bf71-5dbcf76d51e8.jpg?1783946508"
    }
}
