package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GiantOyster = card("Giant Oyster") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Oyster"
    power = 0
    toughness = 3
    oracleText = "You may choose not to untap this creature during your untap step.\n" +
        "{T}: For as long as this creature remains tapped, target tapped creature doesn't untap during its " +
        "controller's untap step, and at the beginning of each of your draw steps, put a -1/-1 counter on " +
        "that creature. When this creature leaves the battlefield or becomes untapped, remove all -1/-1 " +
        "counters from the creature."

    flags(AbilityFlag.MAY_NOT_UNTAP)

    activatedAbility {
        cost = Costs.Tap
        val creature = target(TargetFilter.TappedCreature)
        val counter = CounterType.MINUS_ONE_MINUS_ONE
        effect = Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, creature, Duration.WhileSourceTapped()) then
            Effects.CreateDelayedTrigger(
                step = Step.DRAW,
                fireOnPlayer = EffectTarget.Controller,
                repeatAtEachMatchingStep = true,
                expiry = DelayedTriggerExpiry.WhileSourceTapped,
                effect = Effects.AddCounters(counter, 1, creature)
            ) then Effects.CreateDelayedTrigger(
                trigger = Triggers.or(Triggers.self.leaves(), Triggers.self.becomesUntapped()),
                watchedTarget = EffectTarget.Self,
                expiry = DelayedTriggerExpiry.Never,
                fireOnce = true,
                effect = Effects.RemoveAllCountersOfType(counter, creature)
            )
        description = "{T}: For as long as this creature remains tapped, target tapped creature doesn't untap " +
            "during its controller's untap step, and at the beginning of each of your draw steps, put a -1/-1 " +
            "counter on that creature. When this creature leaves the battlefield or becomes untapped, remove " +
            "all -1/-1 counters from the creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "28"
        artist = "Nicola Leonard"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8045d23-e6e6-474c-a3e7-ddfc6121657a.jpg?1783947297"
        ruling("2006-09-25", "The activated ability can target only a tapped creature.")
        ruling("2006-09-25", "Activating the ability creates a continuous effect that works only as long as Giant Oyster remains tapped, a repeating delayed triggered ability that’s in effect only as long as Giant Oyster remains tapped, and a delayed triggered ability that triggers when Giant Oyster untaps or when it leaves the battlefield.")
        ruling("2006-09-25", "Giant Oyster’s ability can be activated during your upkeep, and the creature will get a -1/-1 counter during the draw step that follows it.")
        ruling("2004-10-04", "If the Oyster untaps during the draw step before its ability to add a -1/-1 counter resolves, the -1/-1 counter effect resolves and adds a -1/-1 counter after the -1/-1 counters are removed due to being untapped.")
    }
}
