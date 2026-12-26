package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Diabolic Tutor
 * {2}{B}{B}
 * Sorcery
 * Search your library for a card, put that card into your hand, then shuffle.
 */
val DiabolicTutor = card("Diabolic Tutor") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search your library for a card, put that card into your hand, then shuffle."
    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val found = chooseExactly(1, library, prompt = "Choose a card to put into your hand")
            toHand(found)
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "Rick Farrell"
        flavorText = "The best ideas often come from the worst minds."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f6cf7e1b-00ea-46f8-a20a-76c307167854.jpg"
    }
}
