package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity

val CrawlingFilth = card("Crawling Filth") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Fear (This creature can't be blocked except by artifact creatures and/or black creatures.)\n" +
        "Soulshift 5 (When this creature dies, you may return target Spirit card with mana value 5 or less from your graveyard to your hand.)"

    keywords(Keyword.FEAR)
    soulshift(5)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "64"
        artist = "Martina Pilcerova"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c735bda-5454-4177-a23a-f9f00b7480d2.jpg?1783944200"
    }
}
