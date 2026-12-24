package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice

val TrueNameNemesis = card("True-Name Nemesis") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Rogue"
    power = 3
    toughness = 1
    oracleText = "As this creature enters, choose a player.\n" +
        "This creature has protection from the chosen player."

    replacementEffect(EntersWithChoice(ChoiceType.PLAYER))
    keywords(Keyword.PROTECTION_FROM_CHOSEN_PLAYER)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "63"
        artist = "Zack Stella"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8c81cf6-e204-4fea-aaa1-4277366b31c7.jpg?1783939680"
        ruling("2021-03-19", "Protection from a player means that True-Name Nemesis has protection from each object controlled by that player. If an object has no controller (such as a card in a graveyard), its owner is considered its controller for this purpose.")
    }
}
