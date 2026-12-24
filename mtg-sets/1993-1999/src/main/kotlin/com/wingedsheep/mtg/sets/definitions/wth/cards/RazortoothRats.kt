package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RazortoothRats = card("Razortooth Rats") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Rat"
    power = 2
    toughness = 1
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)"

    keywords(Keyword.FEAR)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Brian Horton"
        flavorText = "\"Men and rats both hunger: we for our playthings; they, for us.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae869780-27e8-4a6d-9ac6-cdab617725e2.jpg?1783946732"
    }
}
