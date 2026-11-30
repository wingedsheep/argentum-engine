package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Vampire Outcasts
 * {2}{B}{B}
 * Creature — Vampire
 * 2/2
 *
 * Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with two +1/+1
 * counters on it.)
 * Lifelink
 */
val VampireOutcasts = card("Vampire Outcasts") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire"
    power = 2
    toughness = 2
    oracleText = "Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with " +
        "two +1/+1 counters on it.)\nLifelink (Damage dealt by this creature also causes you to gain " +
        "that much life.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(2))
    keywords(Keyword.LIFELINK)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "115"
        artist = "Clint Cearley"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1286132d-1697-44da-ab97-387735265c01.jpg?1783941076"
    }
}
