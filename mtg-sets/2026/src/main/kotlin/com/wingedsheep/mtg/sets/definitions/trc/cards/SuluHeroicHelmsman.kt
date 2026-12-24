package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CrewSaddleContribution
import com.wingedsheep.sdk.scripting.CrewSaddleCost

val SuluHeroicHelmsman = card("Sulu, Heroic Helmsman") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Pilot"
    power = 2
    toughness = 2
    oracleText = "Sulu stations Spacecraft and crews Vehicles as though his power were tripled."

    staticAbility {
        ability = CrewSaddleContribution(
            costs = setOf(CrewSaddleCost.CREW, CrewSaddleCost.STATION),
            multiplier = 3
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "185"
        artist = "JB Casacop"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/250f9c29-560a-448f-92c9-4f2b6f1b2b50.jpg?1793187650"
    }
}
