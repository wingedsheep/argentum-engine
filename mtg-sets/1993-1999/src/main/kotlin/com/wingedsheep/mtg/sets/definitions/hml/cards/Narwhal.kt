package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val Narwhal = card("Narwhal") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Whale"
    power = 2
    toughness = 2
    oracleText = "First strike, protection from red"

    keywords(Keyword.FIRST_STRIKE)
    keywordAbility(KeywordAbility.protectionFrom(Color.RED))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "David A. Cherry"
        flavorText = "\"Who needs a spear? Ya break off the horn, and ya stab the fish with it. Easy!\"\n—Kakra, Sea Troll"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/202d3ed5-f493-43b6-bf36-81ad289e6fb0.jpg?1783947295"
    }
}
