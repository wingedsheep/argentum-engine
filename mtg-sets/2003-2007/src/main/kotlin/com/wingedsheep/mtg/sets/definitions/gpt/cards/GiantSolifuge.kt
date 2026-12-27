package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val GiantSolifuge = card("Giant Solifuge") {
    manaCost = "{2}{R/G}{R/G}"
    colorIdentity = "RG"
    typeLine = "Creature — Insect"
    power = 4
    toughness = 1
    oracleText = "({R/G} can be paid with either {R} or {G}.)\n" +
        "Trample; haste; shroud (This creature can't be the target of spells or abilities.)"

    keywords(Keyword.TRAMPLE, Keyword.HASTE, Keyword.SHROUD)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Pat Lee"
        flavorText = "\"We respect all lifeforms, but this one we respect from a distance.\"\n—Mandor, Selesnya ranger"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a83dbc9-802f-4ebf-93de-b2bf4844cc9e.jpg"
    }
}
