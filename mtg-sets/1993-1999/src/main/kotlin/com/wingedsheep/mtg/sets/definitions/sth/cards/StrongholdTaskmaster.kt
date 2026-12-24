package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val StrongholdTaskmaster = card("Stronghold Taskmaster") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Giant Minion"
    power = 4
    toughness = 3
    oracleText = "Other black creatures get -1/-1."

    staticAbility {
        ability = ModifyStats(-1, -1, GroupFilter(GameObjectFilter.Creature.withColor(Color.BLACK), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "72"
        artist = "Brom"
        flavorText = "\"With the completion of each joyous task, we are closer to Yawgmoth's divine vision.\"\n—Stronghold architect, journal"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/6171c210-01b5-45a9-9dd3-dbf96a33a750.jpg?1783946559"
    }
}
