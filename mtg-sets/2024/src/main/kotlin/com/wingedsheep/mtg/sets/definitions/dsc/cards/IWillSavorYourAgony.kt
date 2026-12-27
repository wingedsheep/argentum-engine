package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val IWillSavorYourAgony = card("I Will Savor Your Agony") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose three. You may choose the same mode more than once.\n• Destroy target creature.\n• Target player draws a card.\n• Target player gains 5 life."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        effect = Effects.Modal(
            modes = listOf(
                mode("Destroy target creature") {
                    effect = Effects.Destroy(target(TargetFilter.Creature))
                },
                mode("Target player draws a card") {
                    effect = Effects.DrawCards(1, target(Targets.Player))
                },
                mode("Target player gains 5 life") {
                    effect = Effects.GainLife(5, target(Targets.Player))
                }
            ),
            chooseCount = 3,
            allowRepeat = true
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "338"
        artist = "Michael Walsh"
        imageUri = "https://cards.scryfall.io/normal/front/e/a/eac686d2-9d30-4c9f-9b29-63b9bf91c647.jpg?1783909541"
    }
}
