package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SkyshroudWarBeast = card("Skyshroud War Beast") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    oracleText = "Trample\n" +
        "As this creature enters, choose an opponent.\n" +
        "Skyshroud War Beast's power and toughness are each equal to the number of nonbasic lands the " +
        "chosen player controls."

    keywords(Keyword.TRAMPLE)

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    dynamicStats(DynamicAmounts.count(Player.ChosenOpponent, Zone.BATTLEFIELD, GameObjectFilter.Land.nonbasic()))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/1/9/19d809c1-e674-40b8-816d-c45d77c66722.jpg?1783946502"
        ruling("2004-10-04", "The power and toughness are continuously recalculated.")
    }
}
