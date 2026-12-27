package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val EnigmaRidges = card("Enigma Ridges") {
    colorIdentity = ""
    typeLine = "Plane — Echoir"
    oracleText = "When you planeswalk to Enigma Ridges, each player who controls fewer lands than the player who controls the most lands searches their library for a number of basic land cards less than or equal to the difference, reveals them, puts them into their hand, then shuffles.\nWhenever chaos ensues, draw a card, then you may put a land card from your hand onto the battlefield."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        val lands = DynamicAmounts.landsYouControl()
        val most = DynamicAmounts.greatestAmongPlayers(lands)
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.If(
                Conditions.CompareAmounts(most, ComparisonOperator.GT, lands),
                Patterns.Library.searchLibrary(
                    GameObjectFilter.BasicLand, count = DynamicAmount.Subtract(most, lands), reveal = true
                )
            )
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.DrawCards(1) then Effects.May(Patterns.Hand.putFromHand(GameObjectFilter.Land))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "48"
        artist = "Eytan Zana"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a4400c14-2aed-4018-a3fb-7de2b0456c07.jpg?1783917282"
    }
}
