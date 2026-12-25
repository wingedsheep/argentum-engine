package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ImaginaryPet = card("Imaginary Pet") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, if you have a card in hand, return this creature to its owner's " +
        "hand."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CardsInHandAtLeast(1)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Heather Hudson"
        flavorText = "\"It followed me home. Can I keep it?\""
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1aa19ecb-146e-4109-b4ef-74675b35d8c4.jpg?1783946359"
        ruling("2005-08-01", "Imaginary Pet’s ability triggers only if you have cards in your hand as your upkeep begins, and the ability checks again as it resolves. If your hand is empty at both those times, Imaginary Pet stays on the battlefield.")
    }
}
