package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CateranSummons = card("Cateran Summons") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Search your library for a Mercenary card, reveal that card, put it into your hand, then shuffle."

    spell {
        effect = Patterns.Library.searchLibrary(GameObjectFilter.Any.withSubtype(Subtype.MERCENARY), reveal = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Alan Pollack"
        flavorText = "Even when recruitment is slow, the guild can always cook something up."
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af3de1f9-9038-4352-b4bf-2e9c5c27495a.jpg?1783945954"
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
