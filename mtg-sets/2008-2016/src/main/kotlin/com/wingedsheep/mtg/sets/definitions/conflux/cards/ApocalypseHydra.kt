package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator

/**
 * Apocalypse Hydra
 * {X}{R}{G}
 * Creature — Hydra
 * 0/0
 *
 * This creature enters with X +1/+1 counters on it. If X is 5 or more, it enters with an
 * additional X +1/+1 counters on it.
 * {1}{R}, Remove a +1/+1 counter from this creature: It deals 1 damage to any target.
 *
 * Both sentences of the first paragraph are one enters-with replacement: X counters, or 2X when
 * X is 5 or more. X is read with [DynamicAmounts.castX] — the announced X carried onto the
 * permanent — so the threshold checks the chosen number, not the mana actually spent (ruling).
 */
val ApocalypseHydra = card("Apocalypse Hydra") {
    manaCost = "{X}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Hydra"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it. If X is 5 or more, it enters with " +
        "an additional X +1/+1 counters on it.\n" +
        "{1}{R}, Remove a +1/+1 counter from this creature: It deals 1 damage to any target."

    val x = DynamicAmounts.castX()
    replacementEffect(
        EntersWithDynamicCounters(
            count = DynamicAmounts.conditional(
                condition = Conditions.CompareAmounts(x, ComparisonOperator.GTE, 5),
                ifTrue = x * 2,
                ifFalse = x,
            )
        )
    )

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{1}{R}"),
            Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE, 1),
        )
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
        description = "{1}{R}, Remove a +1/+1 counter from this creature: It deals 1 damage to any target."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "98"
        artist = "Jason Chan"
        imageUri = "https://cards.scryfall.io/normal/front/4/f/4fc4bf11-dece-4cb7-bef1-69391488f987.jpg?1783942471"
        ruling("2009-02-01", "For example, if X is 4, Apocalypse Hydra enters with four +1/+1 counters on it, but if X is 5, it enters with ten +1/+1 counters on it.")
        ruling("2009-02-01", "The first ability checks the number you chose for X, not the amount of mana you actually spent.")
    }
}
