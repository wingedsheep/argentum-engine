package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val StormscaleWurm = card("Stormscale Wurm") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "Other Wurms you control get +1/+1.\n" +
        "Storm (When you cast this spell, copy it for each spell cast before it this turn. The copies become tokens.)"

    keywords(Keyword.TRAMPLE, Keyword.STORM)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Permanent.withSubtype("Wurm").youControl(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20250625"
        artist = ""
        flavorText = "GV 7/18 Why isn't anybody on Tarkir talking about wurmstorms??\nMR 7/22 We don't talk about the wurmstorms."
        imageUri = "https://cards.scryfall.io/normal/front/5/7/57332bc4-cc0a-467a-afb1-1b24445c9552.jpg?1783906102"
    }
}
