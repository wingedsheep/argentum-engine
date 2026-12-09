package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Lockjaw Snapper
 * {4}
 * Artifact Creature — Scarecrow
 * 2 / 2
 *
 * Wither (This deals damage to creatures in the form of -1/-1 counters.)
 * When this creature dies, put a -1/-1 counter on each creature with a -1/-1 counter on it.
 *
 * - The group is evaluated on resolution, so a creature that got its first -1/-1 counter from the
 *   Snapper's own withered combat damage (dealt simultaneously with the damage that killed it) is
 *   included.
 */
val LockjawSnapper = card("Lockjaw Snapper") {
    manaCost = "{4}"
    typeLine = "Artifact Creature — Scarecrow"
    power = 2
    toughness = 2
    oracleText = "Wither (This deals damage to creatures in the form of -1/-1 counters.)\n" +
        "When this creature dies, put a -1/-1 counter on each creature with a -1/-1 counter on it."

    keywords(Keyword.WITHER)

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.withCounter(CounterType.MINUS_ONE_MINUS_ONE)),
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "255"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fae1cc40-12c0-4300-b6fa-7af32167a158.jpg"
    }
}
