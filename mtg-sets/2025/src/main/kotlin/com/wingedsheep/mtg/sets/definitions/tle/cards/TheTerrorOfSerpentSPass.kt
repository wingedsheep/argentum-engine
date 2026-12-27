package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TheTerrorOfSerpentSPass = card("The Terror of Serpent's Pass") {
    manaCost = "{5}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Serpent"
    power = 8
    toughness = 8
    oracleText = "Hexproof (This creature can't be the target of spells or abilities your opponents control.)"

    keywords(Keyword.HEXPROOF)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "225"
        artist = "Douzen"
        flavorText = "\"I think I just figured out why they call it the Serpent's Pass!\"\n—Sokka"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f7569861-5b68-4265-bb45-3d54992bfe66.jpg?1783904783"
    }
}
