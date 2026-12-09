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
 * Favor of the Overbeing (EVE #151)
 * {1}{G/U}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is green, it gets +1/+1 and has vigilance.
 * As long as enchanted creature is blue, it gets +1/+1 and has flying.
 *
 * Each colour clause is a pair of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a green-blue creature gets both bonuses.
 */
val FavorOfTheOverbeing = card("Favor of the Overbeing") {
    manaCost = "{1}{G/U}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is green, it gets +1/+1 and has vigilance.\n" +
        "As long as enchanted creature is blue, it gets +1/+1 and has flying."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isGreen = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.GREEN))
    val isBlue = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.BLUE))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isGreen
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE)
        condition = isGreen
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isBlue
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
        condition = isBlue
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "151"
        artist = "Chippy"
        flavorText = "Enlightenment is the mundane seen from the vantage point of the divine."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bf061f8-3aec-429a-bde7-7c110f872416.jpg?1783942660"

        ruling("2008-08-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
