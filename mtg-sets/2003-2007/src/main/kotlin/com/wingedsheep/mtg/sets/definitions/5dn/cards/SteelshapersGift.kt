package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource

val SteelshapersGift = card("Steelshaper's Gift") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Search your library for an Equipment card, reveal that card, put it into your hand, then shuffle."

    spell {
        effect = Effects.Pipeline {
            val library = gather(CardSource.FromZone(Zone.LIBRARY), search = true)
            val chosen = chooseUpTo(
                1, library, filter = GameObjectFilter.Any.withSubtype("Equipment"), showAllCards = true,
                prompt = "Search for an Equipment card"
            )
            toHand(chosen, revealed = true)
            run(Effects.ShuffleLibrary())
            run(Effects.EmitLibrarySearched())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "19"
        artist = "Greg Hildebrandt"
        flavorText = "Some blades seek their own wielders."
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db75b77f-a230-4bad-b697-a40687671842.jpg?1783944407"
    }
}
