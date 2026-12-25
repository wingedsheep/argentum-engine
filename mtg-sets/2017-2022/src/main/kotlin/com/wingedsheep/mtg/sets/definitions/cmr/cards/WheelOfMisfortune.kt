package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WheelOfMisfortune = card("Wheel of Misfortune") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player secretly chooses a number 0 or greater, then all players reveal those numbers " +
        "simultaneously and determine the highest and lowest numbers revealed this way. Wheel of " +
        "Misfortune deals damage equal to the highest number to each player who chose that number. Each " +
        "player who didn't choose the lowest number discards their hand, then draws seven cards."

    spell {
        effect = Effects.SecretNumbers(
            maxValue = DynamicAmounts.fixed(Int.MAX_VALUE),
            outcomeMinValue = 0,
            highestEffect = Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.Controller),
            aboveLowestEffect = Patterns.Hand.discardHand(EffectTarget.Controller) then Effects.DrawCards(7),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "211"
        artist = "J.P. Targete"
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74177b51-a300-49d9-8ea7-557b19cf80c7.jpg?1783928800"
        ruling("2020-11-10", "The number of players choosing the highest number doesn't change how much damage is dealt. For example, if the four players in your game reveal 4, 7, 7, and 7, Wheel of Misfortune will deal 7 damage to each of the last three players and those three players will discard their hand and draw seven cards.")
        ruling("2020-11-10", "For each player to secretly choose a number, that player should write down their chosen number without showing it to anyone else. Each player then keeps their number secret until all players simultaneously reveal their numbers.")
    }
}
