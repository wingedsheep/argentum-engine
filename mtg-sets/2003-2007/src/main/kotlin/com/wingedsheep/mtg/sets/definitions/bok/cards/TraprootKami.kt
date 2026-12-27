package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val TraprootKami = card("Traproot Kami") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 0
    oracleText = "Defender; reach (This creature can block creatures with flying.)\n" +
        "Traproot Kami's toughness is equal to the number of Forests on the battlefield."

    keywords(Keyword.DEFENDER, Keyword.REACH)

    dynamicToughness(
        DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Land.withSubtype(Subtype.FOREST)).count()
    )

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "147"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ce65aabe-5fd8-4b62-b13c-12e4bb91aacb.jpg?1783944180"
    }
}
