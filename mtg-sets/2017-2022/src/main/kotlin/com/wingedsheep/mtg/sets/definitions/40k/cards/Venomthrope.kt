package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Venomthrope = card("Venomthrope") {
    manaCost = "{1}{G}{U}"
    colorIdentity = "UG"
    typeLine = "Creature — Tyranid"
    power = 2
    toughness = 2
    oracleText = "Flying, deathtouch, hexproof"

    keywords(Keyword.FLYING, Keyword.DEATHTOUCH, Keyword.HEXPROOF)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147★"
        artist = "Antonio José Manzanedo"
        flavorText = "\"See that cloud that hangs around it? More than a minute in there and you'll be bleeding out of places you didn't even know you had.\"\n—Captain Ascote"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/7791e33d-7a09-4b8c-b0fb-81ef3db59cd9.jpg?1783920830"
    }
}
