package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val BloodswornSteward = card("Bloodsworn Steward") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Vampire Knight"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Commander creatures you control get +2/+2 and have haste."

    keywords(Keyword.FLYING)

    val commanders = GroupFilter(GameObjectFilter.Creature.commander().youControl())

    staticAbility {
        ability = ModifyStats(2, 2, commanders)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, commanders)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Daarken"
        flavorText = "\"My liege will lead and I will follow—to the battlefield, to the grave, and beyond.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e185f493-57c3-47dd-8dac-de8690ce8fbc.jpg?1783935943"
    }
}
