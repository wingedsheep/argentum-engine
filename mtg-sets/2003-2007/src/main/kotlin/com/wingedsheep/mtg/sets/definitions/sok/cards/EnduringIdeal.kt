package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val EnduringIdeal = card("Enduring Ideal") {
    manaCost = "{5}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Search your library for an enchantment card, put it onto the battlefield, then shuffle.\n" +
        "Epic (For the rest of the game, you can't cast spells. At the beginning of each of your upkeeps, copy this spell except for its epic ability.)"

    keywords(Keyword.EPIC)

    spell {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Enchantment, destination = SearchDestination.BATTLEFIELD)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7dc7091e-0c98-434d-9190-dcab813d3e14.jpg?1783944172"
    }
}
