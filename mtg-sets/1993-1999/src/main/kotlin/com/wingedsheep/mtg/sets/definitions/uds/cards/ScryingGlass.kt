package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val ScryingGlass = card("Scrying Glass") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{3}, {T}: Choose a number greater than 0 and a color. Target opponent reveals their hand. If that " +
        "opponent reveals exactly the chosen number of cards of the chosen color, you draw a card."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        val t = target(Targets.Opponent)
        effect = Effects.ChooseNumberThen(
            minValue = 1,
            maxValue = Int.MAX_VALUE,
            then = Effects.ChooseColorThen(
                then = Effects.Pipeline {
                    run(Effects.RevealHand(t))
                    val matching = gather(Zone.HAND, t.asPlayer, GameObjectFilter.Any.withChosenColor())
                    run(Effects.If(
                        Conditions.CompareAmounts(matching.count, ComparisonOperator.EQ, DynamicAmounts.xValue()),
                        then = Effects.DrawCards(1)
                    ))
                }
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "137"
        artist = "Patrick Ho"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/7286819f-6c57-4503-898c-528786ad86e9.jpg?1783946055"
        ruling("2004-10-04", "The only valid colors are white, black, blue, red, and green.")
        ruling("2004-10-04", "You choose a target opponent on announcement. You choose a number and color during resolution, then the targeted opponent reveals their hand.")
    }
}
