package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Beacon of Destruction — Fifth Dawn #61
 * {3}{R}{R} · Instant
 *
 * Beacon of Destruction deals 5 damage to any target. Shuffle Beacon of Destruction into its
 * owner's library.
 *
 * `selfShuffleIntoLibrary()` replaces the CR 608.2n graveyard destination, as on Beacon of
 * Immortality; a countered Beacon (including one whose target became illegal) still goes to the
 * graveyard.
 */
val BeaconOfDestruction = card("Beacon of Destruction") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Beacon of Destruction deals 5 damage to any target. " +
        "Shuffle Beacon of Destruction into its owner's library."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(5, t)
        selfShuffleIntoLibrary()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Greg Hildebrandt"
        flavorText = "The Great Furnace's blessing is a spectacular sight, but the best view comes at a high cost."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c0fae532-7189-450e-aa7f-e639163278fc.jpg?1783944396"
    }
}
