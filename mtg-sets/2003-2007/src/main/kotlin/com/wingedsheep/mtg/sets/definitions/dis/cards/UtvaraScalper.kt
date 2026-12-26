package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

val UtvaraScalper = card("Utvara Scalper") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Scout"
    power = 1
    toughness = 2
    oracleText = "Flying\n" +
        "This creature attacks each combat if able."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "76"
        artist = "Christopher Rush"
        flavorText = "He wages war wherever the wind carries him."
        imageUri = "https://cards.scryfall.io/normal/front/0/e/0e0a5aa2-f33a-4976-88b1-f424243016da.jpg?1783943416"
    }
}
