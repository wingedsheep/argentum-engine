package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val FacelessOne = card("Faceless One") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Enchantment Creature — Background"
    power = 3
    toughness = 3
    oracleText = "If Faceless One is your commander, choose a color before the game begins. Faceless One is the " +
        "chosen color.\n" +
        "Choose a Background (You can have a Background as a second commander.)"

    chooseCommanderColor = true

    keywordAbility(KeywordAbility.chooseABackground())

    metadata {
        rarity = Rarity.SPECIAL
        collectorNumber = "1"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/25564fba-5765-457b-8dd3-f26b877221b8.jpg?1783922822"
        ruling("2022-06-10", "Faceless One both has choose a Background and is itself a Background. This means that you may have two commanders if one of them is Faceless One and the other is either a Legendary Creature with the choose a background ability OR is a legendary Background enchantment. It does not allow you to have three commanders.")
    }
}
