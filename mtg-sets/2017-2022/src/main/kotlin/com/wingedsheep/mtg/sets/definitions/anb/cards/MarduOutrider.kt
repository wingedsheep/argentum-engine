package com.wingedsheep.mtg.sets.definitions.anb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val MarduOutrider = card("Mardu Outrider") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Orc Warrior"
    power = 5
    toughness = 5
    oracleText = "As an additional cost to cast this spell, discard a card."

    additionalCost(Costs.additional.DiscardCards())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Evan Shipard"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe0afbaf-2a0b-4f2f-9649-662923713d8b.jpg?1783929817"
    }
}
