package com.wingedsheep.mtg.sets.definitions.m12.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Mind Unbound
 * {4}{U}{U}
 * Enchantment
 *
 * At the beginning of your upkeep, put a lore counter on this enchantment, then draw a card for
 * each lore counter on this enchantment.
 *
 * The counter goes on first, so the draw count read on resolution includes it (one card the first
 * upkeep, two the next, ...). The draw is mandatory (2011-09-22 ruling).
 */
val MindUnbound = card("Mind Unbound") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, put a lore counter on this enchantment, then draw a card for each lore counter on this enchantment."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.LORE, 1, EffectTarget.Self) then
            Effects.DrawCards(DynamicAmounts.countersOnSelf(CounterType.LORE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "68"
        artist = "Jason Felix"
        flavorText = "The creations of the hand are confined by reality. The creations of the mind know no such limits."
        imageUri = "https://cards.scryfall.io/normal/front/f/d/fd90cf36-9841-4adf-b5cb-0a7bf103eb93.jpg?1783941089"
        ruling(
            "2011-09-22",
            "The ability is mandatory. You can't choose to draw fewer cards than the number of lore counters on Mind Unbound."
        )
    }
}
