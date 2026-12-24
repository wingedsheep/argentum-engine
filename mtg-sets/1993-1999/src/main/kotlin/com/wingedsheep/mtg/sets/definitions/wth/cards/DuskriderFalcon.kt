package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val DuskriderFalcon = card("Duskrider Falcon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying, protection from black"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.protectionFrom(Color.BLACK))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Cecil Fernando"
        flavorText = "\"Seaborne ships have their dolphins to dance in their wakes; I have my duskriders.\"\n—Sisay, journal"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/bee3a23a-6ecf-439c-8637-e096fa8c1a80.jpg?1783946748"
    }
}
