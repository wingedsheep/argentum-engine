package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Near-Death Experience
 * {2}{W}{W}{W}
 * Enchantment
 * At the beginning of your upkeep, if you have exactly 1 life, you win the game.
 *
 * Test of Endurance's shape with an exact-life check: the life total is an intervening "if",
 * checked as the upkeep begins and again on resolution.
 */
val NearDeathExperience = card("Near-Death Experience") {
    manaCost = "{2}{W}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you have exactly 1 life, you win the game."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.lifeTotal(Player.You), ComparisonOperator.EQ, 1)
        effect = Effects.WinGame()
        description = "At the beginning of your upkeep, if you have exactly 1 life, you win the game."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Dan Murayama Scott"
        flavorText = "Lands ravaged, cities in ruins, so many lives sacrificed, and yet there was no other word for it but victory."
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77d61706-f9c1-4590-8057-7aa7fa199e6d.jpg?1783942004"
        ruling("2010-06-15", "This ability has an \"intervening 'if' clause.\" That means (1) the ability triggers only if you have exactly 1 life as your upkeep begins, and (2) the ability does nothing if your life total is anything other than 1 by the time it resolves.")
    }
}
