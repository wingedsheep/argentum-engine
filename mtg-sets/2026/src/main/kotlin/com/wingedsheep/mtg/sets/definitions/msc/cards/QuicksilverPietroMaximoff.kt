package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val QuicksilverPietroMaximoff = card("Quicksilver, Pietro Maximoff") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Mutant Hero"
    power = 3
    toughness = 2
    oracleText = "Haste (This creature can attack and {T} as soon as he comes under your control.)"

    keywords(Keyword.HASTE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "551"
        artist = "David Talaski"
        flavorText = "\"I must be going now. This has all been extraordinarily tedious.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95ced506-c1a4-4742-9f13-3a261f5a08da.jpg?1783903098"
    }
}
