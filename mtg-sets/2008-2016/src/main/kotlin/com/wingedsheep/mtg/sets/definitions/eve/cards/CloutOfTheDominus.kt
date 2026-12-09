package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Clout of the Dominus (EVE #99)
 * {U/R}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is blue, it gets +1/+1 and has shroud.
 * As long as enchanted creature is red, it gets +1/+1 and has haste.
 *
 * Each colour clause is a pair of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a blue-red creature gets both bonuses.
 */
val CloutOfTheDominus = card("Clout of the Dominus") {
    manaCost = "{U/R}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is blue, it gets +1/+1 and has shroud. " +
        "(It can't be the target of spells or abilities.)\n" +
        "As long as enchanted creature is red, it gets +1/+1 and has haste."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isBlue = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.BLUE))
    val isRed = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.RED))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isBlue
    }

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD)
        condition = isBlue
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isRed
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE)
        condition = isRed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "99"
        artist = "Jaime Jones"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c8ce6d6-014f-46c2-baf3-f250e9dc3085.jpg?1783942672"

        ruling("2008-08-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
