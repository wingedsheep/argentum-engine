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
 * Fists of the Demigod (SHM #187)
 * {1}{B/R}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is black, it gets +1/+1 and has wither.
 * As long as enchanted creature is red, it gets +1/+1 and has first strike.
 *
 * Each colour clause is a pair of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a black-red creature gets both bonuses.
 */
val FistsOfTheDemigod = card("Fists of the Demigod") {
    manaCost = "{1}{B/R}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is black, it gets +1/+1 and has wither. " +
        "(It deals damage to creatures in the form of -1/-1 counters.)\n" +
        "As long as enchanted creature is red, it gets +1/+1 and has first strike."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isBlack = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.BLACK))
    val isRed = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.RED))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isBlack
    }

    staticAbility {
        ability = GrantKeyword(Keyword.WITHER)
        condition = isBlack
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isRed
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
        condition = isRed
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "187"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b28e501-fbb1-443b-a296-420716e49ab0.jpg?1783942727"

        ruling("2008-05-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
