package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Boarding Party
 * {5}{R}
 * Creature — Human Pirate
 * 6/3
 * Haste
 * Cascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)
 */
val BoardingParty = card("Boarding Party") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Pirate"
    oracleText = "Haste\nCascade (When you cast this spell, exile cards from the top of your library until you exile a nonland card that costs less. You may cast it without paying its mana cost. Put the exiled cards on the bottom in a random order.)"
    power = 6
    toughness = 3
    keywords(Keyword.HASTE, Keyword.CASCADE)

    // Cascade: the cast trigger the keyword abbreviates (CR 702.85a).
    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Cascade
        description = "Cascade"
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Sidharth Chaturvedi"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/186adacf-434b-475b-9b85-749615ae002b.jpg"
    }
}
