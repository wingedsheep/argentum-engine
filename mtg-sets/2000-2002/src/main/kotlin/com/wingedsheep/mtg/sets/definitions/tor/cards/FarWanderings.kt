package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val FarWanderings = card("Far Wanderings") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for a basic land card, put that card onto the battlefield tapped, then shuffle.\n" +
        "Threshold — If there are seven or more cards in your graveyard, instead search your library for " +
        "up to three basic land cards, put them onto the battlefield tapped, then shuffle."

    spell {
        effect = Effects.If(
            Conditions.CardsInGraveyardAtLeast(7),
            Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, count = 3, destination = SearchDestination.BATTLEFIELD, entersTapped = true),
            Patterns.Library.searchLibrary(GameObjectFilter.BasicLand, count = 1, destination = SearchDestination.BATTLEFIELD, entersTapped = true)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "125"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd3a735a-5f51-41af-99d1-92296cec7b22.jpg?1783945142"
    }
}
