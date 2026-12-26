package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.KeywordAbility

val SkyshroudBehemoth = card("Skyshroud Behemoth") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 10
    toughness = 10
    oracleText = "Fading 2 (This creature enters with two fade counters on it. At the beginning of your upkeep, " +
        "remove a fade counter from it. If you can't, sacrifice it.)\n" +
        "This creature enters tapped."

    keywordAbility(KeywordAbility.fading(2))

    replacementEffect(EntersTapped())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "116"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c01d17e-45a2-4b6f-aaa5-2af9c8f26181.jpg?1783945813"
    }
}
