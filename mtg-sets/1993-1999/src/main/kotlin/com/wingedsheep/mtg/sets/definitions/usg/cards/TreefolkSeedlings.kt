package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val TreefolkSeedlings = card("Treefolk Seedlings") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    oracleText = "Treefolk Seedlings's toughness is equal to the number of Forests you control."

    power = 2

    dynamicToughness(DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Forest")))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "278"
        artist = "John Matson"
        flavorText = "The year that the brothers landed on Argoth, the trees produced five times as many seeds as normal."
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1ec5ee47-c2ef-442d-b1e7-323a8dba6627.jpg?1783946310"
        ruling("2004-10-04", "The toughness is continuously calculated.")
    }
}
