package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Crackling Club — Torment #93
 * {R} · Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature gets +1/+0.
 * Sacrifice this Aura: It deals 1 damage to target creature.
 */
val CracklingClub = card("Crackling Club") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +1/+0.\n" +
        "Sacrifice this Aura: It deals 1 damage to target creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 0)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Mike Ploog"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0810f7e3-03ff-4c46-a88f-2f8144540780.jpg?1783945149"
    }
}
