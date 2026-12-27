package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.graft
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CytoplastRootKin = card("Cytoplast Root-Kin") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental Mutant"
    power = 0
    toughness = 0
    oracleText = "Graft 4 (This creature enters with four +1/+1 counters on it. Whenever another creature enters, " +
        "you may move a +1/+1 counter from this creature onto it.)\n" +
        "When this creature enters, put a +1/+1 counter on each other creature you control with a +1/+1 counter on it.\n" +
        "{2}: Move a +1/+1 counter from target creature you control onto this creature."

    graft(4)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(
                GameObjectFilter.Creature.withCounter(CounterType.PLUS_ONE_PLUS_ONE).youControl(),
                excludeSelf = true,
            ),
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity),
        )
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        val creature = target(TargetFilter.CreatureYouControl)
        effect = Effects.MoveCounters(
            CounterType.PLUS_ONE_PLUS_ONE,
            DynamicAmounts.fixed(1),
            source = creature,
            destination = EffectTarget.Self,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "81"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7b83483c-95d0-4db8-b4d4-c6db400ebc97.jpg?1783943413"
    }
}
