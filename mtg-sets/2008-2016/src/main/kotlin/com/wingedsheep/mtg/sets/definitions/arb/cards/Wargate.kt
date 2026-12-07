package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Wargate
 * {X}{G}{W}{U}
 * Sorcery
 * Search your library for a permanent card with mana value X or less, put it onto the battlefield, then shuffle.
 */
val Wargate = card("Wargate") {
    manaCost = "{X}{G}{W}{U}"
    colorIdentity = "GWU"
    typeLine = "Sorcery"
    oracleText = "Search your library for a permanent card with mana value X or less, put it onto the battlefield, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.manaValueAtMostX(),
            count = 1,
            destination = SearchDestination.BATTLEFIELD,
            shuffleAfter = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "Franz Vohwinkel"
        flavorText = "Bant mages still call to the heavens for aid, but angels are not the only ones who answer."
        imageUri = "https://cards.scryfall.io/normal/front/8/f/8f4fe11d-c404-489a-b17f-34f33b1597e8.jpg"
    }
}
