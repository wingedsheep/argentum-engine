package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KesEvolvingTelepath = card("Kes, Evolving Telepath") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Ocampa Advisor"
    power = 2
    toughness = 6
    oracleText = "At the beginning of your end step, put a time counter on Kes, then draw X cards, where X is the " +
        "number of time counters on her. Then if she has nine or more time counters on her, sacrifice her."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self) then
            Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.TIME)) then
            Effects.If(Conditions.SourceCounterCountAtLeast(CounterType.TIME, 9), Effects.SacrificeTarget(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "45"
        artist = "Ariel Orea"
        flavorText = "\"I feel as if all the boundaries within me are about to fall away.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/8/282b02ed-9bfb-4490-947f-f0cc10d50b7f.jpg?1793111727"
        ruling("2026-10-07", "If Kes leaves the battlefield while her ability is on the stack, use the number of time counters that were on her as she last existed on the battlefield to determine the value of X.")
    }
}
