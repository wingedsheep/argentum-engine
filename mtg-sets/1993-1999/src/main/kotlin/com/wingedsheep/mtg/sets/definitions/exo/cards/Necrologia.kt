package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Necrologia = card("Necrologia") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Cast this spell only during your end step.\n" +
        "As an additional cost to cast this spell, pay X life.\n" +
        "Draw X cards."

    additionalCost(Costs.additional.PayXLife())

    spell {
        castOnlyIf(Conditions.IsInStep(Step.END))
        effect = Effects.DrawCards(DynamicAmounts.xValue())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Brom"
        flavorText = "\"My enemies' death yields threefold benefit: removal, reuse, and research.\"\n—Volrath"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c2ee9d9-20be-46f0-8752-1df50942f59c.jpg?1783946517"
        ruling("2004-10-04", "This spell is cast during the End step. Since you discard down to 7 cards in the cleanup step, this card is used before the discard.")
    }
}
