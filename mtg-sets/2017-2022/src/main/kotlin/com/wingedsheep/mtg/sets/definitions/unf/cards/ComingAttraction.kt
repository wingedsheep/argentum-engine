package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val ComingAttraction = card("Coming Attraction") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Search your library for a basic land card, put it onto the battlefield tapped, then shuffle. Open an Attraction. (Put the top card of your Attraction deck onto the battlefield.)"

    spell {
        effect = Patterns.Library.searchLibrary(
            GameObjectFilter.BasicLand, 1, SearchDestination.BATTLEFIELD, entersTapped = true
        ) then Effects.OpenAttraction()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "135"
        artist = "Dmitry Burmak"
        flavorText = "The Astrotorium adds new attractions almost as fast as Captain Nebula can crash them into asteroids."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93a0f726-fc72-42ac-b350-3c2813abefa4.jpg?1783920556"
    }
}
