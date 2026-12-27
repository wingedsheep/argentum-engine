package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.references.Player

val YourNightmaresAreDelicious = card("Your Nightmares Are Delicious") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, each opponent who has more than five cards in hand discards cards equal to the difference. Then if fewer than three cards were discarded this way, you draw three cards."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Pipeline {
            val excess = DynamicAmounts.nonNegative(DynamicAmounts.cardsInYourHand() - 5)
            val discarded = discardTogether(Player.EachOpponent, excess)
            ifThen(Conditions.CompareAmounts(discarded.count, ComparisonOperator.LT, 3)) {
                run(Effects.DrawCards(3))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "365"
        artist = "Lars Grant-West"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7f9b608-9f76-4af7-8b03-f6f3aa463ac5.jpg?1783909529"
    }
}
