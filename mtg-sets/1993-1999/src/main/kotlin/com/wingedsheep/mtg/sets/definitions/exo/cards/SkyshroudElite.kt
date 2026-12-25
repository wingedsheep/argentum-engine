package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SkyshroudElite = card("Skyshroud Elite") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elf"
    power = 1
    toughness = 1
    oracleText = "This creature gets +1/+2 as long as an opponent controls a nonbasic land."

    staticAbility {
        condition = Conditions.OpponentControls(GameObjectFilter.Land.nonbasic())
        ability = ModifyStats(1, 2, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Paolo Parente"
        flavorText = "\"Civilization is a conspiracy to disguise the mutilation of nature.\"\n—Skyshroud elite creed"
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6a496a4-1b4c-4c5d-99e5-ec40601c759d.jpg?1783946502"
    }
}
