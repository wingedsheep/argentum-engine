package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VentifactBottle = card("Ventifact Bottle") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{X}{1}, {T}: Put X charge counters on this artifact. Activate only as a sorcery.\n" +
        "At the beginning of your first main phase, if this artifact has a charge counter on it, tap it " +
        "and remove all charge counters from it. Add {C} for each charge counter removed this way."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{X}{1}"), Costs.Tap)
        effect = Effects.AddDynamicCounters(CounterType.CHARGE, DynamicAmounts.xValue(), EffectTarget.Self)
        timing = TimingRule.SorcerySpeed
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.PRECOMBAT_MAIN)
        interveningIf = Conditions.SourceHasCounter(CounterType.CHARGE)
        effect = Effects.Pipeline {
            run(Effects.Tap(EffectTarget.Self))
            val before = storeNumber(DynamicAmounts.countersOnSelf(CounterType.CHARGE))
            run(Effects.RemoveAllCountersOfType(CounterType.CHARGE, EffectTarget.Self))
            run(Effects.AddColorlessMana(before.amount - DynamicAmounts.countersOnSelf(CounterType.CHARGE)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "323"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/520f4a24-fb1a-4964-887c-2f08a752fae2.jpg?1783947035"
    }
}
