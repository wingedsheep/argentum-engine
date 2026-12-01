package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Marrow Shards
 * {W/P}
 * Instant
 * ({W/P} can be paid with either {W} or 2 life.)
 * Marrow Shards deals 1 damage to each attacking creature.
 */
val MarrowShards = card("Marrow Shards") {
    manaCost = "{W/P}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "({W/P} can be paid with either {W} or 2 life.)\n" +
        "Marrow Shards deals 1 damage to each attacking creature."

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.attacking()),
            Effects.DealDamage(1, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "15"
        artist = "Raymond Swanland"
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53ca60ee-e54b-4a28-b6a6-7bf3503c35b4.jpg?1783941325"
    }
}
