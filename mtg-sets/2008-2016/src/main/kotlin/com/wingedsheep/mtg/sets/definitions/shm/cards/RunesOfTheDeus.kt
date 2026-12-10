package com.wingedsheep.mtg.sets.definitions.shm.cards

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
 * Runes of the Deus (SHM #215)
 * {4}{R/G}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is red, it gets +1/+1 and has double strike.
 * As long as enchanted creature is green, it gets +1/+1 and has trample.
 *
 * Each colour clause is a pair of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a red-green creature gets both bonuses.
 */
val RunesOfTheDeus = card("Runes of the Deus") {
    manaCost = "{4}{R/G}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is red, it gets +1/+1 and has double strike. " +
        "(It deals both first-strike and regular combat damage.)\n" +
        "As long as enchanted creature is green, it gets +1/+1 and has trample."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isRed = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.RED))
    val isGreen = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.GREEN))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isRed
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE)
        condition = isRed
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isGreen
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE)
        condition = isGreen
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "215"
        artist = "Warren Mahy"
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a5a84c7-c27f-49a2-8ae8-cb8e34ce0766.jpg?1783942721"

        ruling("2008-05-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
