package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Furyborn Hellkite
 * {4}{R}{R}{R}
 * Creature — Dragon
 * 6/6
 *
 * Bloodthirst 6 (If an opponent was dealt damage this turn, this creature enters with six +1/+1
 * counters on it.)
 * Flying
 */
val FurybornHellkite = card("Furyborn Hellkite") {
    manaCost = "{4}{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Bloodthirst 6 (If an opponent was dealt damage this turn, this creature enters with " +
        "six +1/+1 counters on it.)\nFlying"

    replacementEffect(Patterns.Mechanic.bloodthirst(6))
    keywords(Keyword.FLYING)

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "135"
        artist = "Brad Rigney"
        flavorText = "\"Careful. A drop of blood here means death for us all.\"\n—Kalek, mountain guide"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5b735e5-da9d-4740-acff-aac9dd24334c.jpg?1783941071"
    }
}
