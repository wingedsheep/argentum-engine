package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Helix Pinnacle
 * {G}
 * Enchantment
 *
 * The upkeep check is an intervening "if" (ruling 2008-08-01): it doesn't trigger below 100 tower
 * counters and does nothing if the count dropped under 100 by resolution. If the Pinnacle left the
 * battlefield in between, `countersOnSelf` reads the counters it last had there.
 */
val HelixPinnacle = card("Helix Pinnacle") {
    manaCost = "{G}"
    typeLine = "Enchantment"
    oracleText = "Shroud (This enchantment can't be the target of spells or abilities.)\n" +
        "{X}: Put X tower counters on this enchantment.\n" +
        "At the beginning of your upkeep, if there are 100 or more tower counters on this enchantment, " +
        "you win the game."

    keywords(Keyword.SHROUD)

    activatedAbility {
        cost = Costs.Mana("{X}")
        effect = Effects.AddDynamicCounters(CounterType.TOWER, DynamicAmounts.xValue(), EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.countersOnSelf(CounterType.TOWER),
            ComparisonOperator.GTE,
            100
        )
        effect = Effects.WinGame(
            target = EffectTarget.Controller,
            message = "Helix Pinnacle reached 100 tower counters."
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9c1121df-b03e-4ad9-8c45-c3b4066e4a39.jpg?1783942680"
        ruling("2008-08-01", "Helix Pinnacle’s triggered ability has an “intervening ‘if’ clause.” That means (1) the ability won’t trigger at all unless Helix Pinnacle already has 100 or more tower counters on it as your upkeep begins, and (2) the ability will do nothing if Helix Pinnacle has lost enough counters such that it has fewer than 100 counters on it when the ability resolves.")
        ruling("2008-08-01", "If Helix Pinnacle leaves the battlefield before its triggered ability resolves, check the number of counters that were on it as it last existed on the battlefield.")
    }
}
