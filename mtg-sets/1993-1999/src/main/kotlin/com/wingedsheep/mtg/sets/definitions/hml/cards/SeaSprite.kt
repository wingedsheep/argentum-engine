package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val SeaSprite = card("Sea Sprite") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie"
    power = 1
    toughness = 1
    oracleText = "Flying, protection from red"

    keywords(Keyword.FLYING)
    keywordAbility(KeywordAbility.protectionFrom(Color.RED))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Susan Van Camp"
        flavorText = "\"No one can catch what won't be caught.\"\n—Kakra, Sea Troll"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88fb001b-3afb-44f5-ab78-af2bf9a4e63a.jpg?1783947294"
    }
}
