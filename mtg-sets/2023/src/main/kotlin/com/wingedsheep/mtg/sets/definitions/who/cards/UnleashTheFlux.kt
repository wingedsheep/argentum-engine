package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.references.Player

val UnleashTheFlux = card("Unleash the Flux") {
    colorIdentity = ""
    typeLine = "Phenomenon"
    oracleText = "When you encounter Unleash the Flux, each player sacrifices a nonland permanent of their choice, then you flip a coin. If you lose the flip, repeat this process. (Then planeswalk away from this phenomenon.)"

    triggeredAbility {
        trigger = VariantTriggers.encounter()
        effect = Effects.RepeatWhile(
            body = Effects.Pipeline {
                val chosen = collectFrom(Player.ActivePlayerFirst) {
                    chooseExactly(1, gather(GameObjectFilter.NonlandPermanent.youControl()), prompt = "Sacrifice a nonland permanent")
                }
                sacrifice(chosen)
            } then Effects.FlipCoinsUntilLoss(storeWinsAs = "wins", mayStop = false, maxFlips = DynamicAmounts.fixed(1)),
            repeatCondition = RepeatCondition.WhileCondition(
                Conditions.CompareAmounts(DynamicAmounts.storedNumber("wins"), ComparisonOperator.EQ, 0)
            ),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "605"
        artist = "Shahab Alizadeh"
        imageUri = "https://cards.scryfall.io/normal/front/8/e/8e3c04ad-a8b5-453a-aff4-dce743b1c693.jpg?1783914450"
    }
}
