package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mayael's Aria
 * {R}{G}{W}
 * Enchantment
 * At the beginning of your upkeep, put a +1/+1 counter on each creature you control if you control
 * a creature with power 5 or greater. Then you gain 10 life if you control a creature with power 10
 * or greater. Then you win the game if you control a creature with power 20 or greater.
 *
 * None of the three "if"s is an intervening-if — the trigger always fires and every threshold is
 * checked on resolution. The three steps are a sequence of [Effects.If] gates, each evaluated against
 * the state the previous step left behind, so the counters can push a creature over the 10 and 20
 * thresholds in the same resolution (the 2009-05-01 ruling's 9-power example).
 */
val MayaelsAria = card("Mayael's Aria") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "RGW"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, put a +1/+1 counter on each creature you control if you " +
        "control a creature with power 5 or greater. Then you gain 10 life if you control a creature with " +
        "power 10 or greater. Then you win the game if you control a creature with power 20 or greater."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.If(
            Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(5)),
            Effects.ForEachInGroup(
                Filters.Group.creaturesYouControl,
                Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity)
            )
        ) then Effects.If(
            Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(10)),
            Effects.GainLife(10)
        ) then Effects.If(
            Conditions.YouControl(GameObjectFilter.Creature.powerAtLeast(20)),
            Effects.WinGame()
        )
        description = "At the beginning of your upkeep, put a +1/+1 counter on each creature you control if " +
            "you control a creature with power 5 or greater. Then you gain 10 life if you control a creature " +
            "with power 10 or greater. Then you win the game if you control a creature with power 20 or greater."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Steve Argyle"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfd6f5dc-2fa6-450a-a1b1-6b6e31773365.jpg?1783942413"
        ruling("2009-05-01", "This ability triggers at the beginning of each of your upkeeps. Whether you control any applicable creatures is checked only when the ability resolves.")
        ruling("2009-05-01", "The three parts of the ability happen sequentially. For example, if you control a creature with 9 power when the ability starts to resolve, you'll put a +1/+1 counter on each creature you control — and now, since you control a creature with 10 power, you'll gain 10 life.")
    }
}
