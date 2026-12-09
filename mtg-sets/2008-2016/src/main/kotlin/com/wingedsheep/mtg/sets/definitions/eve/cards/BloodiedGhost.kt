package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters

/**
 * Bloodied Ghost
 * {1}{W/B}{W/B}
 * Creature — Spirit
 * 3/3
 * Flying
 * This creature enters with a -1/-1 counter on it.
 */
val BloodiedGhost = card("Bloodied Ghost") {
    manaCost = "{1}{W/B}{W/B}"
    colorIdentity = "BW"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "Flying\nThis creature enters with a -1/-1 counter on it."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithCounters(
        counterType = CounterType.MINUS_ONE_MINUS_ONE,
        count = 1,
        selfOnly = true
    ))

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "83"
        artist = "Mike Dringenberg"
        flavorText = "\"Only a knife left for a fortnight in the hollow of a ghastbark tree can inflict a wound so grave.\"\n—Kithkin superstition"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c68b6fc7-e565-4f7d-8efb-c4d29e41c689.jpg"
    }
}
