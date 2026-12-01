package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Mycosynth Wellspring
 * {2}
 * Artifact
 * When this artifact enters or is put into a graveyard from the battlefield, you may search your
 * library for a basic land card, reveal it, put it into your hand, then shuffle.
 */
val MycosynthWellspring = card("Mycosynth Wellspring") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "When this artifact enters or is put into a graveyard from the battlefield, you may search your library for a basic land card, reveal it, put it into your hand, then shuffle."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, reveal = true))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.May(Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, reveal = true))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "David Rapoza"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/097f7ab8-01fa-4699-943a-32075aecebc2.jpg?1783941293"
    }
}
