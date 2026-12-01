package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Lurking Crocodile
 * {2}{G}
 * Creature — Crocodile
 * 2/2
 *
 * Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1
 * counter on it.)
 * Islandwalk (This creature can't be blocked as long as defending player controls an Island.)
 */
val LurkingCrocodile = card("Lurking Crocodile") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Crocodile"
    power = 2
    toughness = 2
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with " +
        "a +1/+1 counter on it.)\nIslandwalk (This creature can't be blocked as long as defending " +
        "player controls an Island.)"

    keywords(Keyword.ISLANDWALK)
    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "184"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/4/c/4cd7d075-031e-4766-89e9-03a8a7197019.jpg?1783941057"
    }
}
