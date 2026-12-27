package com.wingedsheep.mtg.sets.definitions.oana.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ZephyrGull = card("Zephyr Gull") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Antonio José Manzanedo"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1bcec8de-c38a-4956-95e9-380177968017.jpg?1783934406"
    }
}
