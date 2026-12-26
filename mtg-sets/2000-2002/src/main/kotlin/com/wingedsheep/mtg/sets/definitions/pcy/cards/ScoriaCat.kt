package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ScoriaCat = card("Scoria Cat") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Cat"
    power = 3
    toughness = 3
    oracleText = "This creature gets +3/+3 as long as you control no untapped lands."

    staticAbility {
        ability = ModifyStats(3, 3, GroupFilter.source())
        condition = Conditions.Not(Conditions.YouControl(GameObjectFilter.Land.untapped()))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Andrew Goldhawk"
        flavorText = "Like a volcano, it too can erupt without warning."
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7274f791-c9f1-49a1-9002-10e94caee96e.jpg?1783945776"
    }
}
