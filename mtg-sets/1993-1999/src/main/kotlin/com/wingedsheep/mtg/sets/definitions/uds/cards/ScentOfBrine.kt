package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val ScentOfBrine = card("Scent of Brine") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Reveal any number of blue cards in your hand. Counter target spell unless its controller pays {1} " +
        "for each card revealed this way."

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.BLUE))
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of blue cards from your hand"
            )
            reveal(revealed)
            // Even a payment of {0} can be declined.
            run(Effects.If(
                Conditions.CompareAmounts(revealed.count, ComparisonOperator.EQ, 0),
                then = Effects.CounterUnlessPays("{0}"),
                otherwise = Effects.CounterUnlessDynamicPays(revealed.count)
            ))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "45"
        artist = "Greg Staples"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d117bf8d-23ec-4f9d-99d0-3a990c5f7075.jpg?1783946077"
        ruling("2004-10-04", "You reveal cards during resolution.")
    }
}
