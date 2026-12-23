package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val MigratoryRoute = card("Migratory Route") {
    manaCost = "{3}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Sorcery"
    oracleText = "Create four 1/1 white Bird creature tokens with flying.\n" +
        "Basic landcycling {2} ({2}, Discard this card: Search your library for a basic land card, reveal " +
        "it, put it into your hand, then shuffle.)"

    spell {
        effect = Effects.CreateToken(
            count = 4,
            power = 1,
            toughness = 1,
            colors = setOf(Color.WHITE),
            creatureTypes = setOf("Bird"),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/c/6/c6e6d6a1-4a05-4b6f-9a80-81a0ac6f2b34.jpg?1783937017",
        )
    }

    keywordAbility(KeywordAbility.basicLandcycling("{2}"))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "38"
        artist = "Winona Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/9006ff3d-446d-411d-948d-9baee8ea9691.jpg?1783937083"
    }
}
