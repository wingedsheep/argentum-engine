package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber

/**
 * Palace Guard
 * {2}{W}
 * Creature — Human Soldier
 * 1/4
 * This creature can block any number of creatures.
 */
val PalaceGuard = card("Palace Guard") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 4
    oracleText = "This creature can block any number of creatures."

    staticAbility {
        ability = CanBlockAnyNumber()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Volkan Baǵa"
        flavorText = "\"I'm not nearly as bothered by being outnumbered as I am by their foul stench.\""
        imageUri = "https://cards.scryfall.io/normal/front/c/c/ccaa60be-f989-4aa8-a3fb-a95143d32131.jpg?1783942399"
    }
}
