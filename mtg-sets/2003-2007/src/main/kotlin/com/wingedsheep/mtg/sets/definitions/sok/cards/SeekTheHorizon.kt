package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SeekTheHorizon = card("Seek the Horizon") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for up to three basic land cards, reveal them, put them into your hand, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, count = 3, reveal = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "147"
        artist = "Eric Polak"
        flavorText = "\"I've seen this great land from every angle. I know its every tree, stone, and river bend. Yet I have come to realize that knowing a thing is not the same as healing it.\"\n—Diary of Azusa"
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49f8a9e7-f505-4fc5-b820-0af1ee1960c7.jpg?1783944134"
    }
}
