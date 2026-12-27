package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val FreedomFighterRecruit = card("Freedom Fighter Recruit") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Rebel Ally"
    toughness = 2
    oracleText = "Freedom Fighter Recruit's power is equal to the number of creatures you control."

    dynamicPower(DynamicAmounts.creaturesYouControl())

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "TAPIOCA"
        flavorText = "Generations of war created lost children in every nation, with no loyalty to anyone but each other."
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a2d75e36-0824-48db-86ff-ca163be27e2b.jpg?1783904821"
        ruling("2025-10-02", "The ability that sets Freedom Fighter Recruit's power functions in all zones, not only on the battlefield.")
    }
}
