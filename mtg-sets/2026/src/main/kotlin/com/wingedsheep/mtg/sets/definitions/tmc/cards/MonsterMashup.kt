package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MonsterMashup = card("Monster Mashup") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Werewolf Fish Zombie Vampire"
    power = 4
    toughness = 3
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "Menace (This creature can't be blocked except by two or more creatures.)"

    keywords(Keyword.REACH, Keyword.MENACE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Nathaniel Himawan"
        flavorText = "\"Yes! It knows how to destroy! My secret concern is, does it know how to obey?\"\n—Krang"
        imageUri = "https://cards.scryfall.io/normal/front/e/2/e27bc544-ff5f-405c-914e-b727341b776e.jpg?1783904137"
    }
}
