package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val VibratingSphere = card("Vibrating Sphere") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "During your turn, creatures you control get +2/+0.\n" +
        "During turns other than yours, creatures you control get -0/-2."

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.AllCreaturesYouControl)
        condition = Conditions.IsYourTurn
    }

    staticAbility {
        ability = ModifyStats(0, -2, GroupFilter.AllCreaturesYouControl)
        condition = Conditions.IsNotYourTurn
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "345"
        artist = "Richard Thomas"
        flavorText = "\"Unearthly and invisible fibers emanate from this sphere, entangling all who draw near.\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48f93ded-ecf6-4a70-8ca3-a9c0c3201c21.jpg?1783947454"
        ruling("2004-10-04", "Any creature which is lowered below a toughness of 1 will die at the beginning of the upkeep step, since that is the first time State-Based Actions are checked.")
    }
}
