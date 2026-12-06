package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

/**
 * Growth Spasm — Rise of the Eldrazi #186
 * {2}{G} · Sorcery
 *
 * Search your library for a basic land card, put it onto the battlefield tapped, then shuffle.
 * Create a 0/1 colorless Eldrazi Spawn creature token. It has "Sacrifice this token: Add {C}."
 */
val GrowthSpasm = card("Growth Spasm") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for a basic land card, put it onto the battlefield tapped, then shuffle. " +
        "Create a 0/1 colorless Eldrazi Spawn creature token. It has \"Sacrifice this token: Add {C}.\""

    spell {
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand,
            destination = SearchDestination.BATTLEFIELD,
            entersTapped = true
        ) then Effects.CreateEldraziSpawn(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "186"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/6/1/61d6a649-ae48-4cf1-b0e3-ba627b4ac1e1.jpg?1783941965"
    }
}
