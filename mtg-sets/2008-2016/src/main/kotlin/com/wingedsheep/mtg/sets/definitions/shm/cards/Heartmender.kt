package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Heartmender
 * {2}{G/W}{G/W}
 * Creature — Elemental
 * 2/2
 *
 * At the beginning of your upkeep, remove a -1/-1 counter from each creature you control.
 * Persist
 *
 * - The upkeep trigger is Pestilent Haze's per-permanent counter removal over
 *   [GroupFilter.AllCreaturesYouControl]; a creature with no -1/-1 counter is a no-op (the executor
 *   removes min(present, requested)). That includes a persisted Heartmender itself, which can then
 *   persist again.
 */
val Heartmender = card("Heartmender") {
    manaCost = "{2}{G/W}{G/W}"
    typeLine = "Creature — Elemental"
    power = 2
    toughness = 2
    oracleText = "At the beginning of your upkeep, remove a -1/-1 counter from each creature you control.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.PERSIST)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreaturesYouControl,
            Effects.RemoveCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.IterationEntity)
        )
        description = "At the beginning of your upkeep, remove a -1/-1 counter from each creature you control."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "228"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b8c1070-cb58-4948-99c9-febef7fef0d5.jpg"
    }
}
