package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

val SqueesRevenge = card("Squee's Revenge") {
    manaCost = "{1}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Choose a number. Flip a coin that many times or until you lose a flip, whichever comes first. If " +
        "you win all the flips, draw two cards for each flip."

    spell {
        val flips = DynamicAmounts.xValue()
        val wins = DynamicAmounts.storedNumber("wins")
        effect = Effects.ChooseNumberThen(
            maxValue = Int.MAX_VALUE,
            prompt = "How many coin flips will you try to win?",
            then = Effects.FlipCoinsUntilLoss(mayStop = false, maxFlips = flips) then
                Effects.If(
                    condition = Conditions.CompareAmounts(wins, ComparisonOperator.EQ, flips),
                    then = Effects.DrawCards(wins * 2),
                    descriptionOverride = "If you win all the flips, draw two cards for each flip."
                )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "123"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b391ee3-c1cd-47bc-9540-977cbc32913e.jpg?1783945330"
    }
}
