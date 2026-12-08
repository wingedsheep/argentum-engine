package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Mindlock Orb
 * {3}{U}
 * Artifact
 * Players can't search libraries.
 */
val MindlockOrb = card("Mindlock Orb") {
    manaCost = "{3}{U}"
    typeLine = "Artifact"
    oracleText = "Players can't search libraries."

    staticAbility {
        ability = PlayersCantSearchLibraries(affected = Player.Each)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "rk post"
        flavorText = "Rogue mechanists once rummaged through the wastes of the Tidehollow, constructing unauthorized golems to threaten the hegemony of the sphinxes. The orbs put a stop to that."
        imageUri = "https://cards.scryfall.io/normal/front/5/5/55c84e9f-ccbb-4fbc-98e1-4072968a1f8a.jpg?1783942572"
    }
}
