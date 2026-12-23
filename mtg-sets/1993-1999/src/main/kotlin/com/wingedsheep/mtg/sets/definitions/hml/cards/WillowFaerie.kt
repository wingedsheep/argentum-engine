package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val WillowFaerie = card("Willow Faerie") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Faerie"
    power = 1
    toughness = 2
    oracleText = "Flying"

    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99a"
        artist = "Susan Van Camp"
        flavorText = "\"The Autumn Willow cannot be everywhere at once—that's what her grandchildren are for.\"\n—Gulsen, Abbey Matron"
        imageUri = "https://cards.scryfall.io/normal/front/8/3/83ce80dc-86d9-4613-af98-c385ca5d1cf4.jpg?1783947276"
    }
}
