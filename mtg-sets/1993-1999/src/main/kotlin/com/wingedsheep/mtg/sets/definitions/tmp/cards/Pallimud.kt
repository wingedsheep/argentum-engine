package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Pallimud = card("Pallimud") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    oracleText = "As this creature enters, choose an opponent.\n" +
        "Pallimud's power is equal to the number of tapped lands the chosen player controls."

    toughness = 3

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    dynamicPower(DynamicAmounts.battlefield(Player.ChosenOpponent, GameObjectFilter.Land.tapped()).count())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "195"
        artist = "Quinton Hoover"
        flavorText = "The old Vec tell tales of a beast that fed on scraps but turned its nose up at the lavish banquet they set in its honor."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61adc314-cfb2-4fdd-925c-cc1dc4692992.jpg?1783946626"
    }
}
