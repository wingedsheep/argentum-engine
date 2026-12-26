package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val FledglingOsprey = card("Fledgling Osprey") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "This creature has flying as long as it's enchanted."

    staticAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Creature.enchanted())
        ability = GrantKeyword(Keyword.FLYING, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Heather Hudson"
        flavorText = "It isn't truly born until its first flight."
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8cd46bfa-ca09-422f-9891-db9399fa2d3a.jpg?1783946080"
    }
}
