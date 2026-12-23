package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreaterWerewolf = card("Greater Werewolf") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Werewolf"
    power = 2
    toughness = 4
    oracleText = "At end of combat, put a -0/-2 counter on each creature blocking or blocked by this creature."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.blockingOrBlockedBySource()),
            Effects.AddCounters(CounterType.MINUS_ZERO_MINUS_TWO, 1, EffectTarget.IterationEntity)
        )
        description = "At end of combat, put a -0/-2 counter on each creature blocking or blocked by this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "51"
        artist = "Dennis Detwiller"
        flavorText = "\"The wolf-things are no mere beasts, but the lieutenants of the Baron.\"\n—Taysir"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c29c45f-db1a-43e3-ae42-1a72dabe7880.jpg?1783947290"
    }
}
