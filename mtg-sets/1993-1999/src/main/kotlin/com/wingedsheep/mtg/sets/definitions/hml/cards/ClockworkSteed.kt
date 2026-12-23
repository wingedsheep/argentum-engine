package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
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

val ClockworkSteed = card("Clockwork Steed") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Horse"
    power = 0
    toughness = 3
    oracleText = "This creature enters with four +1/+0 counters on it.\n" +
        "This creature can't be blocked by artifact creatures.\n" +
        "At end of combat, if this creature attacked or blocked this combat, remove a +1/+0 counter from it.\n" +
        "{X}, {T}: Put up to X +1/+0 counters on this creature. This ability can't cause the total number " +
        "of +1/+0 counters on this creature to be greater than four. Activate only during your upkeep."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.ArtifactCreature)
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
                prompt = "Put how many +1/+0 counters on Clockwork Steed?",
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
        collectorNumber = "103"
        artist = "Amy Weber"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b080587-d062-42ff-abc5-8e04a20faece.jpg?1783947275"
        ruling("2008-10-01", "When Clockwork Steed's last ability resolves, you can choose to put fewer than X +1/+0 counters on it.")
        ruling("2008-10-01", "If Clockwork Steed has four or fewer +1/+0 counters on it when its last ability resolves, it can wind up with a maximum of four such counters on it. If it has four or more +1/+0 counters on it, the ability will have no effect.")
        ruling("2004-10-04", "Loses a counter even if it is affected by a Fog-like effect which prevents it from dealing damage.")
        ruling("2004-10-04", "Can attack or block even if it has no counters.")
    }
}
