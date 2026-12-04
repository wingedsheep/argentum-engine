package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.MustAttack

/**
 * Berserkers of Blood Ridge
 * {4}{R}
 * Creature — Human Berserker
 * 4/4
 *
 * This creature attacks each combat if able.
 */
val BerserkersOfBloodRidge = card("Berserkers of Blood Ridge") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Berserker"
    oracleText = "This creature attacks each combat if able."
    power = 4
    toughness = 4

    staticAbility {
        ability = MustAttack()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "126"
        artist = "Karl Kopinski"
        flavorText = "They take a blood oath to die in battle. So far none have failed to fulfill the promise."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/485ebe59-0fdb-463f-a6ad-51881cfde3da.jpg"
    }
}
