package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Kaysa = card("Kaysa") {
    manaCost = "{3}{G}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Elf Druid"
    power = 2
    toughness = 3
    oracleText = "Green creatures you control get +1/+1."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.withColor(Color.GREEN).youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "96"
        artist = "Rebecca Guay"
        flavorText = "Kaysa speaks as the Elder Druid, but the Yavimaya recognizes only one voice: its own."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd4b6daf-cf37-43c6-9446-3aa0de222ac4.jpg?1783947170"
        ruling("2008-10-01", "Kaysa’s ability affects itself.")
    }
}
