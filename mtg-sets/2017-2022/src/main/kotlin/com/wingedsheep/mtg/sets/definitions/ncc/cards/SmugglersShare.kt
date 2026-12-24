package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val SmugglersShare = card("Smuggler's Share") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of each end step, draw a card for each opponent who drew two or more cards this " +
        "turn, then create a Treasure token for each opponent who had two or more lands enter the " +
        "battlefield under their control this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.DrawCards(DynamicAmounts.countPlayersWith(
                Player.EachOpponent,
                Conditions.CompareAmounts(DynamicAmounts.cardsDrawnThisTurn(Player.Candidate), ComparisonOperator.GTE, 2)
            )) then
            Effects.CreateTreasure(DynamicAmounts.countPlayersWith(
                Player.EachOpponent,
                Conditions.CompareAmounts(DynamicAmounts.landsEnteredUnderControlThisTurn(Player.Candidate), ComparisonOperator.GTE, 2)
            ))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Aaron Miller"
        flavorText = "One way or another, everyone gets paid what they're owed."
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87e58a16-f344-4a7c-9eca-a71f7c27ad97.jpg?1783923375"
    }
}
