package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ArmedAssailant = card("Armed Assailant") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Villain"
    power = 1
    toughness = 3
    oracleText = "Deathtouch\n" +
        "As long as this creature is equipped, it gets +2/+0 and has menace. (It can't be blocked except " +
        "by two or more creatures.)"

    keywords(Keyword.DEATHTOUCH)

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.source())
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter.source())
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "647"
        artist = "John Thacker"
        flavorText = "\"No matter where you flee, I shall find you and destroy you!\"\n—Melter, Bruno Horgan"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58d18eaa-493d-4e3f-920f-276e393ae74d.jpg?1783903065"
    }
}
