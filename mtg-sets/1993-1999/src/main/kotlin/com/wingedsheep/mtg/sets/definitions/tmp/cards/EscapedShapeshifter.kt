package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GainKeywordsOfCards
import com.wingedsheep.sdk.scripting.KeywordCardPool
import com.wingedsheep.sdk.scripting.KeywordFamily

val EscapedShapeshifter = card("Escaped Shapeshifter") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Shapeshifter"
    power = 3
    toughness = 4
    oracleText = "As long as an opponent controls a creature with flying not named Escaped Shapeshifter, this " +
        "creature has flying. The same is true for first strike, trample, and protection from any color."

    staticAbility {
        ability = GainKeywordsOfCards(
            keywords = listOf(Keyword.FLYING, Keyword.FIRST_STRIKE, Keyword.TRAMPLE),
            families = setOf(KeywordFamily.COLOR_PROTECTION),
            cards = KeywordCardPool.OPPOSING_CREATURES_WITH_DIFFERENT_NAME
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0171d4f-c871-4a7f-821a-82b7f401e9ca.jpg?1783946656"
        ruling("2004-10-04", "In a multiplayer game, it works if any opponent controls creatures with the appropriate abilities.")
    }
}
