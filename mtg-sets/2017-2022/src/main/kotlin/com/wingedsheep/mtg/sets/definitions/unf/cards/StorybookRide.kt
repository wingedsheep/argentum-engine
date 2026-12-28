package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.AttractionFace
import com.wingedsheep.sdk.model.Rarity

val StorybookRide = card("Storybook Ride") {
    colorIdentity = ""
    typeLine = "Artifact — Attraction"
    oracleText = "Visit — Exile the top X cards of your library, where X is the number of Attractions you've visited this turn (including this one). You may play those cards this turn. At the beginning of the next end step, if any of those cards remain exiled, put them on the bottom of your library in any order."

    triggeredAbility {
        trigger = Triggers.you.visitsThisAttraction()
        effect = Effects.Pipeline {
            val cards = impulse(DynamicAmounts.attractionsVisitedThisTurn())
            run(Effects.CreateDelayedTrigger(
                step = Step.END,
                carry = listOf(cards),
                interveningIf = Conditions.CollectionContainsMatch(cards),
                effect = Effects.Pipeline { toLibraryBottom(cards) }
            ))
        }
    }

    metadata {
        attractionFaces = mapOf(
            "229a" to AttractionFace(setOf(2, 5, 6), "https://cards.scryfall.io/normal/front/a/4/a42aeb2e-26ca-49b1-8e4d-1454c3783a84.jpg?1783920479"),
            "229b" to AttractionFace(setOf(3, 4, 6), "https://cards.scryfall.io/normal/front/0/7/070cf701-53ae-463f-b6ce-47b489557e8a.jpg?1783920477"),
        )
        rarity = Rarity.RARE
        collectorNumber = "229a"
        artist = "Dmitry Burmak"
        flavorText = "The ride is whimsical and fun, except when it's broken."
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a42aeb2e-26ca-49b1-8e4d-1454c3783a84.jpg?1783920479"
        ruling("2022-10-07", "Storybook Ride doesn’t change when you can play the exiled cards. For example, if you exile a sorcery card, you can cast it only during your main phase when the stack is empty. If you exile a land card, you can play it only during your main phase and only if you have an available land play remaining.")
    }
}
