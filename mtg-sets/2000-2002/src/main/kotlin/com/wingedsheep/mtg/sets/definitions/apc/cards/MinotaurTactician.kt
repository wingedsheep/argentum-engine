package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val MinotaurTactician = card("Minotaur Tactician") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur"
    power = 1
    toughness = 1
    oracleText = "Haste\n" +
        "This creature gets +1/+1 as long as you control a white creature.\n" +
        "This creature gets +1/+1 as long as you control a blue creature."

    keywords(Keyword.HASTE)

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = Conditions.YouControl(GameObjectFilter.Creature.withColor(Color.WHITE))
    }

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.source())
        condition = Conditions.YouControl(GameObjectFilter.Creature.withColor(Color.BLUE))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/097decb6-03bd-4a84-ab9a-75becf85cae8.jpg?1783945343"
    }
}
