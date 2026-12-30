package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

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
        condition = Conditions.GraveyardContains(GameObjectFilter.Land)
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
