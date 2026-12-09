package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Midnight Banshee
 * {3}{B}{B}{B}
 * Creature — Spirit
 * 5 / 5
 *
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * At the beginning of your upkeep, put a -1/-1 counter on each nonblack creature.
 *
 * - "Each nonblack creature" covers every player's creatures, the controller's own included.
 */
val MidnightBanshee = card("Midnight Banshee") {
    manaCost = "{3}{B}{B}{B}"
    typeLine = "Creature — Spirit"
    power = 5
    toughness = 5
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "At the beginning of your upkeep, put a -1/-1 counter on each nonblack creature."

    keywords(Keyword.WITHER)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.notColor(Color.BLACK)),
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Daarken"
        flavorText = "Many have heard the beginning of its low, sustained shriek but few the end."
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df0ff253-001a-45bc-98ab-4713a813fb11.jpg"
    }
}
