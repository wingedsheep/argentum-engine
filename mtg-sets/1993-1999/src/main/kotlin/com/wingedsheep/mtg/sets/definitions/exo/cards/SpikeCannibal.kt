package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SpikeCannibal = card("Spike Cannibal") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spike"
    power = 0
    toughness = 0
    oracleText = "This creature enters with a +1/+1 counter on it.\n" +
        "When this creature enters, move all +1/+1 counters from all creatures onto it."

    replacementEffect(EntersWithCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, selfOnly = true))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter.AllOtherCreatures,
            Effects.MoveCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.countersOn(EffectTarget.IterationEntity, CounterType.PLUS_ONE_PLUS_ONE),
                EffectTarget.IterationEntity,
                EffectTarget.Self
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "75"
        artist = "Joel Biske"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64003772-c62f-4728-a00c-48c78991c6ae.jpg?1783946516"
    }
}
