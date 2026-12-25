package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

val BrineSeer = card("Brine Seer") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{2}{U}, {T}: Reveal any number of blue cards in your hand. Counter target spell unless its " +
        "controller pays {1} for each card revealed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.Tap)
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
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f6e5575-b004-417f-9366-6ba7840a79e7.jpg?1783946081"
        ruling("2004-10-04", "You can reveal zero cards, and the controller of the spell can pay {0} to stop this or not pay {0} and let it be countered.")
    }
}
