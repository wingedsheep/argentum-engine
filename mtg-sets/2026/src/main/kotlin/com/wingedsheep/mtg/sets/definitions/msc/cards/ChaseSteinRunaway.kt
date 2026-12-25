package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val ChaseSteinRunaway = card("Chase Stein, Runaway") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Hero"
    power = 2
    toughness = 2
    oracleText = "{T}, Discard a card: Exile the top card of your library. Until the end of your next turn, you may " +
        "play that card."

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Discard())
        effect = Patterns.Exile.impulse(1, MayPlayExpiry.UntilEndOfNextTurn)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "682"
        artist = "Jason Pastrana"
        flavorText = "The Steins lamented their son didn't inherit their genius. Chase was just glad he didn't inherit their evil."
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4dab13d-98c3-4f78-b9be-cf29826fcd59.jpg?1783903052"
    }
}
