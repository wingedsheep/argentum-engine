package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Torture
 * {B}
 * Enchantment — Aura
 *
 * Enchant creature
 * {1}{B}: Put a -1/-1 counter on enchanted creature.
 *
 * - The ability is the Aura's own (activated by the Aura's controller), not one granted to the
 *   creature. Reprinted in Shadowmoor (`shm/cards/TortureReprint.kt`).
 */
val Torture = card("Torture") {
    manaCost = "{B}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n{1}{B}: Put a -1/-1 counter on enchanted creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "59a"
        artist = "Mark Tedin"
        flavorText = "\"It helps you pass the time until you die.\"\n—Grandmother Sengir"
        imageUri = "https://cards.scryfall.io/normal/front/2/c/2cb8cc6c-7e24-4629-a9ce-5f717f236c37.jpg"
    }
}
