package com.wingedsheep.mtg.sets.definitions.frc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val TurbulentWetlands = card("Turbulent Wetlands") {
    colorIdentity = "UB"
    typeLine = "Land — Island Swamp"
    oracleText = "({T}: Add {U} or {B}.)\n" +
        "This land enters tapped unless your opponents control eight or more lands."

    replacementEffect(
        EntersTapped(
            unlessCondition = Conditions.CompareAmounts(
                DynamicAmounts.battlefield(Player.EachOpponent, GameObjectFilter.Land).count(), ComparisonOperator.GTE, 8
            )
        )
    )

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLUE)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Piotr Dura"
        flavorText = "\"There is a deep sadness here . . . one I had not thought possible in this reality. Is it my understanding that's flawed or the Theorist's?\"\n—-Tam, field notes"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d86f7f8-492d-4e19-8b61-39084c6299ac.jpg?1789644179"
        ruling("2026-08-21", "Unlike some other dual lands, Turbulent Wetlands has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Drowned Catacomb (included in the Reality Fracture Commander deck).")
        ruling("2026-08-21", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
    }
}
