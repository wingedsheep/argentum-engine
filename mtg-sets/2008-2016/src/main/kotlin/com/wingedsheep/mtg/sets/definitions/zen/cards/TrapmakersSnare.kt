package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Trapmaker's Snare
 * {1}{U}
 * Instant
 *
 * Search your library for a Trap card, reveal it, put it into your hand, then shuffle.
 *
 * "A Trap card" is any card with the Trap subtype (every Trap is an instant).
 */
val TrapmakersSnare = card("Trapmaker's Snare") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Search your library for a Trap card, reveal it, put it into your hand, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.withSubtype("Trap"),
            destination = SearchDestination.HAND,
            reveal = true,
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Daarken"
        flavorText = "\"Trapmaking is an art. The trap is a corporeal riddle, a battle of wits between its creator and whatever it lures inside.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cbc98ab-9f8a-41ed-b368-22f1f4ae594b.jpg?1783942157"
    }
}
