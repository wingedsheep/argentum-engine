package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Ketria = card("Ketria") {
    colorIdentity = ""
    typeLine = "Plane — Ikoria"
    oracleText = "When you planeswalk to Ketria and at the beginning of your upkeep, put your choice of a vigilance, menace, or trample counter on target creature you control.\nWhenever chaos ensues, exile cards from the top of your library until you exile a nonland permanent card. Put that card onto the battlefield or into your hand."

    triggeredAbility {
        trigger = VariantTriggers.planeswalkTo()
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Vigilance", Effects.AddCounters(CounterType.VIGILANCE, 1, creature)),
                EffectChoice("Menace", Effects.AddCounters(CounterType.MENACE, 1, creature)),
                EffectChoice("Trample", Effects.AddCounters(CounterType.TRAMPLE, 1, creature))
            )
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.ChooseAction(
            listOf(
                EffectChoice("Vigilance", Effects.AddCounters(CounterType.VIGILANCE, 1, creature)),
                EffectChoice("Menace", Effects.AddCounters(CounterType.MENACE, 1, creature)),
                EffectChoice("Trample", Effects.AddCounters(CounterType.TRAMPLE, 1, creature))
            )
        )
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Effects.Pipeline {
            val (card, revealed) = gatherUntilMatch(GameObjectFilter.NonlandPermanent)
            exile(revealed)
            ifNotEmpty(card) {
                run(Effects.ChooseAction(listOf(
                    EffectChoice("Put onto the battlefield", Effects.PutOntoBattlefield(card.asTarget(0))),
                    EffectChoice("Put into your hand", Effects.ReturnToHand(card.asTarget(0)))
                )))
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "Piotr Dura"
        imageUri = "https://cards.scryfall.io/normal/front/8/d/8d63dc8a-101c-4b12-bf56-06a8a3cea64e.jpg?1783917279"
        ruling("2023-04-14", "You choose which counter you’re putting on the target creature as Ketria’s first ability resolves.")
        ruling("2023-04-14", "While resolving the chaos ability, the cards you exile before exiling a nonland permanent card remain exiled.")
    }
}
