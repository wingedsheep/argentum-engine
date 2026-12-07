package com.wingedsheep.mtg.sets.definitions.arb.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Sangrite Backlash
 * {B/G}{R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature gets +3/-3.
 */
val SangriteBacklash = card("Sangrite Backlash") {
    manaCost = "{B/G}{R}"
    colorIdentity = "BRG"
    typeLine = "Enchantment \u2014 Aura"
    oracleText = "Enchant creature\nEnchanted creature gets +3/-3."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(3, -3)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "139"
        artist = "Cyril Van Der Haegen"
        flavorText = "\"Sangrite is the dragon's beating heart. Little wonder, then, that so many fools' chests burst trying to contain it.\"\n\u2014Sarkhan Vol"
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa56b15e-d02d-4306-82a6-ced778fee90f.jpg"
    }
}
