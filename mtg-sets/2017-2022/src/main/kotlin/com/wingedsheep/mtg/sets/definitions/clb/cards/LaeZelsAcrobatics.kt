package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination

val LaeZelsAcrobatics = card("Lae'zel's Acrobatics") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Exile all nontoken creatures you control, then roll a d20.\n" +
        "1—9 | Return those cards to the battlefield under their owner's control at the beginning of the " +
        "next end step.\n" +
        "10—20 | Return those cards to the battlefield under their owner's control, then exile them again. " +
        "Return those cards to the battlefield under their owner's control at the beginning of the next " +
        "end step."

    spell {
        effect = Effects.Pipeline {
            val group = moveTracked(gather(GameObjectFilter.Creature.nontoken().youControl()), CardDestination.ToZone(Zone.EXILE))
            val die = rollDiceResult(sides = 20)
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.LT, DynamicAmounts.fixed(10))) {
                run(Effects.CreateDelayedTrigger(
                            effect = Effects.Pipeline { move(group, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true) },
                            step = Step.END, fireOnce = true, carry = listOf(group)
                        ))
            }
            ifThen(Conditions.CompareAmounts(die.amount, ComparisonOperator.GTE, DynamicAmounts.fixed(10))) {
                val returned = moveTracked(group, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
                val again = moveTracked(returned, CardDestination.ToZone(Zone.EXILE))
                run(Effects.CreateDelayedTrigger(
                            effect = Effects.Pipeline { move(again, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true) },
                            step = Step.END, fireOnce = true, carry = listOf(again)
                        ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Tatiana Kirgetova"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d102241-4463-437f-b2bb-f574d9dbbd1e.jpg?1783922809"
        ruling("2022-06-10", "Auras attached to the exiled creatures will be put into their owners' graveyards. Any Equipment will become unattached and remain on the battlefield. Any counters on the exiled creatures will cease to exist. When the cards return to the battlefield, they will be new objects with no connection to the cards that were exiled.")
        ruling("2022-06-10", "Any abilities that trigger during the resolution of Lae'zel's Acrobatics will wait to go on the stack until after it's finished resolving. That means that if you roll 10–20, any abilities that trigger when the creatures are exiled the first time, return to the battlefield, or are exiled the second time can be put on the stack in any order. The active player puts their abilities on the stack first in an order of their choice, followed by every other player in turn order. The last ability to be put on the stack will be the first to resolve.")
        ruling("2022-06-10", "The creatures you control are exiled before you roll a die. Notably, this means that if any of those creatures have abilities that replace a die roll or trigger due to a die roll, those won't occur.")
    }
}
