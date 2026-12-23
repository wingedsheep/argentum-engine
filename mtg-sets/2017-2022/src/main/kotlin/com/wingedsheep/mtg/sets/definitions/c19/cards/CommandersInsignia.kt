package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CommandersInsignia = card("Commander's Insignia") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Creatures you control get +1/+1 for each time you've cast your commander from the command zone " +
        "this game."

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.AllCreaturesYouControl, DynamicAmounts.commanderCastCount(), DynamicAmounts.commanderCastCount())
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "2"
        artist = "Anastasia Ovchinnikova"
        flavorText = "At the general's triumphant return, renewed strength surged through the soldiers' ranks."
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44cccb23-a515-4e49-b4ae-a12d81f7d6ef.jpg?1783932817"
        ruling("2019-08-23", "Certain cards in other sets with the partner keyword may allow you to have more than one commander. If you do, Commander’s Insignia counts the total number of times you’ve cast each of your commanders.")
        ruling("2019-08-23", "Commander’s Insignia counts each time you’ve cast your commander, even the times it was countered or when your commander spell is still on the stack.")
    }
}
