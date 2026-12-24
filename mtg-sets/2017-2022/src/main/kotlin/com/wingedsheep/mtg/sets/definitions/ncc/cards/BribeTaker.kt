package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CounterKindSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BribeTaker = card("Bribe Taker") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Rhino Warrior"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature enters, for each kind of counter on permanents you control, you may put your " +
        "choice of a +1/+1 counter or a counter of that kind on this creature."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachCounterKindAmong(
            GroupFilter(GameObjectFilter.Permanent.youControl()),
            Effects.May(Effects.ChooseAction(
            listOf(
                EffectChoice("Put a +1/+1 counter", Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)),
                EffectChoice("Put a counter of this kind", Effects.AddCountersOfChosenKind(EffectTarget.Self, kindFrom = CounterKindSource.ITERATION))
            )
        ))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Christopher Burdett"
        flavorText = "In New Capenna, it's survival of the richest."
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70aeb0a0-67dc-4cee-9b88-000e98b11d2c.jpg?1783923358"
        ruling("2022-04-29", "Bribe Taker counts the number of different kinds of counters on permanents, not the total number of counters. For example, if a creature has two shield counters on it as Bribe Taker's triggered ability resolves, Bribe Taker's controller may put only one counter on it, either a +1/+1 counter or a shield counter.")
    }
}
