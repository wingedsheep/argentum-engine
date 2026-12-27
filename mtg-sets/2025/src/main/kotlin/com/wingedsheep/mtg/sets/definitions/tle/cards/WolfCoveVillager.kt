package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped

val WolfCoveVillager = card("Wolf Cove Villager") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Peasant"
    power = 2
    toughness = 2
    oracleText = "This creature enters tapped."

    replacementEffect(EntersTapped())

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "221"
        artist = "Gemi"
        flavorText = "Life is simply slower in the snow. Nobody knows that better than the villagers of Wolf Cove."
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dbeced9-d27d-476c-92d4-3c14d8a40458.jpg?1783904785"
    }
}
