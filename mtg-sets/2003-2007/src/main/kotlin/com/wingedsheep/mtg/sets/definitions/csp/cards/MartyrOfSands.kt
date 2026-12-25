package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.values.DynamicAmount

/**
 * Martyr of Sands
 * {W}
 * Creature — Human Cleric
 * 1/1
 *
 * {1}, Reveal X white cards from your hand, Sacrifice this creature: You gain three times X life.
 *
 * How many cards are revealed is X ([Costs.RevealX]); revealing none is legal and gains nothing.
 */
val MartyrOfSands = card("Martyr of Sands") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{1}, Reveal X white cards from your hand, Sacrifice this creature: You gain three times X life."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}"),
            Costs.RevealX(GameObjectFilter.Any.withColor(Color.WHITE)),
            Costs.SacrificeSelf
        )
        effect = Effects.GainLife(DynamicAmount.Multiply(DynamicAmounts.xValue(), 3))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "15"
        artist = "Randy Gallegos"
        flavorText = "\"Only in our vulnerability is there true power, and that power is life itself.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/9/59c55105-bffc-43dc-b5f3-2e6bb9323230.jpg?1783943368"
        ruling("2006-07-15", "If one of the cards that's revealed to pay the cost leaves its owner's hand before the ability resolves, it stops being revealed, but the value of X is not affected.")
    }
}
