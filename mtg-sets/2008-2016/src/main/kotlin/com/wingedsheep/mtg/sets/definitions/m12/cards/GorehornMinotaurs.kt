package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Gorehorn Minotaurs
 * {2}{R}{R}
 * Creature — Minotaur Warrior
 * 3/3
 *
 * Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with two +1/+1
 * counters on it.)
 */
val GorehornMinotaurs = card("Gorehorn Minotaurs") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Warrior"
    power = 3
    toughness = 3
    oracleText = "Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with " +
        "two +1/+1 counters on it.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(2))

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "144"
        artist = "Wayne Reynolds"
        flavorText = "Some of the eleven minotaur clans of Mirtiin are expert crafters and learned " +
            "philosophers. Others just like to hit stuff."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/1087e015-a3c4-4207-8285-5bda6bb50e52.jpg?1783941068"
    }
}
