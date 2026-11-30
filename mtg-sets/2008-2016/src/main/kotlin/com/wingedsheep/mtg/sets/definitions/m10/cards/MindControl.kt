package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Mind Control
 * {3}{U}{U}
 * Enchantment — Aura
 * Enchant creature
 * You control enchanted creature.
 */
val MindControl = card("Mind Control") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nYou control enchanted creature."
    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility {
        ability = ControlEnchantedPermanent
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Mark Tedin"
        flavorText = "\"Why fight the body when you can dominate the mind that rules it?\"\n—Jace Beleren"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37151305-e489-4df1-9b0a-c5e11c77d2f1.jpg?1783942390"
    }
}
