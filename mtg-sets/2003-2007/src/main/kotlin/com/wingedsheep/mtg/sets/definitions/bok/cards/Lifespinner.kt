package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val Lifespinner = card("Lifespinner") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spirit"
    power = 3
    toughness = 3
    oracleText = "{T}, Sacrifice three Spirits: Search your library for a legendary Spirit permanent card, put it onto the battlefield, then shuffle."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.SacrificeMultiple(3, GameObjectFilter.Permanent.withSubtype("Spirit"))
        )
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Permanent.legendary().withSubtype("Spirit"),
            destination = SearchDestination.BATTLEFIELD
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "133"
        artist = "Cara Mitten"
        flavorText = "\"The husk splits like a madman's smile And mystery steps forth.\"\n—Snow-Fur, kitsune poet"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c6a83083-f7c6-4ddf-aee9-538a1778697d.jpg?1783944183"
    }
}
