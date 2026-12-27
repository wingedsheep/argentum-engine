package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val IvoryCraneNetsuke = card("Ivory Crane Netsuke") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, if you have seven or more cards in hand, you gain 4 life."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CardsInHandAtLeast(7)
        effect = Effects.GainLife(4)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "155"
        artist = "Greg Hildebrandt"
        flavorText = "It is said that the feathers of a crane are clouds, plucked and sewn together by the hands of the kami."
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfd84d1a-1e74-4779-996f-f8518f0b5f8c.jpg?1783944131"
    }
}
