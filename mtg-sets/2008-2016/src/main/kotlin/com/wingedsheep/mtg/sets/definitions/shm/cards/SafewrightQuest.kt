package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Safewright Quest
 * {G/W}
 * Sorcery
 *
 * Search your library for a Forest or Plains card, reveal it, put it into your hand, then shuffle.
 *
 * Grasslands' / Karametra's "Forest or Plains card" filter (any land card with either subtype,
 * not just basics) fed to a revealed tutor-to-hand.
 */
val SafewrightQuest = card("Safewright Quest") {
    manaCost = "{G/W}"
    typeLine = "Sorcery"
    oracleText = "Search your library for a Forest or Plains card, reveal it, put it into your hand, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Land.withAnySubtype("Forest", "Plains"),
            count = 1,
            destination = SearchDestination.HAND,
            reveal = true,
            shuffleAfter = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "240"
        artist = "Dan Murayama Scott"
        flavorText = "Elves search for sources of beauty in a nighted world. Meanwhile, the nighted world " +
            "searches for the blood of elves."
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61edb39b-ff82-4568-971f-baf22e209c88.jpg?1783942714"
    }
}
