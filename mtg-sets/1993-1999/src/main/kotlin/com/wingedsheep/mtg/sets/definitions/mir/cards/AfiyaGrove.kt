package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AfiyaGrove = card("Afiya Grove") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "This enchantment enters with three +1/+1 counters on it.\n" +
        "At the beginning of your upkeep, move a +1/+1 counter from this enchantment onto target creature.\n" +
        "When this enchantment has no +1/+1 counters on it, sacrifice it."

    replacementEffect(EntersWithCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, count = 3, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val creature = target(TargetFilter.Creature)
        effect = Effects.MoveCounters(
            CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.fixed(1), EffectTarget.Self, creature
        )
    }

    stateTriggeredAbility {
        condition = Conditions.SourceCounterCountAtMost(CounterType.PLUS_ONE_PLUS_ONE, 0)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When this enchantment has no +1/+1 counters on it, sacrifice it."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "205"
        artist = "Stuart Griffin"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c495e1f3-0845-4556-83e6-de8b9d518d1d.jpg?1783947069"
        ruling("2004-10-04", "If there are any creatures on the battlefield, even if they are just your opponent’s, you must put a +1/+1 on one of them. If there are no creatures on the battlefield, then no counter is removed from this card.")
    }
}
