package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Spiketail Hatchling — Prophecy #49
 * {1}{U} · Creature — Drake · 1/1
 *
 * Flying
 * Sacrifice this creature: Counter target spell unless its controller pays {1}.
 *
 * Wizard Replica's shape with no mana in the cost: the sacrifice is the whole cost, so the
 * Hatchling is already in the graveyard while the counter waits on the stack.
 */
val SpiketailHatchling = card("Spiketail Hatchling") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 1
    toughness = 1
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Sacrifice this creature: Counter target spell unless its controller pays {1}."

    keywords(Keyword.FLYING)

    activatedAbility {
        val spell = target(TargetFilter.SpellOnStack)
        cost = Costs.SacrificeSelf
        effect = Effects.CounterUnlessPays("{1}")
        description = "Sacrifice this creature: Counter target spell unless its controller pays {1}."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Greg Staples"
        flavorText = "It dodges waves of water to prepare for waves of magic."
        imageUri = "https://cards.scryfall.io/normal/front/9/9/9988f0fe-a7d4-44f9-b37c-fa30014ea215.jpg?1783945788"
    }
}
