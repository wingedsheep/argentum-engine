package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val BodyOfJukai = card("Body of Jukai") {
    manaCost = "{7}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 8
    toughness = 5
    oracleText = "Trample\n" +
        "Soulshift 8 (When this creature dies, you may return target Spirit card with mana value 8 or less from your graveyard to your hand.)"

    keywords(Keyword.TRAMPLE)
    soulshift(8)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "Luca Zontini"
        imageUri = "https://cards.scryfall.io/normal/front/f/4/f43fe8e0-23ab-4fe7-8a48-1902be142c6a.jpg?1783944186"
    }
}
