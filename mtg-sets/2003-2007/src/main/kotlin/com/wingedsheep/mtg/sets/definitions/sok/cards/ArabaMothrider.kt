package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val ArabaMothrider = card("Araba Mothrider") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Samurai"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.bushido(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Anthony S. Waters"
        flavorText = "\"My finest creations are fashioned after the moths of Eiganjo. They fly higher, faster, and more gracefully than any of my own designs.\"\n—Noboru, master kitemaker"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6e4a170-1075-47e4-abe6-996b161573c1.jpg?1783944173"
    }
}
