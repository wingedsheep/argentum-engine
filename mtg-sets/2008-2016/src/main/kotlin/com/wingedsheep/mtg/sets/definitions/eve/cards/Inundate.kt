package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Inundate
 * {3}{U}{U}{U}
 * Sorcery
 * Return all nonblue creatures to their owners' hands.
 */
val Inundate = card("Inundate") {
    manaCost = "{3}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Return all nonblue creatures to their owners' hands."

    spell {
        effect = Patterns.Group.returnAllToHand(
            GroupFilter(GameObjectFilter.Creature.notColor(Color.BLUE))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Mark Zug"
        flavorText = "\"For years, the landfolk have emptied their refuse into the waters. It's time to return the favor.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/5/d5047c92-2885-4a7b-b51f-f3e093dca5ad.jpg?1783942690"
        ruling("2008-08-01", "A hybrid creature that's blue and another color is *not* a nonblue creature. Since it's blue, it can't be nonblue!")
    }
}
