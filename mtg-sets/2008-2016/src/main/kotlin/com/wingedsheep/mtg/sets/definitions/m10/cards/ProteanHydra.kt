package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CounterRemovalAmount
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Protean Hydra
 * {X}{G}
 * Creature — Hydra
 * 0/0
 *
 * This creature enters with X +1/+1 counters on it.
 * If damage would be dealt to this creature, prevent that damage and remove that many +1/+1
 * counters from it.
 * Whenever a +1/+1 counter is removed from this creature, put two +1/+1 counters on it at the
 * beginning of the next end step.
 *
 * Unlike Ugin's Conjurant, the prevention has no "while it has a +1/+1 counter" clause, so
 * `requiresCounter` stays `false`. The last line is the per-counter removal template
 * (`perCounter = true`): three counters removed at once are three triggers, each scheduling two
 * counters — six at the next end step.
 */
val ProteanHydra = card("Protean Hydra") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Hydra"
    power = 0
    toughness = 0
    oracleText = "This creature enters with X +1/+1 counters on it.\n" +
        "If damage would be dealt to this creature, prevent that damage and remove that many +1/+1 " +
        "counters from it.\n" +
        "Whenever a +1/+1 counter is removed from this creature, put two +1/+1 counters on it at " +
        "the beginning of the next end step."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue()))

    replacementEffect(
        PreventDamageByRemovingCounter(
            removalAmount = CounterRemovalAmount.EqualToDamage,
        )
    )

    triggeredAbility {
        trigger = Triggers.self.losesCounters(CounterType.PLUS_ONE_PLUS_ONE, perCounter = true)
        effect = Effects.CreateDelayedTrigger(
            step = Step.END,
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self),
        )
        description = "Whenever a +1/+1 counter is removed from this creature, put two +1/+1 " +
            "counters on it at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "200"
        artist = "Jim Murray"
        imageUri = "https://cards.scryfall.io/normal/front/8/a/8a530d1e-2aff-4684-8f21-743a73f285ff.jpg"
    }
}
