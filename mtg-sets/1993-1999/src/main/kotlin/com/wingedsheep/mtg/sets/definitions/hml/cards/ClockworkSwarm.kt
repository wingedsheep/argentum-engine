package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ClockworkSwarm = card("Clockwork Swarm") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 0
    toughness = 3
    oracleText = "This creature enters with four +1/+0 counters on it.\n" +
        "This creature can't be blocked by Walls.\n" +
        "At end of combat, if this creature attacked or blocked this combat, remove a +1/+0 counter from it.\n" +
        "{X}, {T}: Put up to X +1/+0 counters on this creature. This ability can't cause the total number " +
        "of +1/+0 counters on this creature to be greater than four. Activate only during your upkeep."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.withSubtype(Subtype.WALL))
    }

    replacementEffect(EntersWithCounters(
        counterType = CounterType.PLUS_ONE_PLUS_ZERO,
        count = 4,
        selfOnly = true
    ))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        interveningIf = Conditions.SourceAttackedOrBlockedThisCombat
        effect = Effects.RemoveCounters(CounterType.PLUS_ONE_PLUS_ZERO, 1, EffectTarget.Self)
        description = "At end of combat, if this creature attacked or blocked this combat, remove a +1/+0 counter from it."
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}"), Costs.Tap)
        effect = Effects.If(
            condition = Conditions.SourceMatches(GameObjectFilter.Permanent.sourceItself().currentlyIn(Zone.BATTLEFIELD)),
            then = Effects.ChooseNumberThen(
                maxValue = DynamicAmounts.nonNegative(DynamicAmounts.min(
                    DynamicAmounts.xValue(),
                    4 - DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ZERO)
                )),
                prompt = "Put how many +1/+0 counters on Clockwork Swarm?",
                then = Effects.AddCountersWithLimit(
                    CounterType.PLUS_ONE_PLUS_ZERO,
                    DynamicAmounts.xValue(),
                    DynamicAmounts.fixed(4),
                    EffectTarget.Self
                )
            )
        )
        restrictions = listOf(
            ActivationRestriction.DuringStep(Step.UPKEEP),
            ActivationRestriction.OnlyDuringYourTurn
        )
        description = "{X}, {T}: Put up to X +1/+0 counters on this creature (max four total). Activate only during your upkeep."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "104"
        artist = "Amy Weber"
        imageUri = "https://cards.scryfall.io/normal/front/d/f/dfd89e5c-79dc-4a57-b5ea-16491443fea1.jpg?1783947275"
        ruling("2004-10-04", "Loses a counter even if it is affected by a Fog-like effect which prevents it from dealing damage.")
        ruling("2004-10-04", "Can attack or block even if it has no counters.")
        ruling("2004-10-04", "If the ability to add counters resolves when there are already the maximum number of counters on it, any counters over the maximum are simply not added.")
    }
}
