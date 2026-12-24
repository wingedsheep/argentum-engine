package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Predict = card("Predict") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose a card name, then target player mills a card. If a card with the chosen name was milled " +
        "this way, you draw two cards. Otherwise, you draw a card."

    spell {
        val t = target(Targets.Player)
        effect = Effects.Pipeline {
            val name = chooseCardName(prompt = "Choose a card name")
            run(Patterns.Library.mill(1, t))
            run(Effects.If(
                Conditions.CollectionContainsMatch(Patterns.Library.milled, GameObjectFilter.Any.namedFromVariable(name)),
                Effects.DrawCards(2),
                Effects.DrawCards(1)
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04dc842c-3250-44ed-906c-38f14bf1f0e2.jpg?1783945259"
    }
}
