package com.wingedsheep.mtg.sets.definitions.som.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Wing Puncture
 * {G}
 * Instant
 * Target creature you control deals damage equal to its power to target creature with flying.
 *
 * The Rabid Bite shape: the first target is the damage source, the second (any creature with
 * flying, including your own) takes damage equal to the first's power.
 */
val WingPuncture = card("Wing Puncture") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Target creature you control deals damage equal to its power to target creature with flying."

    spell {
        val mine = target(TargetFilter.CreatureYouControl)
        val flier = target(TargetFilter.Creature.withKeyword(Keyword.FLYING))
        effect = Effects.DealDamage(
            amount = DynamicAmounts.powerOf(mine),
            target = flier,
            damageSource = mine,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "133"
        artist = "jD"
        flavorText = "\"If I were the air, I wouldn't taunt the ground. It has the weight advantage.\"\n—Konnos, Sylvok sage"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05a5188b-9ae3-4ca0-8289-b8a266a9073b.jpg"
    }
}
