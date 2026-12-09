package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Power of Fire
 * {1}{R}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature has "{T}: This creature deals 1 damage to any target."
 *
 * - [GrantActivatedAbility] gives the enchanted creature the tap ability; the creature (not the
 *   Aura) is the ability's source, so it deals the damage and summoning sickness applies to it.
 */
val PowerOfFire = card("Power of Fire") {
    manaCost = "{1}{R}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature has \"{T}: This creature deals 1 damage to any target.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val t = target(Targets.Any)
                effect = Effects.DealDamage(1, t)
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "101"
        artist = "Trevor Hairsine"
        flavorText = "The cinders believe their flame was stolen by one they call the Extinguisher. All who now wield fire draw their desperate wrath."
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c02d053-0885-4720-bf74-b65b3f87cfd9.jpg"
    }
}
