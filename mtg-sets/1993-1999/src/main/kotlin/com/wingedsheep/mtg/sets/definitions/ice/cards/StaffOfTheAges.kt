package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.SuppressLandwalkForGroup

val StaffOfTheAges = card("Staff of the Ages") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Creatures with landwalk abilities can be blocked as though they didn't have those abilities."

    staticAbility {
        ability = SuppressLandwalkForGroup(Keyword.LANDWALK)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "340"
        artist = "Daniel Gelon"
        flavorText = "\"We found this staff useful on our visit to this very commission. Would Relicbane prefer we had been slain by Lim-Dûl's horrors?\"\n—Arcum Dagsson, Soldevi Machinist"
        imageUri = "https://cards.scryfall.io/normal/front/5/c/5c709836-55b6-4de9-b190-b5f66dc53c87.jpg?1783947455"
        ruling("2004-10-04", "It does not remove Landwalk from creatures. It just makes creatures with landwalk blockable as if they did not have the ability.")
    }
}
