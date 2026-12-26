package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource

/**
 * Entomb
 * {B}
 * Instant
 * Search your library for a card, put that card into your graveyard, then shuffle.
 */
val Entomb = card("Entomb") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Search your library for a card, put that card into your graveyard, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val found = chooseExactly(1, library, prompt = "Choose a card to put into your graveyard")
            move(found, CardDestination.ToZone(Zone.GRAVEYARD))
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Ron Spears"
        flavorText = "A grave is the safest place to store ill-gotten treasures."
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f60a2091-fb97-4f04-911b-fce9b6351044.jpg?1783945246"
    }
}
