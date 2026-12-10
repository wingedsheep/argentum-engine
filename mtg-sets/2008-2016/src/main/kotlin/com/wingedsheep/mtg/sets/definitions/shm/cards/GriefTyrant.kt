package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Grief Tyrant
 * {5}{B/R}
 * Creature — Horror
 * 8/8
 * This creature enters with four -1/-1 counters on it.
 * When this creature dies, put a -1/-1 counter on target creature for each -1/-1 counter on this
 * creature.
 *
 * The printed 8/8 is the base P/T; the [EntersWithCounters] replacement makes it a 4/4 on arrival.
 * The dies trigger resolves with the Tyrant already in the graveyard, so the count is its
 * last-known -1/-1 counters ([DynamicAmounts.lastKnownSourceCounters]) — including any extra ones
 * that killed it, and never its +1/+1 counters. The trigger is mandatory: with no other creature
 * around, its controller must target one of their own.
 */
val GriefTyrant = card("Grief Tyrant") {
    manaCost = "{5}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Horror"
    power = 8
    toughness = 8
    oracleText = "This creature enters with four -1/-1 counters on it.\n" +
        "When this creature dies, put a -1/-1 counter on target creature for each -1/-1 counter " +
        "on this creature."

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 4,
            selfOnly = true
        )
    )

    triggeredAbility {
        val creature = target(TargetFilter.Creature)
        trigger = Triggers.self.dies()
        effect = Effects.AddDynamicCounters(
            CounterType.MINUS_ONE_MINUS_ONE,
            DynamicAmounts.lastKnownSourceCounters(CounterType.MINUS_ONE_MINUS_ONE),
            creature
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "189"
        artist = "Izzy"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/971a3b39-5b4b-41a4-9f67-1f24c48ba621.jpg?1783942726"
        ruling("2008-05-01", "The triggered ability is mandatory. If you’re the only player who controls any creatures when it triggers, you must target one of them.")
    }
}
