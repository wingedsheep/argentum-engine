package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val MineIsTheOnlyTruth = card("Mine Is the Only Truth") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nWhenever a player casts a spell, you draw a card.\nAt the beginning of your upkeep, if you drew a card last turn, abandon this scheme."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts()
        effect = Effects.DrawCards(1)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.cardsDrawnLastTurn(), ComparisonOperator.GTE, 1)
        effect = VariantEffects.abandonScheme()
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "340"
        artist = "Eli Minaya"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70a37eed-0d6c-4164-8c1c-c67bc7d34b5f.jpg?1783909547"
        ruling("2024-09-20", "The first ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered.")
    }
}
