package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Spawning Breath — Rise of the Eldrazi #164
 * {1}{R} · Instant
 *
 * Spawning Breath deals 1 damage to any target. Create a 0/1 colorless Eldrazi Spawn creature
 * token. It has "Sacrifice this token: Add {C}."
 *
 * "Any target" is [Targets.Any]; the Spawn is created as part of the same resolution, so if the
 * only target is illegal on resolution the whole spell fizzles and no token is made.
 */
val SpawningBreath = card("Spawning Breath") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Spawning Breath deals 1 damage to any target. Create a 0/1 colorless Eldrazi Spawn creature " +
        "token. It has \"Sacrifice this token: Add {C}.\""

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t) then Effects.CreateEldraziSpawn(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "164"
        artist = "Trevor Claxton"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90ec1540-e8cb-4edc-a3b3-f71423cb46fc.jpg?1783941970"
    }
}
