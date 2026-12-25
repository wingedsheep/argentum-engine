package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TheWhizzerClassicSpeedster = card("The Whizzer, Classic Speedster") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "First strike, haste"

    keywords(Keyword.FIRST_STRIKE, Keyword.HASTE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "710"
        artist = "Julian Totino Tedesco"
        flavorText = "In the Golden Age, he fought alongside the mightiest heroes in the All-Winners Squad. He's slowed down since then but, as is the case with many heroes, retirement didn't quite take."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77134e93-4c03-476b-ab60-d8fb48f7a74f.jpg?1783903042"
    }
}
