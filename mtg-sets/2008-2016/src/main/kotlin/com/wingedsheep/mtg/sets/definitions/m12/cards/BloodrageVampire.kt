package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Bloodrage Vampire
 * {2}{B}
 * Creature — Vampire
 * 3/1
 *
 * Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1
 * counter on it.)
 */
val BloodrageVampire = card("Bloodrage Vampire") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 3
    toughness = 1
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with " +
        "a +1/+1 counter on it.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(1))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "83"
        artist = "Steve Prescott"
        flavorText = "The most genteel facades hide the most abominable desires."
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a078e438-fcf9-4648-95dc-3d4037f9b561.jpg?1783941084"
    }
}
