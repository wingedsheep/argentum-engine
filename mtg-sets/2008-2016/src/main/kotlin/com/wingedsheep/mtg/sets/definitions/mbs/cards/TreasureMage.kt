package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Treasure Mage
 * {2}{U}
 * Creature — Human Wizard
 * 2/2
 * When this creature enters, you may search your library for an artifact card with mana value 6 or
 * greater, reveal it, put it into your hand, then shuffle.
 */
val TreasureMage = card("Treasure Mage") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, you may search your library for an artifact card with " +
        "mana value 6 or greater, reveal it, put it into your hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(
            Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Artifact.manaValueAtLeast(6),
                count = 1,
                destination = SearchDestination.HAND,
                reveal = true,
                shuffleAfter = true
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "34"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fe4fea1-bb23-46e4-b7b0-e83f8b99ce5d.jpg?1783941386"
    }
}
