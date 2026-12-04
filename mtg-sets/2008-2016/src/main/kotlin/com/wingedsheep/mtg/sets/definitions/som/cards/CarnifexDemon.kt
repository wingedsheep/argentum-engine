package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Carnifex Demon — Scars of Mirrodin #57
 * {4}{B}{B} · Creature — Phyrexian Demon · 6/6
 *
 * Flying
 * This creature enters with two -1/-1 counters on it.
 * {B}, Remove a -1/-1 counter from this creature: Put a -1/-1 counter on each other creature.
 */
val CarnifexDemon = card("Carnifex Demon") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Demon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "This creature enters with two -1/-1 counters on it.\n" +
        "{B}, Remove a -1/-1 counter from this creature: Put a -1/-1 counter on each other creature."

    keywords(Keyword.FLYING)

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 2,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.RemoveCounterFromSelf(CounterType.MINUS_ONE_MINUS_ONE, 1))
        effect = Effects.ForEachInGroup(
            GroupFilter.AllOtherCreatures,
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.IterationEntity)
        )
        description = "{B}, Remove a -1/-1 counter from this creature: Put a -1/-1 counter on each other creature."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "57"
        artist = "Aleksi Briclot"
        flavorText = "Every contagion has a host."
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c191dba2-659d-40e7-a558-c99ece872197.jpg?1783941734"
    }
}
