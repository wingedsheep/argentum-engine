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

val TurbulentCrater = card("Turbulent Crater") {
    colorIdentity = "BR"
    typeLine = "Land — Swamp Mountain"
    oracleText = "({T}: Add {B} or {R}.)\n" +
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
        effect = Effects.AddMana(Color.BLACK)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Piotr Dura"
        flavorText = "\"The Theorist swears this Multiverse will be free of suffering, but part of me wonders if he just plans on hiding it better.\"\n—Tam, field notes"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cb04417-063e-45f7-86d3-7648111d04d7.jpg?1789644165"
        ruling("2026-08-21", "Unlike some other dual lands, Turbulent Crater has two basic land types. It's not basic, so effects that search for basic lands can't find it, but it does have the appropriate land types for effects such as that of Dragonskull Summit (\"This land enters tapped unless you control a Swamp or a Mountain.\").")
        ruling("2026-08-21", "If this land enters the battlefield at the same time as any number of lands your opponents control, those other lands are not counted when determining if this land enters the battlefield tapped or untapped.")
    }
}
