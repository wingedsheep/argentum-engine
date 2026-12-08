package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Goblin Razerunners — Conflux #64
 * {2}{R}{R} · Creature — Goblin Warrior · 3/4
 *
 * {1}{R}, Sacrifice a land: Put a +1/+1 counter on this creature.
 * At the beginning of your end step, you may have this creature deal damage equal to the number of
 * +1/+1 counters on it to target player or planeswalker.
 *
 * The counter count is read at resolution through [DynamicAmounts.countersOnSelf], whose
 * last-known-information fallback covers the ruling that a Razerunners gone before the trigger
 * resolves still deals damage equal to the counters it last had on the battlefield.
 */
val GoblinRazerunners = card("Goblin Razerunners") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Warrior"
    power = 3
    toughness = 4
    oracleText = "{1}{R}, Sacrifice a land: Put a +1/+1 counter on this creature.\n" +
        "At the beginning of your end step, you may have this creature deal damage equal to the " +
        "number of +1/+1 counters on it to target player or planeswalker."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Sacrifice(GameObjectFilter.Land))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        description = "{1}{R}, Sacrifice a land: Put a +1/+1 counter on this creature."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        optional = true
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(
            amount = DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE),
            target = t,
        )
        description = "At the beginning of your end step, you may have this creature deal damage equal " +
            "to the number of +1/+1 counters on it to target player or planeswalker."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Raymond Swanland"
        flavorText = "Finding themselves in a new and unexplored world, they immediately set it on fire."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9ec933c-ee56-4b23-baba-699286984dee.jpg?1783942479"
        ruling("2009-02-01", "You don't count how many +1/+1 counters are on Goblin Razerunners until its triggered ability resolves.")
        ruling("2009-02-01", "If Goblin Razerunners leaves the battlefield after its ability triggers but before it resolves, the amount of damage it deals is equal to the number of +1/+1 counters that were on it as it last existed on the battlefield.")
    }
}
