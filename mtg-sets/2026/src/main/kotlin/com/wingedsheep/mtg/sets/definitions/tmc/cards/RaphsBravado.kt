package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RaphsBravado = card("Raph's Bravado") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "During your turn, attacking creatures get +1/+0."

    staticAbility {
        condition = Conditions.IsYourTurn
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.attacking()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Xavier Ribeiro"
        flavorText = "\"Why does everyone have such a hard time believing I'm a good guy?\""
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cf1aa146-fa2e-4996-9b36-2262d3cdc04d.jpg?1783904134"
    }
}
