package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val GrayHarborMerfolk = card("Gray Harbor Merfolk") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 0
    toughness = 3
    oracleText = "This creature can't be blocked.\n" +
        "This creature gets +2/+0 as long as you control a commander that's a creature or planeswalker."

    staticAbility {
        ability = CantBeBlocked()
    }

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.source())
        condition = Conditions.YouControl((GameObjectFilter.Creature or GameObjectFilter.Planeswalker).commander())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "75"
        artist = "Ben Wootten"
        flavorText = "Harbormasters tend to forget that security shouldn't stop at the surface."
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b211832-907e-43d6-81af-c58fdd427303.jpg?1783922787"
    }
}
