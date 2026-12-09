package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Puncture Bolt
 * {1}{R}
 * Instant
 *
 * Puncture Bolt deals 1 damage to target creature. Put a -1/-1 counter on that creature.
 *
 * - Damage first, then the counter, in one [Effects.Composite] over the single target: a 2/2 takes
 *   1 damage and becomes a 1/1 with 1 damage marked, and dies to state-based actions.
 */
val PunctureBolt = card("Puncture Bolt") {
    manaCost = "{1}{R}"
    typeLine = "Instant"
    oracleText = "Puncture Bolt deals 1 damage to target creature. Put a -1/-1 counter on that creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t) then
            Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, t)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "102"
        artist = "Franz Vohwinkel"
        flavorText = "Cinder pyromancers measure their success by counting their enemies' smoking holes."
        imageUri = "https://cards.scryfall.io/normal/front/c/b/cb5a0bc1-ab01-4381-8f54-7381a2213cdf.jpg"
    }
}
