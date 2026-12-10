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
 * Shield of the Oversoul (SHM #242)
 * {2}{G/W}
 * Enchantment — Aura
 * Enchant creature
 * As long as enchanted creature is green, it gets +1/+1 and has indestructible.
 * As long as enchanted creature is white, it gets +1/+1 and has flying.
 *
 * Each colour clause is a pair of conditional statics on [Conditions.EnchantedPermanentMatches]
 * (read in projected state), so a green-white creature gets both bonuses.
 */
val ShieldOfTheOversoul = card("Shield of the Oversoul") {
    manaCost = "{2}{G/W}"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "As long as enchanted creature is green, it gets +1/+1 and has indestructible. " +
        "(Damage and effects that say \"destroy\" don't destroy it. If its toughness is 0 or less, it still dies.)\n" +
        "As long as enchanted creature is white, it gets +1/+1 and has flying."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    val isGreen = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.GREEN))
    val isWhite = Conditions.EnchantedPermanentMatches(GameObjectFilter.Creature.withColor(Color.WHITE))

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isGreen
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE)
        condition = isGreen
    }

    staticAbility {
        ability = ModifyStats(1, 1)
        condition = isWhite
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING)
        condition = isWhite
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "242"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/5/4/54040bc6-dd7c-4933-bfac-d0d6d2c78157.jpg?1783942714"

        ruling("2008-05-01", "If the enchanted creature is both of the listed colors, it will get both bonuses.")
    }
}
