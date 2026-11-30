package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Carnage Wurm
 * {6}{G}
 * Creature — Wurm
 * 6/6
 *
 * Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with three +1/+1
 * counters on it.)
 * Trample
 */
val CarnageWurm = card("Carnage Wurm") {
    manaCost = "{6}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 6
    oracleText = "Bloodthirst 3 (If an opponent was dealt damage this turn, this creature enters with " +
        "three +1/+1 counters on it.)\nTrample (This creature can deal excess combat damage to the " +
        "player or planeswalker it's attacking.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(3))
    keywords(Keyword.TRAMPLE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "168"
        artist = "Dave Kendall"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c086eb41-3524-4815-97c9-761ba86a30b2.jpg?1783941062"
    }
}
