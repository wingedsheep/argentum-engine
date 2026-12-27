package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AuriokGlaivemaster = card("Auriok Glaivemaster") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 1
    oracleText = "As long as this creature is equipped, it gets +1/+1 and has first strike."

    val whileEquipped = Conditions.SourceMatches(GameObjectFilter.Any.equipped())

    staticAbility {
        condition = whileEquipped
        ability = ModifyStats(powerBonus = 1, toughnessBonus = 1, filter = GroupFilter.source())
    }

    staticAbility {
        condition = whileEquipped
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.source())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "1"
        artist = "John Matson"
        flavorText = "\"Give me a bit of steel and I'll deliver it into the hearts of my enemies.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97cce4d4-bff2-4dbb-bc12-1a726ad82dd4.jpg?1783944455"
    }
}
