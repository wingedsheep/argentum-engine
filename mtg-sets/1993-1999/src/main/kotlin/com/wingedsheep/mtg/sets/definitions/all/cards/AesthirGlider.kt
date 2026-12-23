package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock

val AesthirGlider = card("Aesthir Glider") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Bird Construct"
    power = 2
    toughness = 1
    oracleText = "Flying\n" +
        "This creature can't block."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = CantBlock()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "116a"
        artist = "Ruth Thompson"
        flavorText = "\"Sacrilege! A noble ally in life, made nothing more than a glorified kite in death!\"\n—Arna Kennerüd, Skycaptain"
        imageUri = "https://cards.scryfall.io/normal/front/3/5/35a8080f-ca3c-46fe-81cf-003ac7ba7f24.jpg?1783947164"
    }
}
