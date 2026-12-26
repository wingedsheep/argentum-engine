package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MistralCharger = card("Mistral Charger") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Pegasus"
    power = 2
    toughness = 1
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "13"
        artist = "Terese Nielsen"
        flavorText = "Some sky steeds break from the thundering herd to ride free on the open winds."
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19db5386-3ef1-4654-8494-6e7949ed7234.jpg?1783943446"
    }
}
