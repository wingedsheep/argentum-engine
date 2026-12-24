package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZimonesHypothesis = card("Zimone's Hypothesis") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "You may put a +1/+1 counter on a creature. Then choose odd or even. Return each creature with " +
        "power of the chosen quality to its owner's hand. (Zero is even.)"

    spell {
        effect = Effects.Pipeline {
            val chosen = chooseUpTo(
                1, gather(GameObjectFilter.Creature), useTargetingUI = true,
                prompt = "You may put a +1/+1 counter on a creature"
            )
            run(Effects.AddCountersToCollection(chosen, CounterType.PLUS_ONE_PLUS_ONE))
            val power = DynamicAmounts.powerOf(EffectTarget.IterationEntity)
            // Picked before any of them leaves, so a departing lord doesn't change the others' parity.
            fun bounceIf(condition: Condition) = Effects.Pipeline {
                val matching = collectFrom(GroupFilter.AllCreatures) { storeEntity(onlyIf = condition) }
                move(matching, CardDestination.ToZone(Zone.HAND))
            }
            run(Effects.ChooseAction(listOf(
                EffectChoice("Odd", bounceIf(Conditions.AmountIsOdd(power))),
                EffectChoice("Even", bounceIf(Conditions.AmountIsEven(power)))
            )))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Crystal Fae"
        flavorText = "\"There exists a theoretical infinity between the discrete atoms of reality. I'm simply appropriating that infinity as storage space.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ada2b522-219a-44be-98c1-83a02efdd709.jpg?1783909661"
        ruling("2024-09-20", "You choose odd or even while Zimone's Hypothesis is resolving. Players can't take any actions between the time you make that choice and the time creatures are returned to their owners' hands.")
    }
}
