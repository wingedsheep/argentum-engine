package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Tendrils of Corruption
 * {3}{B}
 * Instant
 * Tendrils of Corruption deals X damage to target creature and you gain X life, where X is the
 * number of Swamps you control.
 *
 * Unlike Corrupt, the life gained is X itself (Swamps counted on resolution), not the damage dealt.
 * An illegal target fizzles the whole spell, so no life is gained then.
 */
val TendrilsOfCorruption = card("Tendrils of Corruption") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Instant"
    oracleText = "Tendrils of Corruption deals X damage to target creature and you gain X life, " +
        "where X is the number of Swamps you control."

    spell {
        val creature = target(TargetFilter.Creature)
        val swamps = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.withSubtype("Swamp")).count()
        effect = Effects.DealDamage(swamps, creature) then Effects.GainLife(swamps)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "136"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f61db9e-ef88-4dc8-b90c-1f8b2d7e9bb9.jpg?1783943227"
        flavorText = "\"Even swamps need sustenance. We will give it to them, and in turn, they will sustain us.\"\n—Ezrith, druid of the Dark Hours"
        ruling("2021-03-19", "If the target creature is an illegal target by the time Tendrils of Corruption tries to resolve, the spell doesn't resolve. You don't gain X life.")
    }
}
