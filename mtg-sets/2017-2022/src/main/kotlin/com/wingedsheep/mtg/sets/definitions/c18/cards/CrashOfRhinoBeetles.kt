package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CrashOfRhinoBeetles = card("Crash of Rhino Beetles") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "This creature gets +10/+10 as long as you control ten or more lands."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = ModifyStats(10, 10, GroupFilter.source())
        condition = Conditions.ControlLandsAtLeast(10)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Mike Burns"
        flavorText = "\"When the herd moves, so should you.\"\n—Yon Basrel, Oran-Rief survivalist"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c87715d6-4ce1-43d8-9909-e1d80c2d099f.jpg?1783934334"
    }
}
