package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.LookAudience

val MoralityShift = card("Morality Shift") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Exchange your graveyard and library. Then shuffle your library."

    spell {
        effect = Effects.Pipeline {
            // Snapshot both zones first. The graveyard ordering prompt covers the entire incoming library.
            val library = gather(CardSource.FromZone(Zone.LIBRARY), lookAudience = LookAudience.None)
            val graveyard = gather(Zone.GRAVEYARD)
            toLibraryBottom(graveyard, order = CardOrder.Preserve)
            toGraveyard(library)
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Jerry Tiritilli"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5c83e4d-ccc1-4ebf-9e74-2cc1ff9a7b07.jpg"
        ruling("2004-10-04", "The exchange still happens if either your graveyard or your library is empty.")
        ruling("2004-10-04", "You decide how to order the cards that enter your graveyard.")
    }
}
