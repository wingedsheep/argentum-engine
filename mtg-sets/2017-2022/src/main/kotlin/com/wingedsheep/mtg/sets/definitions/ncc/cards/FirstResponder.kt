package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FirstResponder = card("First Responder") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Ogre Citizen"
    power = 3
    toughness = 3
    oracleText = "Vigilance\n" +
        "At the beginning of your end step, you may return another creature you control to its owner's " +
        "hand, then put a number of +1/+1 counters equal to that creature's power on this creature."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val candidates = gather(GameObjectFilter.Creature.youControl(), excludeSelf = true)
            val chosen = chooseUpTo(1, candidates, prompt = "You may return another creature to its owner’s hand", useTargetingUI = true)
            ifNotEmpty(chosen) {
                val power = storeNumber(DynamicAmounts.powerOf(chosen.asTarget))
                run(Effects.IfYouDo(
                    Effects.ReturnToHand(chosen.asTarget),
                    Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, power.amount, EffectTarget.Self),
                    successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.RETURNED_TO_HAND)
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "60"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3688a806-9bff-4106-a14e-81d00bc6c87c.jpg?1783923355"
    }
}
