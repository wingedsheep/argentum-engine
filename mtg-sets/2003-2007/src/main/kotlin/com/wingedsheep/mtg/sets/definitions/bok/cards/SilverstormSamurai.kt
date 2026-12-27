package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SilverstormSamurai = card("Silverstorm Samurai") {
    manaCost = "{4}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox Samurai"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)"

    keywords(Keyword.FLASH)
    keywordAbility(KeywordAbility.bushido(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Michael Sutfin"
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10d2a6d9-5848-4481-a0f9-42320ff2c230.jpg?1783944210"
    }
}
