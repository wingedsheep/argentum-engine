package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Deathbringer Thoctar
 * {4}{B}{R}
 * Creature — Zombie Beast
 * 3/3
 * Whenever another creature dies, you may put a +1/+1 counter on this creature.
 * Remove a +1/+1 counter from this creature: It deals 1 damage to any target.
 */
val DeathbringerThoctar = card("Deathbringer Thoctar") {
    manaCost = "{4}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Zombie Beast"
    power = 3
    toughness = 3
    oracleText = "Whenever another creature dies, you may put a +1/+1 counter on this creature.\n" +
        "Remove a +1/+1 counter from this creature: It deals 1 damage to any target."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).dies()
        effect = Effects.May(Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self))
        description = "Whenever another creature dies, you may put a +1/+1 counter on this creature."
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.PLUS_ONE_PLUS_ONE)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
        description = "Remove a +1/+1 counter from this creature: It deals 1 damage to any target."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f09f166f-dd3c-4cf5-b5f9-3989f46f050c.jpg"
    }
}
