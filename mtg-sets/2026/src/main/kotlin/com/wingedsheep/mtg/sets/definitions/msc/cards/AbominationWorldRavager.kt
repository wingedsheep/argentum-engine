package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayhem
import com.wingedsheep.sdk.model.Rarity

val AbominationWorldRavager = card("Abomination, World Ravager") {
    manaCost = "{7}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Gamma Berserker Villain"
    power = 10
    toughness = 10
    oracleText = "Menace, trample\n" +
        "Mayhem {4}{R} (You may cast this card from your graveyard for {4}{R} if you discarded it this " +
        "turn. Timing rules still apply.)"

    keywords(Keyword.MENACE, Keyword.TRAMPLE)

    mayhem("{4}{R}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Pavel Kolomeyets"
        flavorText = "\"You brainless fool! You've set me free!\""
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fddd2e68-8e1e-4162-a2c7-49da2c86d471.jpg?1783903286"
    }
}
