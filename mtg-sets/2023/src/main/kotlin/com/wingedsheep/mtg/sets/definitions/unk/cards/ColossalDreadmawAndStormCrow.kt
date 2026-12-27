package com.wingedsheep.mtg.sets.definitions.unk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val ColossalDreadmawAndStormCrow = card("Colossal Dreadmaw and Storm Crow") {
    manaCost = "{5}{U}{G}"
    colorIdentity = "GU"
    typeLine = "Legendary Creature — Dinosaur Bird"
    power = 7
    toughness = 8
    oracleText = "Flying, trample"

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "20230543"
        artist = ""
        flavorText = "CM 3/24 Why is it legendary if neither of the creatures were legendary?\nGV 3/29 This is the most legendary team-up of them all! I'll fix it in the flavor text"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67dea3ca-586a-468c-96ab-761a05076e1c.jpg?1783916595"
    }
}
