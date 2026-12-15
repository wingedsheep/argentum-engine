package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.TimingRule

/**
 * Magus of the Library
 * {G}{G}
 * Creature — Human Wizard
 * 1/1
 * {T}: Add {C}.
 * {T}: Draw a card. Activate only if you have exactly seven cards in hand.
 *
 * The Magus of Library of Alexandria, scripted the same way: "exactly seven" is the conjunction
 * of at-least-7 and at-most-7, checked only on activation.
 */
val MagusOfTheLibrary = card("Magus of the Library") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{T}: Add {C}.\n{T}: Draw a card. Activate only if you have exactly seven cards in hand."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddColorlessMana(1)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.DrawCards(1)
        restrictions = listOf(
            ActivationRestriction.All(
                listOf(
                    ActivationRestriction.OnlyIfCondition(Conditions.CardsInHandAtLeast(7)),
                    ActivationRestriction.OnlyIfCondition(Conditions.CardsInHandAtMost(7)),
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "134"
        artist = "Wayne Reynolds"
        flavorText = "The ancient books slowly crumbled, their secrets turning to dust. But their every word sings within the magus's head."
        imageUri = "https://cards.scryfall.io/normal/front/8/9/899db99b-df27-4848-a23d-5c645deae450.jpg?1783943140"
        ruling("2004-10-04", "You may tap multiples of these in response to each other because the requirement for 7 cards is checked only at the time the ability is announced and not again when it resolves.")
    }
}
