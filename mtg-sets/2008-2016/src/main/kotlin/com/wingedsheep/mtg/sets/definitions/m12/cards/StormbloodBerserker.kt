package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Stormblood Berserker
 * {1}{R}
 * Creature — Human Berserker
 * 1/1
 *
 * Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with two +1/+1
 * counters on it.)
 * Menace (This creature can't be blocked except by two or more creatures.)
 *
 * Oracle errata: the printed "can't be blocked except by two or more creatures" is now Menace.
 */
val StormbloodBerserker = card("Stormblood Berserker") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Berserker"
    power = 1
    toughness = 1
    oracleText = "Bloodthirst 2 (If an opponent was dealt damage this turn, this creature enters with " +
        "two +1/+1 counters on it.)\nMenace (This creature can't be blocked except by two or more creatures.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(2))
    keywords(Keyword.MENACE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Min Yum"
        flavorText = "Blood is holy to those whose god is War."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc9a50af-ca3e-461a-9dcb-444f56284165.jpg?1783941065"
    }
}
