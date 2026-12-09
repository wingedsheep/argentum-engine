package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Curse of Chains
 * {1}{W/U}
 * Enchantment — Aura
 *
 * Enchant creature
 * At the beginning of each upkeep, tap enchanted creature.
 *
 * - "Each upkeep" is `Triggers.anyPlayer.beginningOf(Step.UPKEEP)`, so it fires on every player's
 *   upkeep — the creature is tapped again on its controller's turn after untapping.
 */
val CurseOfChains = card("Curse of Chains") {
    manaCost = "{1}{W/U}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nAt the beginning of each upkeep, tap enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.Tap(EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Drew Tucker"
        flavorText = "The giant's real punishment was the fleeting moment when he was allowed to stand before being dragged down to his knees again."
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5db21bcb-60e8-4d15-8ea7-7298c2b1607c.jpg"
    }
}
