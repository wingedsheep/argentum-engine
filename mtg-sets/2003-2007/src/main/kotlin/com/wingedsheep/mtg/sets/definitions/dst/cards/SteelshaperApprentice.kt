package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SteelshaperApprentice = card("Steelshaper Apprentice") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 1
    toughness = 3
    oracleText = "{W}, {T}, Return this creature to its owner's hand: Search your library for an Equipment card, " +
        "reveal that card, put it into your hand, then shuffle."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap, Costs.ReturnSelfToHand)
        effect = Patterns.Library.searchLibrary(
            GameObjectFilter.Any.withSubtype("Equipment"),
            reveal = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Greg Hildebrandt"
        flavorText = "Theirs is a craft brought about by necessity, now raised to the level of art."
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4793de1-4d5d-4538-b48f-db5d31757bcc.jpg?1783944451"
    }
}
