package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Lifelink
 * {W}
 * Enchantment — Aura
 *
 * Enchant creature
 * Enchanted creature has lifelink. (Damage dealt by the creature also causes its controller to gain that much life.)
 */
val Lifelink = card("Lifelink") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\nEnchanted creature has lifelink. (Damage dealt by the creature also causes its controller to gain that much life.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "18"
        artist = "Terese Nielsen"
        flavorText = "The spoils of war are not measured only in gold and silver."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0d881c1-24e7-4ce7-8ab1-474cb040ddd7.jpg"
    }
}
