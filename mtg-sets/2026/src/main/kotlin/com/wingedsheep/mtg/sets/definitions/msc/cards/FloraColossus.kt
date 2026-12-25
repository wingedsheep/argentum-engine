package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FloraColossus = card("Flora Colossus") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    oracleText = "Hexproof (This creature can't be the target of spells or abilities your opponents control.)\n" +
        "Flora Colossus's power and toughness are each equal to the number of lands you control."

    keywords(Keyword.HEXPROOF)

    dynamicStats(DynamicAmounts.landsYouControl())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "561"
        artist = "Riccardo Federici"
        flavorText = "\"You mean there was a *whole planet* of Groots out there?\"\n—Rocket Raccoon"
        imageUri = "https://cards.scryfall.io/normal/front/7/9/79543a40-2943-41c0-8def-773dbf4ce196.jpg?1783903095"
    }
}
