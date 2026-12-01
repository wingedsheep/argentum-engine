package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Darksteel Relic
 * {0}
 * Artifact
 * Indestructible (Effects that say "destroy" don't destroy this artifact.)
 */
val DarksteelRelic = card("Darksteel Relic") {
    manaCost = "{0}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Indestructible (Effects that say \"destroy\" don't destroy this artifact.)"

    keywords(Keyword.INDESTRUCTIBLE)

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "134"
        artist = "Daniel Ljunggren"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fd8c918-62d9-41be-a3e1-32ddac71b7e7.jpg?1783941297"
    }
}
