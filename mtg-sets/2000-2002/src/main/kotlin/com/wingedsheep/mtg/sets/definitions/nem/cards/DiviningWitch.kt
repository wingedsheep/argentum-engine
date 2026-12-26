package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.namedFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource

val DiviningWitch = card("Divining Witch") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{1}{B}, {T}, Discard a card: Choose a card name. Exile the top six cards of your library, then " +
        "reveal cards from the top of your library until you reveal a card with the chosen name. Put that " +
        "card into your hand and exile all other cards revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Tap, Costs.Discard())
        effect = Effects.Pipeline {
            val name = chooseCardName(prompt = "Choose a card name")
            exile(gather(CardSource.TopOfLibrary(6)))
            run(Patterns.Library.revealUntilMatchToHand(
                filter = GameObjectFilter.Any.namedFromVariable(name),
                restDestination = CardDestination.ToZone(Zone.EXILE),
                restOrder = CardOrder.Preserve
            ))
        }
        description = "{1}{B}, {T}, Discard a card: Name a card. Exile the top six cards, then reveal until you " +
            "find the named card. Put it into your hand and exile the rest."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be981eef-9dd2-4233-82c9-03f9f2e82c59.jpg?1783945828"
        ruling("2004-10-04", "You name a card during resolution of the ability.")
    }
}
