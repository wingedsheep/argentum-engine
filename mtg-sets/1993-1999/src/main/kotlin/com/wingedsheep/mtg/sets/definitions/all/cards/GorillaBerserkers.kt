package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedByFewerThan

val GorillaBerserkers = card("Gorilla Berserkers") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ape Berserker"
    power = 2
    toughness = 3
    oracleText = "Trample; rampage 2 (Whenever this creature becomes blocked, it gets +2/+2 until end of turn for " +
        "each creature blocking it beyond the first.)\n" +
        "This creature can't be blocked except by three or more creatures."

    keywords(Keyword.TRAMPLE)
    rampage(2)

    staticAbility {
        ability = CantBeBlockedByFewerThan(3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93a"
        artist = "John Matson"
        flavorText = "\"Their fury is their greatest weapon.\"\n—Taaveti of Kelsinko, Elvish Hunter"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/344b4613-17f8-4c8b-b5bc-f773a8f8007a.jpg?1783947171"
    }
}
