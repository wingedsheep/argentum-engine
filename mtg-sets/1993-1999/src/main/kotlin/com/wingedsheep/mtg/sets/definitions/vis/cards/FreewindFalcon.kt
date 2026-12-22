package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val FreewindFalcon = card("Freewind Falcon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying, protection from red"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.protectionFrom(Color.RED))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "5"
        artist = "Una Fricker"
        flavorText = "\"That does it! I'm going back to hunting chickens!\"\n—Rhirhok, goblin archer"
        imageUri = "https://cards.scryfall.io/normal/front/3/3/33dc0244-319c-4e15-9083-8d21ad0364d8.jpg?1783947007"
    }
}
