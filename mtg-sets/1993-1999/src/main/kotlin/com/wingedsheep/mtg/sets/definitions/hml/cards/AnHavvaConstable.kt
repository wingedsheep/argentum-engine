package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val AnHavvaConstable = card("An-Havva Constable") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human"
    power = 2
    oracleText = "An-Havva Constable's toughness is equal to 1 plus the number of green creatures on the battlefield."

    dynamicToughness(
        DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.withColor(Color.GREEN)).count(),
        offset = 1
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Dan Frazier"
        flavorText = "\"Joskun and the other Constables serve with passion, if not with grace.\"\n—Devin, Faerie Noble"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42c5a793-a777-44f9-a977-d16d26d3f852.jpg?1783947281"
    }
}
