package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Edge of the Divinity (EVE #87)
 * {W/B}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is white, it gets +1/+2.
 * As long as enchanted creature is black, it gets +2/+1.
 *
 * Each colour clause is a conditional static on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a white-black creature gets both bonuses (+3/+3).
 */
val EdgeOfTheDivinity = card("Edge of the Divinity") {
    manaCost = "{W/B}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is white, it gets +1/+2.\n" +
        "As long as enchanted creature is black, it gets +2/+1."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 2)
        condition = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.WHITE))
    }

    staticAbility {
        ability = ModifyStats(2, 1)
        condition = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.BLACK))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Dan Murayama Scott"
        flavorText = "The divinity's patronage confers both wicked grace and graceful wickedness."
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ffd079d8-b191-4f54-bb04-427b3736f745.jpg?1783942676"

        ruling("2008-08-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
