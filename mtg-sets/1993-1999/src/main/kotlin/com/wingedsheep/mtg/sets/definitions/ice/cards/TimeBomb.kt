package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TimeBomb = card("Time Bomb") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "At the beginning of your upkeep, put a time counter on this artifact.\n" +
        "{1}, {T}, Sacrifice this artifact: This artifact deals damage equal to the number of time " +
        "counters on it to each creature and each player."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.TIME, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures,
            Effects.DealDamage(DynamicAmounts.lastKnownSourceCounters(CounterType.TIME), EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(
            Player.Each, listOf(Effects.DealDamage(DynamicAmounts.lastKnownSourceCounters(CounterType.TIME), EffectTarget.Controller))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "342"
        artist = "Amy Weber"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/092ec691-4729-46d3-a4e2-0cfc5df42a31.jpg?1783947454"
    }
}
