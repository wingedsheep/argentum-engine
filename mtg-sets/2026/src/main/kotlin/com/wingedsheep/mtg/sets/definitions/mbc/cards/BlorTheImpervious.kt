package com.wingedsheep.mtg.sets.definitions.mbc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val BlorTheImpervious = card("Blor the Impervious") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Frog Warrior"
    power = 3
    toughness = 3
    oracleText = "Trample, hexproof, indestructible"

    keywords(Keyword.TRAMPLE, Keyword.HEXPROOF, Keyword.INDESTRUCTIBLE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Kaitlyn McCulley"
        flavorText = "\"Blor's defenses are still impervious!\""
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c2239e5-cdbd-4d3d-81a1-5e18174f1209.jpg?1796744225"
    }
}
