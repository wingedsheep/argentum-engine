package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KirkManOfAction = card("Kirk, Man of Action") {
    manaCost = "{2}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Human Officer"
    power = 3
    toughness = 3
    oracleText = "Other Officers, Artificers, Doctors, Pilots, Scientists, and Spacecraft creatures you control get " +
        "+2/+2."

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.Creature.youControl().withAnySubtype("Officer", "Artificer", "Doctor", "Pilot", "Scientist", "Spacecraft"), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "180"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0944425-2caa-4fde-82be-2f1f5c7d8e13.jpg?1793187617"
    }
}
