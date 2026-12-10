package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Shard Volley — Morningtide #103
 * {R} · Instant
 *
 * As an additional cost to cast this spell, sacrifice a land.
 * Shard Volley deals 3 damage to any target.
 */
val ShardVolley = card("Shard Volley") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, sacrifice a land.\n" +
        "Shard Volley deals 3 damage to any target."

    additionalCost(Costs.additional.SacrificePermanent(filter = GameObjectFilter.Land))

    spell {
        val anyTarget = target(Targets.Any)
        effect = Effects.DealDamage(3, anyTarget)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "103"
        artist = "Franz Vohwinkel"
        flavorText = "\"Let the mountain's teeth pierce our oppressors.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/3/43db4810-078e-487a-afef-57cbc1db0cc7.jpg?1783942784"
    }
}
