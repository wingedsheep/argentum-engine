package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Blood Ogre
 * {2}{R}
 * Creature — Ogre Warrior
 * 2/2
 *
 * Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1
 * counter on it.)
 * First strike
 */
val BloodOgre = card("Blood Ogre") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ogre Warrior"
    power = 2
    toughness = 2
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with " +
        "a +1/+1 counter on it.)\nFirst strike (This creature deals combat damage before creatures " +
        "without first strike.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(1))
    keywords(Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "122"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b85ecba6-fc22-48c7-9f00-066cc1fce6b5.jpg?1783941075"
    }
}
