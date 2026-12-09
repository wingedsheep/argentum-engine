package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Hearthfire Hobgoblin
 * {R/W}{R/W}{R/W}
 * Creature — Goblin Soldier
 * 2/2
 * Double strike
 */
val HearthfireHobgoblin = card("Hearthfire Hobgoblin") {
    manaCost = "{R/W}{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Creature — Goblin Soldier"
    power = 2
    toughness = 2
    oracleText = "Double strike"

    keywords(Keyword.DOUBLE_STRIKE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Steven Belledin"
        flavorText = "Hobgoblins are best left alone. They sharpen their farm implements far more than is " +
            "necessary for their work in the fields."
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c5fc104-7189-480c-bfe1-c5da07df48f4.jpg"
    }
}
