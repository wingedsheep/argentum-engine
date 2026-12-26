package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SpurGrappler = card("Spur Grappler") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 1
    oracleText = "This creature gets +2/+1 as long as you control no untapped lands."

    staticAbility {
        ability = ModifyStats(2, 1, GroupFilter.source())
        condition = Conditions.Not(Conditions.YouControl(GameObjectFilter.Land.untapped()))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Randy Gallegos"
        flavorText = "Grapplers hunt in packs, driving their victims over steep mountain cliffs."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50bf91a7-4d04-437c-a290-6adb52f25312.jpg?1783945775"
    }
}
