package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val MurasaBehemoth = card("Murasa Behemoth") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "This creature gets +3/+3 as long as there is a land card in your graveyard."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        condition = Conditions.CompareAmounts(DynamicAmounts.count(Player.You, Zone.GRAVEYARD, GameObjectFilter.Land), ComparisonOperator.GTE, 1)
        ability = ModifyStats(3, 3, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "172"
        artist = "Dave Kendall"
        flavorText = "The loss of its hunting grounds made it all the more dangerous."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/480ddde1-81d3-4939-b232-cb1ced6cfc4d.jpg?1783933094"
    }
}
