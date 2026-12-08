package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Soul's Fire
 * {2}{R}
 * Instant
 * Target creature you control deals damage equal to its power to any target.
 *
 * The chosen creature (target index 0) is the `damageSource`, so the damage is dealt *by it* —
 * deathtouch, lifelink and damage redirection read off it. The second target is a plain "any
 * target" (not "any other target"), so the creature may target itself.
 *
 * Per the ruling, if either target is illegal on resolution no damage is dealt: with the creature
 * gone there is no source, and with the second target gone there is nothing to damage.
 */
val SoulsFire = card("Soul's Fire") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Target creature you control deals damage equal to its power to any target."

    spell {
        val yourCreature = target(TargetFilter.CreatureYouControl)
        val anyTarget = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.powerOf(yourCreature),
            anyTarget,
            damageSource = yourCreature,
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "115"
        artist = "Wayne Reynolds"
        flavorText = "An avatar he sculpts of anger and flame."
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e59a0305-65f8-45c4-859e-6c73544dfa3e.jpg?1783942558"

        ruling("2020-11-10", "If either target is an illegal target as Soul's Fire resolves, no damage is dealt.")
    }
}
