package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Duskhunter Bat
 * {1}{B}
 * Creature — Bat
 * 1/1
 *
 * Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1
 * counter on it.)
 * Flying
 */
val DuskhunterBat = card("Duskhunter Bat") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bat"
    power = 1
    toughness = 1
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with " +
        "a +1/+1 counter on it.)\nFlying"

    replacementEffect(Patterns.Mechanic.bloodthirst(1))
    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Jesper Ejsing"
        flavorText = "The swamps go silent at its approach, but it still hears the heartbeat of the prey within."
        imageUri = "https://cards.scryfall.io/normal/front/4/5/4560ee1a-1076-4ec5-a177-55ffe12e2165.jpg?1783941081"
    }
}
