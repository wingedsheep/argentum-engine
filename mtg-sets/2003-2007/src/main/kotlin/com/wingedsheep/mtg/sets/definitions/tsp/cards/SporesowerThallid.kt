package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sporesower Thallid
 * {2}{G}{G}
 * Creature — Fungus
 * 4/4
 * At the beginning of your upkeep, put a spore counter on each Fungus you control.
 * Remove three spore counters from this creature: Create a 1/1 green Saproling creature token.
 *
 * "Each Fungus you control" is the bare tribal noun — every Fungus *permanent*, itself included.
 */
val SporesowerThallid = card("Sporesower Thallid") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Fungus"
    power = 4
    toughness = 4
    oracleText = "At the beginning of your upkeep, put a spore counter on each Fungus you control.\n" +
        "Remove three spore counters from this creature: Create a 1/1 green Saproling creature token."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(
            filter = GroupFilter(GameObjectFilter.Permanent.withSubtype(Subtype.FUNGUS).youControl()),
            effect = Effects.AddCounters(CounterType.SPORE, 1, EffectTarget.IterationEntity)
        )
        description = "At the beginning of your upkeep, put a spore counter on each Fungus you control."
    }

    activatedAbility {
        cost = Costs.RemoveCounterFromSelf(CounterType.SPORE, 3)
        effect = Effects.CreateToken(
            power = 1,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Saproling")
        )
        description = "Remove three spore counters from this creature: Create a 1/1 green Saproling creature token."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "220"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f834b1f-9f05-4553-a9b5-828a8348ed30.jpg"
    }
}
