package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Incremental Blight
 * {3}{B}{B}
 * Sorcery
 * Put a -1/-1 counter on target creature, two -1/-1 counters on another target creature, and
 * three -1/-1 counters on a third target creature.
 *
 * The second and third slots are [TargetOther], so each must differ from every target chosen for
 * an earlier slot — three different creatures, as the ruling requires.
 */
val IncrementalBlight = card("Incremental Blight") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Put a -1/-1 counter on target creature, two -1/-1 counters on another target creature, and three -1/-1 counters on a third target creature."

    spell {
        val first = target(TargetFilter.Creature)
        val second = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        val third = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, first) then
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 2, second) then
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 3, third)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "70"
        artist = "Chuck Lukacs"
        flavorText = "Shadowmoor's main crops are rot, slime, and despair."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f2633f1c-0563-4b3d-bab0-415757bc5ecd.jpg?1783942754"
        ruling("2008-05-01", "You must target three different creatures. If you can't, you can't cast Incremental Blight.")
    }
}
