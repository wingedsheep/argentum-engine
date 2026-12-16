package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked

/**
 * Ravaging Riftwurm — Future Sight #135
 * {1}{G}{G} · Creature — Wurm · 6/6
 * Kicker {4}
 * Vanishing 2
 * If this creature was kicked, it enters with three additional time counters on it.
 *
 * Vanishing's own "enters with two time counters" is synthesized by the engine from the keyword;
 * the kicked clause is a second, conditional enters-with replacement, and the two sum to five.
 */
val RavagingRiftwurm = card("Ravaging Riftwurm") {
    manaCost = "{1}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Wurm"
    power = 6
    toughness = 6
    oracleText = "Kicker {4} (You may pay an additional {4} as you cast this spell.)\n" +
        "Vanishing 2 (This creature enters with two time counters on it. At the beginning of your upkeep, " +
        "remove a time counter from it. When the last is removed, sacrifice it.)\n" +
        "If this creature was kicked, it enters with three additional time counters on it."

    keywordAbility(KeywordAbility.kicker("{4}"))
    keywordAbility(KeywordAbility.vanishing(2))

    // "Enters with additional counters" is a replacement effect (CR 614.1c), not an ETB trigger.
    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.TIME,
            count = 3,
            selfOnly = true,
            condition = WasKicked
        )
    )

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "135"
        artist = "Michael Phillippi"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e09949e-c8cd-4bb4-9ed4-699abbc7ad3c.jpg?1783943097"
    }
}
