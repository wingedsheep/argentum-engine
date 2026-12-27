package com.wingedsheep.mtg.sets.definitions.rav.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Leave No Trace
 * {1}{W}
 * Instant
 *
 * Radiance — Destroy target enchantment and each other enchantment that shares a color with it.
 *
 * Radiance over enchantments: every *other* enchantment sharing a color with the target is found
 * before anything is destroyed, so what the target itself makes an enchantment (Enchanted Evening)
 * goes with it. A colorless enchantment shares a color with nothing, so only it is destroyed.
 */
val LeaveNoTrace = card("Leave No Trace") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Radiance — Destroy target enchantment and each other enchantment that shares " +
        "a color with it."

    spell {
        val radiant = target(TargetFilter.Enchantment)
        effect = Effects.Pipeline {
            val others = gather(CardSource.BattlefieldMatching(GameObjectFilter.Enchantment.sharingColorWith(radiant), excludeChosenTargets = true))
            run(Effects.Destroy(radiant))
            destroy(others)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Pat Lee"
        flavorText = "The magic of the Boros patrols the streets even when their soldiers do not."
        imageUri = "https://cards.scryfall.io/normal/front/5/8/58466d46-7225-42ff-8471-6d489be32cf3.jpg?1783943698"
    }
}
