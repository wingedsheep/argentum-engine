package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Hobgoblin Dragoon
 * {2}{R/W}
 * Creature — Goblin Knight
 * 1/2
 * Flying, first strike
 */
val HobgoblinDragoon = card("Hobgoblin Dragoon") {
    manaCost = "{2}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Goblin Knight"
    power = 1
    toughness = 2
    oracleText = "Flying, first strike"

    keywords(Keyword.FLYING, Keyword.FIRST_STRIKE)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "142"
        artist = "Matt Cavotta"
        flavorText = "The faeries snickered at first. A common hob in Oona's skies? But his lance ended their " +
            "mockery, and now the sound of a cicada's wings brings a shudder to the faerie heart."
        imageUri = "https://cards.scryfall.io/normal/front/0/9/090223a1-2644-4b81-a9f5-d15ca6df5229.jpg"
    }
}
