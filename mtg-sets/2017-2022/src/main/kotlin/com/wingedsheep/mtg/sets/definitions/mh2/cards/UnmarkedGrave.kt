package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val UnmarkedGrave = card("Unmarked Grave") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search your library for a nonlegendary card, put that card into your graveyard, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.nonlegendary(), destination = SearchDestination.GRAVEYARD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "James Paick"
        flavorText = "\"I'm sure they were once someone important, but I couldn't tell you who they were.\"\n—Doros, expedition guide"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/492b368b-de32-45c1-8459-238aae54f9fc.jpg?1783926852"
    }
}
