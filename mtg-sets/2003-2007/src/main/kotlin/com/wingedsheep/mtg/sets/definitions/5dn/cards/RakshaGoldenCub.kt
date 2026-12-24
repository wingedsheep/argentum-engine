package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RakshaGoldenCub = card("Raksha Golden Cub") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Cat Soldier"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "As long as Raksha Golden Cub is equipped, Cat creatures you control get +2/+2 and have double " +
        "strike."

    keywords(Keyword.VIGILANCE)

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Cat")))
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Cat")))
        condition = Conditions.SourceMatches(GameObjectFilter.Any.equipped())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "Pete Venters"
        flavorText = "Some believe that Raksha, youngest of the kha, is the reincarnation of Dakan, the first and mightiest of leonin leaders."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/45501767-2ba8-443f-af9b-c86ead0aa30d.jpg?1783944409"
        ruling("2004-12-01", "Raksha Golden Cub is a Cat, so it also gets +2/+2 and double strike if it’s equipped.")
    }
}
