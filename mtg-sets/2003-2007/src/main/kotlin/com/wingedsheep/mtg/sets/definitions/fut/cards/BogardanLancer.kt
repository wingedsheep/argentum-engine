package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Bogardan Lancer
 * {1}{R}
 * Creature — Human Knight
 * 1/1
 *
 * Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a +1/+1
 * counter on it.)
 * Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets
 * -1/-1 until end of turn.)
 */
val BogardanLancer = card("Bogardan Lancer") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Knight"
    power = 1
    toughness = 1
    oracleText = "Bloodthirst 1 (If an opponent was dealt damage this turn, this creature enters with a " +
        "+1/+1 counter on it.)\nFlanking (Whenever a creature without flanking blocks this creature, the " +
        "blocking creature gets -1/-1 until end of turn.)"

    replacementEffect(Patterns.Mechanic.bloodthirst(1))
    keywords(Keyword.FLANKING)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "95"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/4/4/44814464-e5b6-46c6-ac2e-d7234add43f4.jpg?1783943107"
    }
}
