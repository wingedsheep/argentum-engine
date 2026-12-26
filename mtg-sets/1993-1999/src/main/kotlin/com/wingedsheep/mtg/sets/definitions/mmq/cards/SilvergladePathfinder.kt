package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val SilvergladePathfinder = card("Silverglade Pathfinder") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dryad Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}{G}, {T}, Discard a card: Search your library for a basic land card, put that card onto the " +
        "battlefield tapped, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.Tap, Costs.DiscardCard)
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.BasicLand, destination = SearchDestination.BATTLEFIELD, entersTapped = true
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "270"
        artist = "rk post"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bc99b33-ce06-4a44-8b23-300b41b2b2fe.jpg?1783945921"
        ruling("2004-10-04", "Because the “search” requires you to find a card with certain characteristics, you don’t have to find the card if you don’t want to.")
    }
}
