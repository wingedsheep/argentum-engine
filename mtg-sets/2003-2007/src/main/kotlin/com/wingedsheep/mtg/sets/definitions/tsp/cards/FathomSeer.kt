package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Fathom Seer — Time Spiral #62
 * {1}{U}
 * Creature — Illusion
 * 1/3
 * Morph—Return two Islands you control to their owner's hand.
 * When this creature is turned face up, draw two cards.
 *
 * The morph cost is a non-mana `ReturnToHand` atom paid through `CostPaymentService` when the
 * creature is turned face up (Raven Guild Initiate's shape, with Gush's two-Island filter). Any
 * land with the Island subtype qualifies, not just basics.
 */
val FathomSeer = card("Fathom Seer") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 1
    toughness = 3
    oracleText = "Morph—Return two Islands you control to their owner's hand. (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)\n" +
        "When this creature is turned face up, draw two cards."

    triggeredAbility {
        trigger = Triggers.self.turnedFaceUp()
        effect = Effects.DrawCards(2)
        description = "When this creature is turned face up, draw two cards."
    }

    morphCost = Costs.pay.ReturnToHand(GameObjectFilter.Land.withSubtype(Subtype.ISLAND), count = 2)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20de275a-2e11-4452-8037-bc397dd53a8c.jpg?1783943243"
    }
}
