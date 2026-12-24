package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BastionProtector = card("Bastion Protector") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 3
    oracleText = "Commander creatures you control get +2/+2 and have indestructible."

    val commanders = GroupFilter(GameObjectFilter.Creature.commander().youControl())

    staticAbility {
        ability = ModifyStats(2, 2, commanders)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, commanders)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "1"
        artist = "Victor Adame Minguez"
        flavorText = "\"As long as I stand, so will your cause.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/5/7530d560-0480-4c67-97a0-3f9106e0b777.jpg?1783938117"
        ruling("2015-11-04", "Bastion Protector's ability applies to any commander creature you control, whether you own it or not.")
        ruling("2015-11-04", "A \"commander creature\" is a permanent that's both someone's commander and a creature.")
        ruling("2015-11-04", "Bastion Protector's ability doesn't apply to commanders that aren't currently creatures.")
    }
}
